package br.edu.ads.nexus.controller;
import br.edu.ads.nexus.dto.ClienteDTO;
import br.edu.ads.nexus.model.Cliente;
import br.edu.ads.nexus.service.ClienteService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/clientes")
@CrossOrigin(origins = "*")
@Tag(name = "Clientes")
@SecurityRequirement(name = "bearerAuth")
public class ClienteController {
    @Autowired private ClienteService service;
    @GetMapping public List<Cliente> listarTodos() { return service.listarTodos(); }
    @GetMapping("/{id}") public Cliente buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }
    @PostMapping public ResponseEntity<Cliente> cadastrar(@Valid @RequestBody ClienteDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrar(dto));
    }
    @PutMapping("/{id}") public Cliente atualizar(@PathVariable Long id, @Valid @RequestBody ClienteDTO dto) { return service.atualizar(id, dto); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@PathVariable Long id) { service.excluir(id); return ResponseEntity.noContent().build(); }
}
