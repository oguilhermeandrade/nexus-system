package br.edu.ads.nexus.dto;
import jakarta.validation.constraints.*;
public class ClienteDTO {
    @NotBlank(message = "O nome é obrigatório") public String nome;
    @Email(message = "E-mail inválido") public String email;
    public String telefone;
    public String getNome() { return nome; }
    public void setNome(String n) { this.nome = n; }
    public String getEmail() { return email; }
    public void setEmail(String e) { this.email = e; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String t) { this.telefone = t; }
}
