package br.edu.ads.nexus.controller;
import br.edu.ads.nexus.dto.FornecedorDTO;
import br.edu.ads.nexus.model.Fornecedor;
import br.edu.ads.nexus.service.FornecedorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/fornecedores")
@CrossOrigin(origins = "*")
@Tag(name = "Fornecedores")
@SecurityRequirement(name = "bearerAuth")
public class FornecedorController {
    @Autowired private FornecedorService service;
    @GetMapping public List<Fornecedor> listarTodos() { return service.listarTodos(); }
    @GetMapping("/{id}") public Fornecedor buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }
    @PostMapping public ResponseEntity<Fornecedor> cadastrar(@Valid @RequestBody FornecedorDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrar(dto));
    }
    @PutMapping("/{id}") public Fornecedor atualizar(@PathVariable Long id, @Valid @RequestBody FornecedorDTO dto) {
        return service.atualizar(id, dto);
    }
    @PatchMapping("/{id}/status")
    @Operation(summary = "Alternar status ativo/inativo do fornecedor")
    public Fornecedor alternarStatus(@PathVariable Long id) {
        return service.alternarStatus(id);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id); return ResponseEntity.noContent().build();
    }
}
