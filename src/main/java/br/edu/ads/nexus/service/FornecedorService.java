package br.edu.ads.nexus.service;
import br.edu.ads.nexus.dto.FornecedorDTO;
import br.edu.ads.nexus.exception.*;
import br.edu.ads.nexus.model.Fornecedor;
import br.edu.ads.nexus.repository.FornecedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class FornecedorService {
    @Autowired private FornecedorRepository repo;
    public List<Fornecedor> listarTodos() { return repo.findAll(); }
    public Fornecedor buscarPorId(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Fornecedor", id));
    }
    public Fornecedor cadastrar(FornecedorDTO dto) {
        Fornecedor f = new Fornecedor();
        f.setNome(dto.getNome()); f.setCnpj(dto.getCnpj());
        f.setEmail(dto.getEmail()); f.setTelefone(dto.getTelefone());
        f.setAtivo(dto.getAtivo() != null ? dto.getAtivo() : true);
        return repo.save(f);
    }
    public Fornecedor atualizar(Long id, FornecedorDTO dto) {
        Fornecedor f = buscarPorId(id);
        f.setNome(dto.getNome()); f.setCnpj(dto.getCnpj());
        f.setEmail(dto.getEmail()); f.setTelefone(dto.getTelefone());
        if (dto.getAtivo() != null) f.setAtivo(dto.getAtivo());
        return repo.save(f);
    }
    public Fornecedor alternarStatus(Long id) {
        Fornecedor f = buscarPorId(id);
        f.setAtivo(!f.getAtivo());
        return repo.save(f);
    }
    public void excluir(Long id) {
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Fornecedor", id);
        repo.deleteById(id);
    }
}
