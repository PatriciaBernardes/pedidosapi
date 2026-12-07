package com.example.patricia.pedidosapi.produto;

import com.example.patricia.pedidosapi.produto.dto.ProdutoRequest;
import com.example.patricia.pedidosapi.produto.dto.ProdutoResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController //Indica que a classe é um controlador REST, responsável por lidar com requisições HTTP e retornar respostas no formato JSON
@RequestMapping("/api/v1/produtos") //Define o caminho base para todas as rotas do controlador, neste caso, "/api/v1/produtos"
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @PostMapping //Indica que o método lida com requisições HTTP POST, geralmente usadas para criar novos recursos
    public ResponseEntity<ProdutoResponse> criar(@Valid @RequestBody ProdutoRequest request,
                                                UriComponentsBuilder uriBuilder) { //Método para criar um novo produto, recebendo os dados do produto no corpo da requisição e validando-os com a anotação @Valid
        var produto = produtoService.criar(request);
        var location = uriBuilder.path("/api/v1/produtos/{id}")
                .buildAndExpand(produto.getId()).toUri();
        return ResponseEntity.created(location).body(ProdutoMapper.toResponse(produto));
    }

    @GetMapping //Indica que o método lida com requisições HTTP GET, geralmente usadas para recuperar recursos
    public ResponseEntity<Page<ProdutoResponse>> listar(
            @PageableDefault(size = 10, sort = "nome") Pageable pageable) { //Método para listar produtos ativos com paginação, recebendo parâmetros de paginação e ordenação na requisição, com valores padrão definidos pela anotação @PageableDefault
        return ResponseEntity.ok(produtoService.listar(pageable).map(ProdutoMapper::toResponse));
    }

    @GetMapping("/{id}") //Indica que o método lida com requisições HTTP GET para um recurso específico, identificado pelo ID fornecido na URL
    public ResponseEntity<ProdutoResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(ProdutoMapper.toResponse(produtoService.buscar(id)));
    }

    @PatchMapping("/{id}") //Indica que o método lida com requisições HTTP PATCH para atualizar um recurso específico, identificado pelo ID fornecido na URL
    public ResponseEntity<ProdutoResponse> atualizar(@PathVariable Long id,
                                                    @Valid @RequestBody ProdutoRequest request) {
        return ResponseEntity.ok(ProdutoMapper.toResponse(produtoService.atualizar(id, request)));
    }

    @DeleteMapping("/{id}") //Indica que o método lida com requisições HTTP DELETE para excluir um recurso específico, identificado pelo ID fornecido na URL
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        produtoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}