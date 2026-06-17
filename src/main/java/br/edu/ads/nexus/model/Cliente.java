package br.edu.ads.nexus.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
@Entity
@Table(name = "cliente")
public class Cliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "O nome é obrigatório")
    @Column(nullable = false, length = 100)
    private String nome;
    @Email @Column(length = 100)
    private String email;
    @Column(length = 20)
    private String telefone;
    @Column(nullable = false)
    private LocalDate dataCadastro = LocalDate.now();
    public Cliente() {}
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String n) { this.nome = n; }
    public String getEmail() { return email; }
    public void setEmail(String e) { this.email = e; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String t) { this.telefone = t; }
    public LocalDate getDataCadastro() { return dataCadastro; }
}
