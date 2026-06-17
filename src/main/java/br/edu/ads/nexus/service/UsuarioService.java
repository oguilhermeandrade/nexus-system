package br.edu.ads.nexus.service;
import br.edu.ads.nexus.dto.UsuarioDTO;
import br.edu.ads.nexus.exception.*;
import br.edu.ads.nexus.model.Usuario;
import br.edu.ads.nexus.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class UsuarioService {
    @Autowired private UsuarioRepository repo;
    @Autowired private PasswordEncoder encoder;
    public List<Usuario> listarTodos() { return repo.findAll(); }
    public Usuario buscarPorId(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuário", id));
    }
    public Usuario cadastrar(UsuarioDTO dto) {
        if (repo.existsByEmail(dto.getEmail())) throw new BusinessException("E-mail já cadastrado: " + dto.getEmail());
        Usuario u = new Usuario();
        u.setNome(dto.getNome()); u.setEmail(dto.getEmail());
        u.setSenha(encoder.encode(dto.getSenha()));
        u.setRole(dto.getRole() != null ? dto.getRole() : Usuario.Role.USER);
        return repo.save(u);
    }
    public Usuario atualizar(Long id, UsuarioDTO dto) {
        Usuario u = buscarPorId(id);
        if (!u.getEmail().equals(dto.getEmail()) && repo.existsByEmail(dto.getEmail()))
            throw new BusinessException("E-mail já cadastrado.");
        u.setNome(dto.getNome()); u.setEmail(dto.getEmail());
        if (dto.getSenha() != null && !dto.getSenha().isBlank()) u.setSenha(encoder.encode(dto.getSenha()));
        if (dto.getRole() != null) u.setRole(dto.getRole());
        return repo.save(u);
    }
    public void excluir(Long id) {
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Usuário", id);
        repo.deleteById(id);
    }
}
