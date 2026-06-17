package br.edu.ads.nexus.controller;
import br.edu.ads.nexus.dto.LoginDTO;
import br.edu.ads.nexus.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
@Tag(name = "Autenticação")
public class AuthController {
    @Autowired private AuthService authService;
    @PostMapping("/login")
    @Operation(summary = "Login e geração de token JWT")
    public ResponseEntity<Map<String,String>> login(@Valid @RequestBody LoginDTO dto) {
        return ResponseEntity.ok(authService.login(dto));
    }
}
