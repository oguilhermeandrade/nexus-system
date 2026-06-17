package br.edu.ads.nexus.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity
@Table(name = "fornecedor")
public class Fornecedor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "O nome é obrigatório")
    @Column(nullable = false, length = 100)
    private String nome;
    @Column(length = 18, unique = true)
    private String cnpj;
    @Email(message = "E-mail inválido")
    @Column(length = 100)
    private String email;
    @Column(length = 20)
    private String telefone;
    @Column(nullable = false)
    private Boolean ativo = true;
    public Fornecedor() {}
    public Long getId() { return id; }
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
