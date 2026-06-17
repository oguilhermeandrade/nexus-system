package br.edu.ads.nexus.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
@Entity
@Table(name = "produto")
public class Produto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "O nome é obrigatório")
    @Size(min = 2, max = 100)
    @Column(nullable = false, length = 100)
    private String nome;
    @Column(length = 60)
    private String marca;
    @Column(length = 255)
    private String descricao;
    @NotNull @Positive(message = "O preço deve ser maior que zero")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;
    @NotNull @Min(0)
    @Column(nullable = false)
    private Integer quantidade = 0;
    @NotBlank(message = "A categoria é obrigatória")
    @Column(nullable = false, length = 50)
    private String categoria;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fornecedor_id")
    private Fornecedor fornecedor;
    public Produto() {}
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String n) { this.nome = n; }
    public String getMarca() { return marca; }
    public void setMarca(String m) { this.marca = m; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String d) { this.descricao = d; }
    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal p) { this.preco = p; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer q) { this.quantidade = q; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String c) { this.categoria = c; }
    public Fornecedor getFornecedor() { return fornecedor; }
    public void setFornecedor(Fornecedor f) { this.fornecedor = f; }
}
