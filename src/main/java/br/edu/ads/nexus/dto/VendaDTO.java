package br.edu.ads.nexus.dto;
import jakarta.validation.constraints.*;
import java.util.List;
public class VendaDTO {
    @NotNull(message = "O cliente é obrigatório") public Long clienteId;
    @NotEmpty(message = "A venda deve ter pelo menos um item")
    public List<ItemVendaDTO> itens;
    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long c) { this.clienteId = c; }
    public List<ItemVendaDTO> getItens() { return itens; }
    public void setItens(List<ItemVendaDTO> i) { this.itens = i; }
}
