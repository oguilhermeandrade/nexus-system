package br.edu.ads.nexus.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public class ProdutoDTO {
    @NotBlank(message = "O nome é obrigatório") @Size(min=2, max=100) public String nome;
    public String marca;
    public String descricao;
    @NotNull @Positive(message = "Preço deve ser maior que zero") public BigDecimal preco;
    @NotNull @Min(0) public Integer quantidade;
    @NotBlank(message = "A categoria é obrigatória") public String categoria;
    public Long fornecedorId;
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
    public Long getFornecedorId() { return fornecedorId; }
    public void setFornecedorId(Long f) { this.fornecedorId = f; }
}
