package br.edu.ads.nexus.repository;
import br.edu.ads.nexus.model.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    Page<Produto> findByNomeContainingIgnoreCase(String nome, Pageable pageable);
    Page<Produto> findByCategoriaIgnoreCase(String categoria, Pageable pageable);
    List<Produto> findByQuantidadeLessThanEqual(int limite);
    @Query("SELECT DISTINCT p.categoria FROM Produto p ORDER BY p.categoria")
    List<String> findAllCategorias();
    @Query("SELECT SUM(p.quantidade) FROM Produto p")
    Long sumQuantidadeTotal();
    @Query("SELECT COUNT(p) FROM Produto p WHERE p.quantidade = 0")
    long countSemEstoque();
}
