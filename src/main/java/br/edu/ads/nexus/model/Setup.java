package br.edu.ads.nexus.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
@Entity
@Table(name = "setup")
public class Setup {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "O nome é obrigatório")
    @Column(nullable = false, length = 100)
    private String nome;
    @Column(length = 255)
    private String descricao;
    @Column(length = 50)
    private String categoria;
    @Column(precision = 10, scale = 2)
    private BigDecimal precoTotal = BigDecimal.ZERO;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "setup_produto",
        joinColumns = @JoinColumn(name = "setup_id"),
        inverseJoinColumns = @JoinColumn(name = "produto_id"))
    private List<Produto> produtos;
    public Setup() {}
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String n) { this.nome = n; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String d) { this.descricao = d; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String c) { this.categoria = c; }
    public BigDecimal getPrecoTotal() { return precoTotal; }
    public void setPrecoTotal(BigDecimal p) { this.precoTotal = p; }
    public List<Produto> getProdutos() { return produtos; }
    public void setProdutos(List<Produto> p) { this.produtos = p; }
}
