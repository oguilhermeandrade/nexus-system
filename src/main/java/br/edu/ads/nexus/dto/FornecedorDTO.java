package br.edu.ads.nexus.dto;
import jakarta.validation.constraints.*;
public class FornecedorDTO {
    @NotBlank(message = "O nome é obrigatório") public String nome;
    public String cnpj;
    @Email(message = "E-mail inválido") public String email;
    public String telefone;
    public Boolean ativo = true;
    public String getNome() { return nome; }
    public void setNome(String n) { this.nome = n; }
    public String getCnpj() { return cnpj; }
    public void setCnpj(String c) { this.cnpj = c; }
    public String getEmail() { return email; }
    public void setEmail(String e) { this.email = e; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String t) { this.telefone = t; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean a) { this.ativo = a; }
}
