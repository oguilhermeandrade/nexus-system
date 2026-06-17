package br.edu.ads.nexus.controller;
import br.edu.ads.nexus.dto.SetupDTO;
import br.edu.ads.nexus.model.Setup;
import br.edu.ads.nexus.service.SetupService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/setups")
@CrossOrigin(origins = "*")
@Tag(name = "Setups Gamer")
@SecurityRequirement(name = "bearerAuth")
public class SetupController {
    @Autowired private SetupService service;
    @GetMapping public List<Setup> listarTodos() { return service.listarTodos(); }
    @GetMapping("/{id}") public Setup buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }
    @PostMapping public ResponseEntity<Setup> cadastrar(@Valid @RequestBody SetupDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrar(dto));
    }
    @PutMapping("/{id}") public Setup atualizar(@PathVariable Long id, @Valid @RequestBody SetupDTO dto) { return service.atualizar(id, dto); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> excluir(@PathVariable Long id) { service.excluir(id); return ResponseEntity.noContent().build(); }
}
