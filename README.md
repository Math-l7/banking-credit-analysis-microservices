# Banking Credit Analysis Microservices 🏦 🛡️

Sistema distribuído de alta escalabilidade para gestão de clientes e processamento de propostas de crédito. O projeto aplica padrões modernos de arquitetura de microsserviços para garantir isolamento, segurança e processamento assíncrono.

## 🚀 Tecnologias Utilizadas

- **Linguagem:** Java 17
- **Framework:** Spring Boot 3.x
- **Spring Cloud:** Eureka Server (Discovery), Spring Cloud Gateway (Routing), OpenFeign (Communication).
- **Mensageria:** RabbitMQ (Processamento assíncrono entre Crédito, Fraude e Notificação).
- **Segurança:** Keycloak (OAuth2, JWT, Role-Based Access Control).
- **Banco de Dados:** PostgreSQL (Estratégia de *Database per Service*).
- **Containerização:** Docker & Docker Compose.

## 🏗️ Arquitetura do Sistema

O sistema foi desenhado seguindo os princípios de **Cloud Native**, garantindo que cada serviço seja independente:

1.  **API Gateway:** Ponto único de entrada, responsável pelo roteamento e segurança.
2.  **Customer Service:** Gestão de dados cadastrais dos clientes.
3.  **Credit Service:** Core business que recebe propostas e orquestra o fluxo de análise.
4.  **Fraud Service:** Worker assíncrono que valida riscos de fraude via RabbitMQ.
5.  **Notification Service:** Serviço reativo que processa alertas aos usuários.
6.  **Service Discovery (Eureka):** Gerencia a localização de todas as instâncias.


---
Desenvolvido por **Matheus Luiz Roza Rodrigues**
[LinkedIn](https://www.linkedin.com/in/matheus-luiz-05a3a237b/) | [GitHub](https://github.com/Math-l7)