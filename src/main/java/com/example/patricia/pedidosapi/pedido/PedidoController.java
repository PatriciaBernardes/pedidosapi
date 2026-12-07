package com.example.patricia.pedidosapi.pedido;

import com.example.patricia.pedidosapi.pedido.dto.PedidoRequest;
import com.example.patricia.pedidosapi.pedido.dto.PedidoResponse;
import com.example.patricia.pedidosapi.pedido.dto.PedidoResumoResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController //Indica que a classe é um controlador REST, responsável por lidar com requisições HTTP e retornar respostas no formato JSON
@RequestMapping("/api/v1/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping //Indica que o método lida com requisições HTTP POST, geralmente usadas para criar novos recursos
    public ResponseEntity<PedidoResponse> criar(
            @RequestHeader(value = "Idempotency-Key", required = false) String chave, //Recebe o valor do header "Idempotency-Key" da requisição, que é usado para garantir a idempotência na criação de pedidos
            @Valid @RequestBody PedidoRequest request, //Recebe o corpo da requisição contendo os dados do pedido a ser criado, validando-os com a anotação @Valid
            UriComponentsBuilder uriBuilder) {

        var resultado = pedidoService.criarPedido(chave, request);
        var body = PedidoMapper.toResponse(resultado.pedido()); //Mapeia o objeto Pedido retornado pelo serviço para um objeto PedidoResponse, que será enviado como corpo da resposta

        if (resultado.replay()) {
            return ResponseEntity.ok()
                    .header("Idempotency-Replayed", "true") //Adiciona um header "Idempotency-Replayed" com valor "true" na resposta, indicando que a requisição foi repetida e o pedido já existia
                    .body(body);
        }

        var location = uriBuilder.path("/api/v1/pedidos/{id}") //Constrói a URI do recurso recém-criado, substituindo o placeholder "{id}" pelo ID do pedido criado
                .buildAndExpand(resultado.pedido().getId()).toUri();

        return ResponseEntity.created(location) //Retorna uma resposta HTTP 201 Created, com o header "Location" apontando para a URI do recurso recém-criado
                .header("Idempotency-Replayed", "false")
                .body(body);
    }

    @GetMapping //Indica que o método lida com requisições HTTP GET, geralmente usadas para recuperar recursos
    public ResponseEntity<Page<PedidoResumoResponse>> listar( //Método para listar pedidos com paginação e filtro por status
            @RequestParam(required = false) StatusPedido status,
            @PageableDefault(size = 10, sort = "criadoEm") Pageable pageable) {
        return ResponseEntity.ok(pedidoService.listar(status, pageable).map(PedidoMapper::toResumo));
    }

    @GetMapping("/{id}") //Indica que o método lida com requisições HTTP GET para um recurso específico, identificado pelo ID fornecido na URL
    public ResponseEntity<PedidoResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(PedidoMapper.toResponse(pedidoService.buscar(id)));
    }

    @PostMapping("/{id}/cancelamento") //Indica que o método lida com requisições HTTP POST para cancelar um pedido específico, identificado pelo ID fornecido na URL
    public ResponseEntity<PedidoResponse> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(PedidoMapper.toResponse(pedidoService.cancelar(id)));
    }
}