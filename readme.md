# EcoService - Sistema de Monitoramento de Energia

API REST para monitoramento e gestão de consumo de energia, desenvolvida com **Spring Boot 3.2.1**, **PostgreSQL** e containerizada com **Docker**.

## Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.2.1**
- **Spring Security** (Autenticação JWT)
- **Spring Data JPA**
- **PostgreSQL 15**
- **Flyway** (Migração de banco de dados)
- **Docker & Docker Compose**
- **Swagger/OpenAPI 3** (Documentação)

## 🚀 Execução da Aplicação

### Pré-requisitos
- Docker e Docker Compose
- JDK 17+ (opcional, apenas para desenvolvimento)

### Execução com Docker
```bash
# 1. Compilar a aplicação
./mvnw clean package -DskipTests

# 2. Iniciar os serviços (PostgreSQL + API)
docker-compose up --build -d

# 3. Verificar se os containers estão rodando
docker-compose ps
```

A aplicação estará disponível em:
- **API:** http://localhost:8080
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **PostgreSQL:** localhost:5432

### Parar os serviços
```bash
docker-compose down
```

## 🧪 Testes Automatizados

Este projeto utiliza **Cucumber BDD** com **JUnit** para testes de integração da API.

### Tecnologias de Teste
- **Cucumber 7.18.1** - Framework BDD (Gherkin)
- **JUnit** - Runner de testes
- **Rest Assured 5.5.0** - Testes de API REST
- **JSON Schema Validator** - Validação de contratos

### Executar Testes
```bash
# Executar todos os testes (incluindo o TestRunner)
./mvnw test

# Para executar com tags diferentes, edite o TestRunner.java
```

### Cenários de Teste

#### 📋 Features Disponíveis
- **`CadastroUsuario.feature`** - Cadastro e autenticação de usuários
- **`Cadastro_monitoramento_equipamentos.feature`** - Gestão de equipamentos e leituras

#### 📊 Relatórios
Após executar os testes, o relatório HTML é gerado em:
```
target/cucumber-reports.html
```

### Configuração do TestRunner
```java
@RunWith(Cucumber.class)
@CucumberOptions(
    features = "src/test/resources/features",
    glue = {"steps", "hook"},
    tags = "@regressivo",
    plugin = {"html:target/cucumber-reports.html"}
)
```

## 📁 Estrutura do Projeto

```
src/
├── main/java/br/com/fiap/ecoservice/
│   ├── auth/          # Configuração de segurança JWT
│   ├── controller/    # Controllers REST
│   ├── dto/          # Data Transfer Objects
│   ├── model/        # Entidades JPA
│   ├── repository/   # Repositórios JPA
│   └── service/      # Regras de negócio
├── main/resources/
│   ├── application.properties
│   └── db/migration/ # Scripts Flyway
└── test/
    ├── java/         # Testes BDD (Cucumber)
    └── resources/
        ├── features/ # Arquivos .feature (Gherkin)
        └── schemas/  # Schemas JSON para validação
```

## Configuração de Banco

### PostgreSQL (Produção)
```properties
spring.datasource.url=jdbc:postgresql://postgres:5432/ecoservice
spring.datasource.username=ecouser
spring.datasource.password=ecopass
```

### Flyway Migrations
As migrações estão em `src/main/resources/db/migration/`:
- `V1__usuario_create.sql`
- `V2__power_create.sql`
- `V3__inserts_teste.sql`
- `V4__seed_test_login_user.sql`

## Autenticação

A API utiliza **JWT (JSON Web Token)** para autenticação:

- **Endpoint de login:** `POST /auth/login`
- **Token válido por:** 1 hora (3.600.000ms)
- **Header:** `Authorization: Bearer {token}`

## 📖 Documentação da API

A documentação interativa está disponível via **Swagger UI**:
- **URL:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs