package br.edu.ads.nexus.service;
import br.edu.ads.nexus.dto.ClienteDTO;
import br.edu.ads.nexus.exception.*;
import br.edu.ads.nexus.model.Cliente;
import br.edu.ads.nexus.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class ClienteService {
    @Autowired private ClienteRepository repo;
    public List<Cliente> listarTodos() { return repo.findAll(); }
    public Cliente buscarPorId(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Cliente", id));
    }
    public Cliente cadastrar(ClienteDTO dto) {
        Cliente c = new Cliente();
        c.setNome(dto.getNome()); c.setEmail(dto.getEmail()); c.setTelefone(dto.getTelefone());
        return repo.save(c);
    }
    public Cliente atualizar(Long id, ClienteDTO dto) {
        Cliente c = buscarPorId(id);
        c.setNome(dto.getNome()); c.setEmail(dto.getEmail()); c.setTelefone(dto.getTelefone());
        return repo.save(c);
    }
    public void excluir(Long id) {
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Cliente", id);
        repo.deleteById(id);
    }
}
