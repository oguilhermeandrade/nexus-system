package br.edu.ads.nexus.dto;
import jakarta.validation.constraints.*;
public class ItemVendaDTO {
    @NotNull public Long produtoId;
    @NotNull @Min(1) public Integer quantidade;
    public Long getProdutoId() { return produtoId; }
    public void setProdutoId(Long p) { this.produtoId = p; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer q) { this.quantidade = q; }
}
