package br.edu.ads.nexus.dto;
import br.edu.ads.nexus.model.Usuario;
import jakarta.validation.constraints.*;
public class UsuarioDTO {
    @NotBlank @Size(min=2, max=100) public String nome;
    @NotBlank @Email public String email;
    @Size(min=8, message="Mínimo 8 caracteres") public String senha;
    public Usuario.Role role = Usuario.Role.USER;
    public String getNome() { return nome; }
    public void setNome(String n) { this.nome = n; }
    public String getEmail() { return email; }
    public void setEmail(String e) { this.email = e; }
    public String getSenha() { return senha; }
    public void setSenha(String s) { this.senha = s; }
    public Usuario.Role getRole() { return role; }
    public void setRole(Usuario.Role r) { this.role = r; }
}
