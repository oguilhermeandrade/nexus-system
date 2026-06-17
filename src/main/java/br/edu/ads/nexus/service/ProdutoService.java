package br.edu.ads.nexus.service;
import br.edu.ads.nexus.dto.ProdutoDTO;
import br.edu.ads.nexus.exception.*;
import br.edu.ads.nexus.model.*;
import br.edu.ads.nexus.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class ProdutoService {
    @Autowired private ProdutoRepository repo;
    @Autowired private FornecedorRepository fornecedorRepo;
    public Page<Produto> listarTodos(Pageable p) { return repo.findAll(p); }
    public Produto buscarPorId(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Produto", id));
    }
    public Page<Produto> buscarPorNome(String nome, Pageable p) { return repo.findByNomeContainingIgnoreCase(nome, p); }
    public Page<Produto> buscarPorCategoria(String cat, Pageable p) { return repo.findByCategoriaIgnoreCase(cat, p); }
    public List<Produto> estoqueBaixo() { return repo.findByQuantidadeLessThanEqual(5); }
    public Produto cadastrar(ProdutoDTO dto) {
        Produto p = mapear(new Produto(), dto);
        return repo.save(p);
    }
    public Produto atualizar(Long id, ProdutoDTO dto) {
        Produto p = buscarPorId(id);
        return repo.save(mapear(p, dto));
    }
    public void excluir(Long id) {
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Produto", id);
        repo.deleteById(id);
    }
    private Produto mapear(Produto p, ProdutoDTO dto) {
        p.setNome(dto.getNome()); p.setMarca(dto.getMarca());
        p.setDescricao(dto.getDescricao()); p.setPreco(dto.getPreco());
        p.setQuantidade(dto.getQuantidade()); p.setCategoria(dto.getCategoria());
        if (dto.getFornecedorId() != null)
            p.setFornecedor(fornecedorRepo.findById(dto.getFornecedorId())
                .orElseThrow(() -> new ResourceNotFoundException("Fornecedor", dto.getFornecedorId())));
        else p.setFornecedor(null);
        return p;
    }
}
