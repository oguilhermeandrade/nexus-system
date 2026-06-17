package br.edu.ads.nexus.controller;
import br.edu.ads.nexus.dto.VendaDTO;
import br.edu.ads.nexus.model.Venda;
import br.edu.ads.nexus.service.VendaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/vendas")
@CrossOrigin(origins = "*")
@Tag(name = "Vendas")
@SecurityRequirement(name = "bearerAuth")
public class VendaController {
    @Autowired private VendaService service;
    @GetMapping public List<Venda> listarTodas() { return service.listarTodas(); }
    @GetMapping("/{id}") public Venda buscarPorId(@PathVariable Long id) { return service.buscarPorId(id); }
    @GetMapping("/cliente/{clienteId}") public List<Venda> listarPorCliente(@PathVariable Long clienteId) { return service.listarPorCliente(clienteId); }
    @PostMapping
    @Operation(summary = "Registrar nova venda — desconta estoque automaticamente")
    public ResponseEntity<Venda> registrar(@Valid @RequestBody VendaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir venda (ADMIN) — estorna estoque automaticamente")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
