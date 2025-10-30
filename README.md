# Prática 07 - Segurança com Spring Boot, JWT e Keycloak

Este projeto implementa um Resource Server em Spring Boot 3, utilizando Spring Security e OAuth2, para proteger endpoints REST com tokens JWT emitidos por um servidor Keycloak.

## 1. Ferramentas Necessárias

*   **Java 17+**
*   **Maven** ou **Gradle** (Este projeto usa Maven)
*   **Spring Boot 3+**
*   **Keycloak (versão 21+ recomendada)**
*   **Postman** ou **cURL** para testes

## 2. Configuração do Keycloak (Servidor de Autorização)

Para que a aplicação Spring Boot funcione corretamente, você deve configurar o Keycloak.

**Keycloak deve estar rodando em `http://localhost:8080` (porta padrão).**

### Passos para Configurar o Keycloak

1.  **Instalar e Iniciar o Keycloak:**
    *   Baixe e inicie o Keycloak (ex: usando Docker ou o binário standalone).
    *   Crie um usuário administrador inicial.

2.  **Criar um Realm:**
    *   Crie um novo **Realm** chamado `demo`.

3.  **Criar um Client:**
    *   Dentro do Realm `demo`, crie um **Client** chamado `spring-api`.
    *   **Settings do Client `spring-api`:**
        *   **Access Type:** `confidential`
        *   **Standard Flow Enabled:** `true`
        *   **Direct Access Grants Enabled:** `true`
        *   **Root URL:** `http://localhost:8081` (Ou a porta que você configurou no `application.yml`)
        *   **Valid Redirect URIs:** `http://localhost:8081/*`

4.  **Criar Roles:**
    *   No Realm `demo`, vá em **Roles** e crie duas novas roles:
        *   `user`
        *   `admin`

5.  **Criar Usuários e Atribuir Roles:**
    *   No Realm `demo`, vá em **Users** e crie dois usuários de teste, por exemplo:
        *   **Usuário 1:** `teste_user` (Role: `user`)
        *   **Usuário 2:** `teste_admin` (Roles: `user`, `admin`)
    *   **Importante:** As roles devem ser atribuídas como **Realm Roles** ao usuário.

6.  **Issuer URI:**
    *   O `issuer-uri` configurado no `application.yml` é: `http://localhost:8080/realms/demo`

## 3. Como Rodar a Aplicação Spring Boot

1.  Certifique-se de que o **Keycloak** está rodando e configurado conforme o item 2.
2.  Navegue até a pasta raiz do projeto (`pratica-seguranca`).
3.  Compile e execute a aplicação usando Maven:

    ```bash
    cd Pratica_07_Seguranca
    mvn clean install
    mvn spring-boot:run
    ```

    A aplicação será iniciada na porta `8081`.

## 4. Exemplos de Requisições Autenticadas (Testes)

Você pode usar o Postman ou cURL para testar os endpoints.

### 4.1. Obter um Token JWT

Você precisa obter um token JWT válido do Keycloak usando o fluxo **Direct Access Grants** (para simplificar o teste).

**Endpoint de Token:** `http://localhost:8080/realms/demo/protocol/openid-connect/token`

**Requisição (Exemplo para `teste_user`):**

| Método | URL |
| :--- | :--- |
| `POST` | `http://localhost:8080/realms/demo/protocol/openid-connect/token` |

| Body (x-www-form-urlencoded) | Valor |
| :--- | :--- |
| `grant_type` | `password` |
| `client_id` | `spring-api` |
| `client_secret` | **(Obtenha no Keycloak: Clients -> spring-api -> Credentials)** |
| `username` | `teste_user` |
| `password` | `sua_senha` |

A resposta conterá o `access_token` (JWT).

### 4.2. Testar os Endpoints

Use o `access_token` obtido na requisição anterior.

**Header de Autorização:**
`Authorization: Bearer <seu_token_jwt>`

| Endpoint | Role Requerida | Resultado Esperado (com token de `teste_user`) |
| :--- | :--- | :--- |
| `GET http://localhost:8081/public` | Nenhuma | `200 OK` - "Acesso público" |
| `GET http://localhost:8081/user` | `user` | `200 OK` - "Acesso autenticado" |
| `GET http://localhost:8081/admin` | `admin` | `403 Forbidden` |

**Resultado Esperado (com token de `teste_admin`)**

| Endpoint | Role Requerida | Resultado Esperado (com token de `teste_admin`) |
| :--- | :--- | :--- |
| `GET http://localhost:8081/public` | Nenhuma | `200 OK` - "Acesso público" |
| `GET http://localhost:8081/user` | `user` | `200 OK` - "Acesso autenticado" |
| `GET http://localhost:8081/admin` | `admin` | `200 OK` - "Acesso restrito a admins" |

**Teste sem Token:**

| Endpoint | Role Requerida | Resultado Esperado (sem token) |
| :--- | :--- | :--- |
| `GET http://localhost:8081/user` | `user` | `401 Unauthorized` |
| `GET http://localhost:8081/admin` | `admin` | `401 Unauthorized` |
