package com.example.patricia.pedidosapi.pedido;

import com.example.patricia.pedidosapi.pedido.dto.ItemPedidoRequest;
import com.example.patricia.pedidosapi.pedido.dto.PedidoRequest;
import com.example.patricia.pedidosapi.produto.ProdutoRepository;
import com.example.patricia.pedidosapi.shared.erro.IdempotenciaConflitanteException;
import com.example.patricia.pedidosapi.shared.erro.RecursoNaoEncontradoException;
import com.example.patricia.pedidosapi.shared.erro.RegraDeNegocioException;
import com.example.patricia.pedidosapi.shared.idempotencia.Idempotencia;
import com.example.patricia.pedidosapi.shared.idempotencia.IdempotenciaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final IdempotenciaRepository idempotenciaRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                        ProdutoRepository produtoRepository,
                        IdempotenciaRepository idempotenciaRepository) {
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
        this.idempotenciaRepository = idempotenciaRepository;
    }

    @Transactional
    public ResultadoCriacao criarPedido(String chaveIdempotencia, PedidoRequest request) { // Método para criar um pedido com idempotência
        if (chaveIdempotencia == null || chaveIdempotencia.isBlank()) {
            throw new IllegalArgumentException("O header Idempotency-Key é obrigatório"); //Lança uma exceção caso a chave de idempotência seja nula ou em branco
        }

        String hash = hashDoRequest(request);

        var registroExistente = idempotenciaRepository.findById(chaveIdempotencia); //Verifica se já existe um registro de idempotência com a chave fornecida no banco de dados usando o método findById do IdempotenciaRepository
        if (registroExistente.isPresent()) { 
            var registro = registroExistente.get();
            if (!registro.getHashRequisicao().equals(hash)) { //Lança uma exceção caso o hash do request atual seja diferente do hash armazenado no registro de idempotência, indicando que a mesma chave foi usada com um conteúdo diferente de pedido
                throw new IdempotenciaConflitanteException(
                        "A chave " + chaveIdempotencia + " já foi usada com outro conteúdo de pedido");
            }
            var pedidoExistente = pedidoRepository.buscarComItens(registro.getPedido().getId()) //Busca o pedido associado ao registro de idempotência usando o método buscarComItens do PedidoRepository
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido do registro de idempotência não encontrado"));
            return new ResultadoCriacao(pedidoExistente, true);
        }

        var quantidades = consolidarItens(request);
        var pedido = Pedido.novo();

        for (Map.Entry<Long, Integer> entrada : quantidades.entrySet()) { //Itera sobre os itens do pedido, buscando cada produto com lock pessimista para atualização de estoque, reservando o estoque e adicionando o item ao pedido
            Long produtoId = entrada.getKey();
            int quantidade = entrada.getValue();

            var produto = produtoRepository.buscarParaAtualizacaoDeEstoque(produtoId) //busca o produto com lock pessimista para atualização de estoque usando o método buscarParaAtualizacaoDeEstoque do ProdutoRepository
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Produto " + produtoId + " não encontrado"));

            if (!produto.isAtivo()) {
                throw new RegraDeNegocioException("Produto " + produto.getNome() + " está inativo"); //Lança uma exceção caso o produto esteja inativo, indicando que não é possível criar um pedido com produtos inativos
            }

            produto.reservarEstoque(quantidade); //Lança uma exceção caso o estoque do produto seja insuficiente para a quantidade solicitada, indicando que não é possível criar um pedido com produtos sem estoque suficiente
            pedido.adicionarItem(new ItemPedido(produto, quantidade, produto.getPreco())); //Adiciona o item ao pedido
        }

        var pedidoSalvo = pedidoRepository.save(pedido); //Salva o pedido no banco de dados usando o método save do PedidoRepository
        idempotenciaRepository.save(new Idempotencia(chaveIdempotencia, pedidoSalvo, hash)); //Salva o registro de idempotência no banco de dados usando o método save do IdempotenciaRepository, associando a chave de idempotência ao pedido criado e ao hash do request

        return new ResultadoCriacao(pedidoSalvo, false);
    }

    public Pedido buscar(Long id) { //Método para buscar um pedido pelo seu ID, lançando uma exceção caso o pedido não seja encontrado
        return pedidoRepository.buscarComItens(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido " + id + " não encontrado"));
    }

    public Page<Pedido> listar(StatusPedido status, Pageable pageable) { //Método para listar pedidos com filtro por status e paginação, usando o método findByStatus do PedidoRepository
        return status == null
                ? pedidoRepository.findAll(pageable)
                : pedidoRepository.findByStatus(status, pageable);
    }

    @Transactional
    public Pedido cancelar(Long id) { //Método para cancelar um pedido, devolvendo o estoque dos produtos associados ao pedido e lançando exceções caso o pedido não seja encontrado ou não possa ser cancelado
        var pedido = pedidoRepository.buscarComItens(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido " + id + " não encontrado"));

        pedido.cancelar(); 

        var quantidades = pedido.getItens().stream() //stream para agrupar os itens do pedido por produto e somar as quantidades, devolvendo o estoque dos produtos associados ao pedido
                .collect(Collectors.groupingBy(
                        item -> item.getProduto().getId(),
                        TreeMap::new, //treeMap para manter a ordem dos produtos pelo ID
                        Collectors.summingInt(ItemPedido::getQuantidade))); //summingInt para somar as quantidades dos itens do pedido por produto

        for (Map.Entry<Long, Integer> entrada : quantidades.entrySet()) { //loop para iterar sobre as quantidades consolidadas
            var produto = produtoRepository.buscarParaAtualizacaoDeEstoque(entrada.getKey()) //busca o produto com lock pessimista para atualização de estoque usando o método buscarParaAtualizacaoDeEstoque do ProdutoRepository
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Produto " + entrada.getKey() + " não encontrado"));//Lança uma exceção caso o produto não seja encontrado, indicando que não é possível devolver o estoque de um produto inexistente
            produto.devolverEstoque(entrada.getValue()); //devolve o estoque do produto
        }

        return pedido;
    }

    private SortedMap<Long, Integer> consolidarItens(PedidoRequest request) { //Método para consolidar os itens do pedido, somando as quantidades de produtos repetidos e retornando um mapa ordenado pelo ID do produto
        var consolidado = new TreeMap<Long, Integer>();//TreeMap para manter a ordem dos produtos pelo ID
        for (ItemPedidoRequest item : request.itens()) { 
            consolidado.merge(item.produtoId(), item.quantidade(), Integer::sum); //merge para somar as quantidades de produtos repetidos, usando Integer::sum como função de combinação
        }
        return consolidado;
    }

    private String hashDoRequest(PedidoRequest request) { //Método para gerar um hash SHA-256 do request, consolidando os itens do pedido e criando uma string canônica com o formato "produtoId:quantidade|produtoId:quantidade|..."
        String canonico = consolidarItens(request).entrySet().stream()
                .map(entrada -> entrada.getKey() + ":" + entrada.getValue())
                .collect(Collectors.joining("|"));

        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(canonico.getBytes(StandardCharsets.UTF_8));
            var hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) { //Lança uma exceção caso o algoritmo SHA-256 não esteja disponível, indicando que não é possível gerar o hash do request
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }
}