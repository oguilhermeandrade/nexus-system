package br.edu.ads.nexus.service;
import br.edu.ads.nexus.dto.SetupDTO;
import br.edu.ads.nexus.exception.*;
import br.edu.ads.nexus.model.*;
import br.edu.ads.nexus.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;
@Service
public class SetupService {
    @Autowired private SetupRepository setupRepo;
    @Autowired private ProdutoRepository produtoRepo;

    public List<Setup> listarTodos() { return setupRepo.findAll(); }
    public Setup buscarPorId(Long id) {
        return setupRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Setup", id));
    }
    public Setup cadastrar(SetupDTO dto) { return setupRepo.save(montar(new Setup(), dto)); }
    public Setup atualizar(Long id, SetupDTO dto) {
        return setupRepo.save(montar(buscarPorId(id), dto));
    }
    public void excluir(Long id) {
        if (!setupRepo.existsById(id)) throw new ResourceNotFoundException("Setup", id);
        setupRepo.deleteById(id);
    }
    private Setup montar(Setup setup, SetupDTO dto) {
        setup.setNome(dto.getNome());
        setup.setDescricao(dto.getDescricao());
        setup.setCategoria(dto.getCategoria());
        List<Produto> produtos = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Long pid : dto.getProdutoIds()) {
            Produto p = produtoRepo.findById(pid)
                .orElseThrow(() -> new ResourceNotFoundException("Produto", pid));
            produtos.add(p);
            total = total.add(p.getPreco());
        }
        setup.setProdutos(produtos);
        setup.setPrecoTotal(total);
        return setup;
    }
}
