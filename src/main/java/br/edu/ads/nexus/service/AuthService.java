package br.edu.ads.nexus.service;
import br.edu.ads.nexus.dto.LoginDTO;
import br.edu.ads.nexus.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import java.util.Map;
@Service
public class AuthService {
    @Autowired private AuthenticationManager authManager;
    @Autowired private JwtService jwtService;
    @Autowired private UserDetailsService userDetailsService;
    public Map<String,String> login(LoginDTO dto) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getSenha()));
        UserDetails ud = userDetailsService.loadUserByUsername(dto.getEmail());
        String token = jwtService.gerarToken(ud);
        return Map.of("token", token, "tipo", "Bearer", "email", dto.getEmail());
    }
}
