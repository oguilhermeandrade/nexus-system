package br.edu.ads.nexus.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity
@Table(name = "usuario")
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "O nome é obrigatório")
    @Column(nullable = false, length = 100)
    private String nome;
    @NotBlank @Email(message = "E-mail inválido")
    @Column(nullable = false, unique = true, length = 100)
    private String email;
    @NotBlank @Column(nullable = false)
    private String senha;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;
    public enum Role { ADMIN, USER }
    public Usuario() {}
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String n) { this.nome = n; }
    public String getEmail() { return email; }
    public void setEmail(String e) { this.email = e; }
    public String getSenha() { return senha; }
    public void setSenha(String s) { this.senha = s; }
    public Role getRole() { return role; }
    public void setRole(Role r) { this.role = r; }
}
