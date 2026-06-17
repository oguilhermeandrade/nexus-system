package br.edu.ads.nexus.controller;
import br.edu.ads.nexus.dto.UsuarioDTO;
import br.edu.ads.nexus.model.Usuario;
import br.edu.ads.nexus.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/usuarios")
@CrossOrigin(origins = "*")
@Tag(name = "Usuários")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {
    @Autowired private UsuarioService service;
    @GetMapping public List<Usuario> listarTodos() { return service.listarTodos(); }
    @GetMapping("/{id}") public Usuario buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }
    @PostMapping public ResponseEntity<Usuario> cadastrar(@Valid @RequestBody UsuarioDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrar(dto));
    }
    @PutMapping("/{id}") public Usuario atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioDTO dto) {
        return service.atualizar(id, dto);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id); return ResponseEntity.noContent().build();
    }
}
