package br.edu.ads.nexus.dto;
import jakarta.validation.constraints.*;
import java.util.List;
public class SetupDTO {
    @NotBlank(message = "O nome é obrigatório") public String nome;
    public String descricao;
    public String categoria;
    @NotEmpty(message = "O setup deve ter pelo menos um produto")
    public List<Long> produtoIds;
    public String getNome() { return nome; }
    public void setNome(String n) { this.nome = n; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String d) { this.descricao = d; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String c) { this.categoria = c; }
    public List<Long> getProdutoIds() { return produtoIds; }
    public void setProdutoIds(List<Long> p) { this.produtoIds = p; }
}
