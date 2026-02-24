# Production Optimizer - Backend

Backend Spring Boot para otimização de produção. Calcula planos de produção otimizados baseado em preço unitário e disponibilidade de matérias-primas.

## 🚀 Features

- ✅ CRUD de Produtos e Matérias-Primas
- ✅ Sugestão automática de produção otimizada
- ✅ Validação completa de entrada
- ✅ Logging estruturado
- ✅ Testes unitários
- ✅ H2 Database (desenvolvimento)
- ✅ API REST documentada

## 📋 Requisitos

- Java 17+
- Maven 3.8+

## 🛠️ Instalação

```bash
git clone <repository>
cd factory-backend-gupy
mvn clean install
```

## ▶️ Executando

A aplicação inicia em: **http://localhost:8080**

### Opção 1: Scripts de Execução (Mais Fácil)

**Windows:**
```bash
run.bat
```

**Linux/Mac:**
```bash
chmod +x run.sh
./run.sh
```

### Opção 2: Rodar com Maven Spring Boot Plugin

```bash
mvn spring-boot:run
```

### Opção 3: Rodar JAR Compilado Manualmente

```bash
cd factory-backend-gupy
mvn clean package -DskipTests
java -jar target/production-optimizer-*.jar
```

## 📚 API Endpoints

A API fornece endpoints REST para gerenciar Produtos e Matérias-Primas.

Para uma documentação detalhada com exemplos de requisição/resposta, validações e status codes, por favor, consulte o arquivo **API_DOCUMENTATION.md**.

## 🗄️ Banco de Dados

**Tipo:** H2 (em memória para desenvolvimento)

**Acessar Console:** http://localhost:8080/h2-console

- **URL:** `jdbc:h2:mem:productiondb`
- **Usuário:** `sa`
- **Senha:** (vazio)

## 🏗️ Arquitetura
```
src/main/java/com/gupy/platform/production/
├── controller/          # REST Controllers
├── domain/             # JPA Entities
├── dto/                # Data Transfer Objects
├── repository/         # JPA Repositories
├── service/            # Business Logic
└── ProductionApplication.java
```

## ✅ Testes

```bash
mvn test
```

## 🔧 Stack

- Spring Boot 3.3.2
- Spring Data JPA
- Hibernate
- H2 Database
- Lombok
- Jakarta Validation
- Maven

## 📝 Licença

MIT
