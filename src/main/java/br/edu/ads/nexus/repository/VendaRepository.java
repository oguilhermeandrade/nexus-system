package br.edu.ads.nexus.repository;
import br.edu.ads.nexus.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
@Repository
public interface VendaRepository extends JpaRepository<Venda, Long> {
    List<Venda> findByClienteId(Long clienteId);
    @Query("SELECT SUM(v.valorTotal) FROM Venda v WHERE v.dataVenda >= :inicio AND v.dataVenda <= :fim")
    BigDecimal faturamentoPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
    @Query("SELECT MONTH(v.dataVenda), SUM(v.valorTotal) FROM Venda v WHERE YEAR(v.dataVenda) = :ano GROUP BY MONTH(v.dataVenda) ORDER BY MONTH(v.dataVenda)")
    List<Object[]> faturamentoPorMes(@Param("ano") int ano);
    @Query("SELECT i.produto.nome, SUM(i.quantidade) as total FROM ItemVenda i GROUP BY i.produto.nome ORDER BY total DESC")
    List<Object[]> topProdutosVendidos();
}
