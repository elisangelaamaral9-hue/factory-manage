🏭 Production Platform – Full Stack Application
📖 Sobre o Projeto

Aplicação Full Stack desenvolvida para gerenciamento de produtos e sugestão de produção com base no estoque disponível de matérias-primas.

O sistema prioriza produtos com maior valor unitário e calcula automaticamente a quantidade máxima possível de produção.

🧰 Tecnologias Utilizadas

🔹 Backend

Java 17
Spring Boot
Spring Data JPA
H2 Database
Lombok
Maven

🔹 Frontend

Vue + Vite 
JavaScript / TypeScript
Tailwind CSS
HTML5

🎨 Estilização

A interface foi construída utilizando Tailwind CSS, garantindo:

Layout responsivo
Componentização visual limpa
Utilização de utility classes
Organização visual moderna

📂 Estrutura do Projeto
backend/
  controller/
  service/
  repository/
  domain/
  dto/
  mapper/

frontend/
  src/
  components/
  
🚀 Como Executar o Projeto

▶ Backend
mvn spring-boot:run

Ou execute a classe ProductionApplication.

API disponível em:
http://localhost:8080/api/products

H2 Console:
http://localhost:8080/h2-console

▶ Frontend

npm install
npm run dev

Aplicação disponível em:
http://localhost:5173

🔌 Endpoints Principais

Método	Endpoint	Descrição
GET	/api/products	Lista todos os produtos
POST	/api/products	Cria um novo produto
PUT	/api/products/{id}	Atualiza produto
DELETE	/api/products/{id}	Remove produto
GET	/api/products/suggest	Sugestão de produção

🧠 Regras de Negócio

Produtos com maior preço unitário têm prioridade na produção.
A produção é limitada pelo estoque disponível.
O cálculo é baseado na composição do produto (matérias-primas por unidade).

🎯 Objetivo

Projeto desenvolvido demonstrando:

Arquitetura em camadas (Controller → Service → Repository)
Uso de DTO e Mapper
Integração Frontend ↔ Backend
Organização de código e boas práticas
Versionamento com Git

👩‍💻 Desenvolvido por

Elisângela Amaral
