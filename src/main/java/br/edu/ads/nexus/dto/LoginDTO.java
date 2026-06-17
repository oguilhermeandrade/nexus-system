package br.edu.ads.nexus.dto;
import jakarta.validation.constraints.*;
public class LoginDTO {
    @NotBlank @Email public String email;
    @NotBlank public String senha;
    public String getEmail() { return email; }
    public void setEmail(String e) { this.email = e; }
    public String getSenha() { return senha; }
    public void setSenha(String s) { this.senha = s; }
}
