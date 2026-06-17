package br.edu.ads.nexus.config;

import br.edu.ads.nexus.model.*;
import br.edu.ads.nexus.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private FornecedorRepository fornecedorRepo;
    @Autowired private ProdutoRepository produtoRepo;
    @Autowired private PasswordEncoder encoder;

    @Override
    public void run(String... args) {

        if (!usuarioRepo.existsByEmail("admin@nexus.com")) {
            Usuario admin = new Usuario();
            admin.setNome("Administrador");
            admin.setEmail("admin@nexus.com");
            admin.setSenha(encoder.encode("admin123"));
            admin.setRole(Usuario.Role.ADMIN);
            usuarioRepo.save(admin);
            System.out.println("✅ Admin criado: admin@nexus.com / admin123");
        }

        if (!usuarioRepo.existsByEmail("user@nexus.com")) {
            Usuario user = new Usuario();
            user.setNome("Vendedor");
            user.setEmail("user@nexus.com");
            user.setSenha(encoder.encode("user1234"));
            user.setRole(Usuario.Role.USER);
            usuarioRepo.save(user);
            System.out.println("✅ Vendedor criado: user@nexus.com / user1234");
        }

        if (fornecedorRepo.count() == 0) {
            Fornecedor f1 = new Fornecedor(); f1.setNome("Logitech Brasil"); f1.setCnpj("12.345.678/0001-90"); f1.setEmail("vendas@logitech.com.br"); f1.setTelefone("(11) 99999-0001");
            Fornecedor f2 = new Fornecedor(); f2.setNome("HyperX Distribuidora"); f2.setCnpj("98.765.432/0001-10"); f2.setEmail("contato@hyperx.com.br"); f2.setTelefone("(11) 99999-0002");
            Fornecedor f3 = new Fornecedor(); f3.setNome("Redragon Imports"); f3.setCnpj("11.222.333/0001-44"); f3.setEmail("comercial@redragon.com.br"); f3.setTelefone("(11) 99999-0003");
            fornecedorRepo.save(f1);
            fornecedorRepo.save(f2);
            fornecedorRepo.save(f3);
        }

        if (produtoRepo.count() == 0) {
            Fornecedor logitech = fornecedorRepo.findByNomeContainingIgnoreCase("Logitech").get(0);
            Fornecedor hyperx   = fornecedorRepo.findByNomeContainingIgnoreCase("HyperX").get(0);
            Fornecedor redragon = fornecedorRepo.findByNomeContainingIgnoreCase("Redragon").get(0);

            salvar("Mouse Logitech G Pro X",      "Logitech",  "Mouse gamer sem fio profissional",      new BigDecimal("699.90"),  15, "Mouse",        logitech);
            salvar("Teclado Mecânico HyperX Alloy","HyperX",   "Teclado mecânico com switch Red",       new BigDecimal("599.90"),  10, "Teclado",      hyperx);
            salvar("Headset HyperX Cloud III",     "HyperX",   "Headset gamer com DTS 7.1",             new BigDecimal("799.90"),   8, "Headset",      hyperx);
            salvar("Monitor LG 27\" 144Hz",        "LG",       "Monitor gamer Full HD 144Hz",           new BigDecimal("1899.90"),  5, "Monitor",      null);
            salvar("Cadeira Gamer DXRacer",        "DXRacer",  "Cadeira ergonômica para gamers",        new BigDecimal("2499.90"),  3, "Cadeira",      null);
            salvar("SSD Kingston 1TB NVMe",        "Kingston", "SSD NVMe velocidade 3500MB/s",          new BigDecimal("499.90"),  20, "Armazenamento",null);
            salvar("Memória RAM Corsair 32GB",     "Corsair",  "RAM DDR5 6000MHz RGB",                  new BigDecimal("699.90"),  12, "Memória",      null);
            salvar("Placa de Vídeo RTX 4060",      "NVIDIA",   "GPU para 1080p e 1440p",                new BigDecimal("2999.90"),  4, "GPU",          null);
            salvar("Mouse Redragon Cobra",         "Redragon", "Mouse gamer com fio 12400 DPI",         new BigDecimal("179.90"),  25, "Mouse",        redragon);
            salvar("Teclado Redragon Kumara",      "Redragon", "Teclado mecânico RGB switch Blue",      new BigDecimal("229.90"),  18, "Teclado",      redragon);

            System.out.println("✅ Produtos de exemplo inseridos.");
        }
    }

    private void salvar(String nome, String marca, String desc, BigDecimal preco, int qtd, String cat, Fornecedor f) {
        Produto p = new Produto();
        p.setNome(nome);
        p.setMarca(marca);
        p.setDescricao(desc);
        p.setPreco(preco);
        p.setQuantidade(qtd);
        p.setCategoria(cat);
        p.setFornecedor(f);
        produtoRepo.save(p);
    }
}
