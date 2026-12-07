package com.example.patricia.pedidosapi.pagamento;

import com.example.patricia.pedidosapi.pagamento.dto.PagamentoRequest;
import com.example.patricia.pedidosapi.pagamento.dto.PagamentoResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController //Indica que a classe é um controlador REST, responsável por lidar com requisições HTTP e retornar respostas no formato JSON
@RequestMapping("/api/v1")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @PostMapping("/pedidos/{pedidoId}/pagamentos") //Indica que o método lida com requisições HTTP POST para criar um novo pagamento associado a um pedido específico, identificado pelo ID fornecido na URL
    public ResponseEntity<PagamentoResponse> criar(@PathVariable Long pedidoId,
                                                @Valid @RequestBody PagamentoRequest request,
                                                UriComponentsBuilder uriBuilder) {
        var pagamento = pagamentoService.criar(pedidoId, request);
        var location = uriBuilder.path("/api/v1/pagamentos/{id}")
                .buildAndExpand(pagamento.getId()).toUri();
        return ResponseEntity.created(location).body(PagamentoMapper.toResponse(pagamento));
    }

    @GetMapping("/pedidos/{pedidoId}/pagamentos") //Indica que o método lida com requisições HTTP GET para listar todos os pagamentos associados a um pedido específico, identificado pelo ID fornecido na URL
    public ResponseEntity<List<PagamentoResponse>> listar(@PathVariable Long pedidoId) {
        var lista = pagamentoService.listarPorPedido(pedidoId).stream()
                .map(PagamentoMapper::toResponse) //Mapeia cada objeto Pagamento retornado pelo serviço para um objeto PagamentoResponse, que será enviado como corpo da resposta
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PostMapping("/pagamentos/{id}/aprovacao") //Indica que o método lida com requisições HTTP POST para aprovar um pagamento específico, identificado pelo ID fornecido na URL
    public ResponseEntity<PagamentoResponse> aprovar(@PathVariable Long id) {
        return ResponseEntity.ok(PagamentoMapper.toResponse(pagamentoService.aprovar(id))); //Retorna uma resposta HTTP 200 OK com o corpo contendo os detalhes do pagamento aprovado, mapeados para um objeto PagamentoResponse
    }

    @PostMapping("/pagamentos/{id}/recusa") //Indica que o método lida com requisições HTTP POST para recusar um pagamento específico, identificado pelo ID fornecido na URL
    public ResponseEntity<PagamentoResponse> recusar(@PathVariable Long id) {
        return ResponseEntity.ok(PagamentoMapper.toResponse(pagamentoService.recusar(id))); //Retorna uma resposta HTTP 200 OK com o corpo contendo os detalhes do pagamento recusado, mapeados para um objeto PagamentoResponse
    }
}