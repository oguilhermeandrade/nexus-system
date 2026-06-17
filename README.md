# ⚡ Nexus Setup Manager

Plataforma de gestão para lojas gamer e informática.

## Stack
Java 17 · Spring Boot 3.2 · Spring Security · JWT · MySQL 8 · Swagger · Docker

## Executando localmente

### Pré-requisitos
- Java 17+, Maven, MySQL 8

### Configurar banco
```sql
CREATE DATABASE nexus_db;
```

### Ajustar senha em application.properties
```properties
spring.datasource.password=SUA_SENHA
```

### Rodar no IntelliJ
Abrir `NexusApplication.java` e clicar em ▶️

Acesse: http://localhost:8080
Swagger: http://localhost:8080/swagger-ui.html

## Executando com Docker
```bash
docker-compose up --build
```

## Credenciais padrão
| Email | Senha | Perfil |
|---|---|---|
| admin@nexus.com | admin123 | ADMIN |
| user@nexus.com | user1234 | USER |

## Endpoints principais
| Método | Endpoint | Descrição |
|---|---|---|
| POST | /auth/login | Login JWT |
| GET/POST/PUT/DELETE | /produtos | Produtos |
| GET/POST/PUT/DELETE | /clientes | Clientes |
| GET/POST/PUT/DELETE | /fornecedores | Fornecedores |
| POST/GET | /vendas | Vendas |
| GET/POST/DELETE | /setups | Setups gamer |
| GET | /dashboard | Estatísticas |
| GET/POST/PUT/DELETE | /usuarios | Usuários |
