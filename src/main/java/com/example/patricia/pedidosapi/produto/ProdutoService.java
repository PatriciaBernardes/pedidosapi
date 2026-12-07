package com.example.patricia.pedidosapi.produto;

import com.example.patricia.pedidosapi.pedido.PedidoRepository;
import com.example.patricia.pedidosapi.pedido.StatusPedido;
import com.example.patricia.pedidosapi.produto.dto.ProdutoRequest;
import com.example.patricia.pedidosapi.shared.erro.RecursoNaoEncontradoException;
import com.example.patricia.pedidosapi.shared.erro.RegraDeNegocioException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;

    public ProdutoService(ProdutoRepository produtoRepository, PedidoRepository pedidoRepository) {
        this.produtoRepository = produtoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional
    public Produto criar(ProdutoRequest request) {
        if (produtoRepository.existsByNomeIgnoreCase(request.nome())) { //Verifica se já existe um produto com o mesmo nome (ignorando maiúsculas e minúsculas) usando o método existsByNomeIgnoreCase do ProdutoRepository
            throw new RegraDeNegocioException("Já existe produto com o nome " + request.nome());
        }
        var produto = new Produto(request.nome(), request.descricao(), request.preco(), request.estoque()); //Cria um novo produto usando os dados do request
        return produtoRepository.save(produto);
    }

    public Produto buscar(Long id) { //Método para buscar um produto pelo seu ID, lançando uma exceção caso o produto não seja encontrado
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto " + id + " não encontrado"));
    }

    public Page<Produto> listar(Pageable pageable) { //Método para listar produtos ativos com paginação, usando o método findByAtivoTrue do ProdutoRepository
        return produtoRepository.findByAtivoTrue(pageable);
    }

    @Transactional
    public Produto atualizar(Long id, ProdutoRequest request) {//Método para atualizar os dados de um produto, buscando o produto pelo ID e atualizando seus atributos com os dados do request
        var produto = buscar(id);
        produto.atualizarDados(request.nome(), request.descricao(), request.preco());
        return produto;
    }

    @Transactional
    public void desativar(Long id) { //Método para desativar um produto, verificando se ele participa de pedidos ativos e lançando uma exceção caso participe
        buscar(id).desativar();
    }

    @Transactional
    public void excluir(Long id) { //Método para excluir um produto, verificando se ele participa de pedidos ativos e lançando uma exceção caso participe, além de buscar o produto pelo ID antes de excluí-lo
        var produto = buscar(id);
        boolean temPedidoAtivo = pedidoRepository
                .existsByItens_Produto_IdAndStatusNot(id, StatusPedido.CANCELADO);
        if (temPedidoAtivo) {
            throw new RegraDeNegocioException(
                    "Produto " + id + " participa de pedidos ativos e não pode ser excluído");
        }
        produtoRepository.delete(produto);
    }
}