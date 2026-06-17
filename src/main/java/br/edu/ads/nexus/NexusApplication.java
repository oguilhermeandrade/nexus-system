package br.edu.ads.nexus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class NexusApplication {
    public static void main(String[] args) {
        SpringApplication.run(NexusApplication.class, args);
        System.out.println("Nexus Setup Manager iniciado!");
        System.out.println("Acesse: http://localhost:8080");
        System.out.println("Swagger: http://localhost:8080/swagger-ui.html");
    }
}
