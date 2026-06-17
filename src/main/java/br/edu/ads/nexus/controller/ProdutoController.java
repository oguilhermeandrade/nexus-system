package br.edu.ads.nexus.controller;
import br.edu.ads.nexus.dto.ProdutoDTO;
import br.edu.ads.nexus.model.Produto;
import br.edu.ads.nexus.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/produtos")
@CrossOrigin(origins = "*")
@Tag(name = "Produtos")
@SecurityRequirement(name = "bearerAuth")
public class ProdutoController {
    @Autowired private ProdutoService service;
    @GetMapping public Page<Produto> listarTodos(@PageableDefault(size=10, sort="nome") Pageable p) { return service.listarTodos(p); }
    @GetMapping("/{id}") public Produto buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }
    @GetMapping("/busca") public Page<Produto> buscarPorNome(@RequestParam String nome, @PageableDefault(size=10) Pageable p) { return service.buscarPorNome(nome, p); }
    @GetMapping("/categoria/{categoria}") public Page<Produto> buscarPorCategoria(@PathVariable String categoria, @PageableDefault(size=10) Pageable p) { return service.buscarPorCategoria(categoria, p); }
    @GetMapping("/estoque-baixo") public List<Produto> estoqueBaixo() { return service.estoqueBaixo(); }
    @PostMapping public ResponseEntity<Produto> cadastrar(@Valid @RequestBody ProdutoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrar(dto));
    }
    @PutMapping("/{id}") public Produto atualizar(@PathVariable Long id, @Valid @RequestBody ProdutoDTO dto) { return service.atualizar(id, dto); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@PathVariable Long id) { service.excluir(id); return ResponseEntity.noContent().build(); }
}
