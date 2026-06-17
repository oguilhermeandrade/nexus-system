package br.edu.ads.nexus.service;
import br.edu.ads.nexus.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
@Service
public class DashboardService {
    @Autowired private ProdutoRepository produtoRepo;
    @Autowired private ClienteRepository clienteRepo;
    @Autowired private FornecedorRepository fornecedorRepo;
    @Autowired private VendaRepository vendaRepo;
    @Autowired private SetupRepository setupRepo;

    public Map<String, Object> getEstatisticas() {
        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime fimMes    = LocalDateTime.now();
        BigDecimal faturamento  = vendaRepo.faturamentoPeriodo(inicioMes, fimMes);

        // Estoque crítico
        List<Map<String,Object>> estoqueBaixo = produtoRepo.findByQuantidadeLessThanEqual(5)
            .stream().filter(p -> p.getQuantidade() > 0).map(p -> {
                Map<String,Object> m = new LinkedHashMap<>();
                m.put("id", p.getId()); m.put("nome", p.getNome());
                m.put("categoria", p.getCategoria()); m.put("quantidade", p.getQuantidade());
                return m;
            }).toList();

        List<Map<String,Object>> semEstoque = produtoRepo.findByQuantidadeLessThanEqual(0)
            .stream().filter(p -> p.getQuantidade() == 0).map(p -> {
                Map<String,Object> m = new LinkedHashMap<>();
                m.put("id", p.getId()); m.put("nome", p.getNome()); m.put("categoria", p.getCategoria());
                return m;
            }).toList();

        // Top 5 produtos mais vendidos
        List<Map<String,Object>> topProdutos = vendaRepo.topProdutosVendidos()
            .stream().limit(5).map(row -> {
                Map<String,Object> m = new LinkedHashMap<>();
                m.put("nome", row[0]); m.put("totalVendido", row[1]);
                return m;
            }).toList();

        // Faturamento por mês (ano atual)
        List<Map<String,Object>> porMes = vendaRepo.faturamentoPorMes(LocalDate.now().getYear())
            .stream().map(row -> {
                Map<String,Object> m = new LinkedHashMap<>();
                String[] meses = {"","Jan","Fev","Mar","Abr","Mai","Jun","Jul","Ago","Set","Out","Nov","Dez"};
                m.put("mes", meses[((Number) row[0]).intValue()]);
                m.put("faturamento", row[1]);
                return m;
            }).toList();

        Map<String,Object> stats = new LinkedHashMap<>();
        stats.put("totalProdutos",      produtoRepo.count());
        stats.put("totalClientes",      clienteRepo.count());
        stats.put("totalFornecedores",  fornecedorRepo.count());
        stats.put("totalVendas",        vendaRepo.count());
        stats.put("totalSetups",        setupRepo.count());
        stats.put("faturamentoMes",     faturamento != null ? faturamento : BigDecimal.ZERO);
        stats.put("totalEstoqueBaixo",  estoqueBaixo.size());
        stats.put("totalSemEstoque",    semEstoque.size());
        stats.put("estoqueBaixo",       estoqueBaixo);
        stats.put("semEstoque",         semEstoque);
        stats.put("topProdutos",        topProdutos);
        stats.put("faturamentoPorMes",  porMes);
        return stats;
    }
}
