# Spring Services MCP - Sample Application Guide

This sample shows how to use
[`spring-services-mcp`](https://github.com/OpenElementsLabs/spring-services/tree/main/spring-services-mcp)


The sample tools are tested with the official
[MCP Inspector](https://github.com/modelcontextprotocol/inspector).

| Component | Address |
| --- | --- |
| Sample app | `http://localhost:8085` |
| MCP endpoint | `http://localhost:8085/mcp` |
| mock-oauth2-server | `http://localhost:8080` (issuer `my-realm`) |
| MCP Inspector | `http://localhost:6274` (started with `npx`) |

## Prerequisites

- Java 25
- Maven
- Docker (for PostgreSQL and mock-oauth2-server)
- Node.js (for MCP Inspector)


## Use
`spring-services-mcp` turns the application into an MCP server:

- one endpoint, `POST /mcp` (MCP *Streamable HTTP* transport, JSON-RPC 2.0)
- secured with the library's **API keys** (`X-API-Key` header)
- tools are contributed by `McpToolProvider` beans the module ships no tools of its own


## Setup

### 1. Maven dependencies

The BOM goes in `<dependencyManagement>` the modules are then declared without versions.

```xml
<properties>
    <java.version>25</java.version>
    <spring-services.version>2.0.0</spring-services.version>
</properties>
 
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.open-elements</groupId>
            <artifactId>spring-services-bom</artifactId>
            <version>${spring-services.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
 
<dependencies>
    <dependency>
        <groupId>com.open-elements</groupId>
        <artifactId>spring-services-core</artifactId>
    </dependency>
 
    <dependency>
        <groupId>com.open-elements</groupId>
        <artifactId>spring-services-mcp</artifactId>
    </dependency>
    ...
</dependencies>
```

`spring-services-mcp` brings the MCP Java SDK (`mcp-core`, `mcp-json-jackson3`) and Spring
AI WebMVC transport (`mcp-spring-webmvc`). `spring-services-core` is needed for the API keys and
the JWT security.

### 2. Application properties

`src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: spring-service-sample-mcp
 
  datasource:
    url: jdbc:postgresql://localhost:5432/service_db
    username: postgres
    password: password
 
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: update # fine for a sample; use Flyway + validate in production
    properties:
      jakarta:
        persistence:
          create-database-schemas: true # creates the library's schema oe_spring_services
 
  security:
    oauth2:
      resourceserver:
        jwt:
          # must match the "iss" claim of the tokens exactly
          issuer-uri: http://localhost:8080/my-realm
 
openelements:
  mcp:
    enabled: true # off by default in the library
    server-name: Book Catalog # shown by MCP clients after connecting
    server-version: 1.0.0
 
server:
  port: 8085
```

| Property | Why |
| --- | --- |
| `openelements.mcp.enabled` | Master switch. Without it there is no `/mcp` endpoint, no MCP server and no MCP security chain |
| `openelements.mcp.server-name` / `server-version` | Advertised to the client during `initialize` |
| `create-database-schemas` | Library tables (`users`, `api_keys`, …) live in the schema `oe_spring_services` |
| `issuer-uri` | Required: without a JWT decoder the app does not start |
| `server.port` | mock-oauth2-server runs on 8080 |

Optional MCP properties:

| Property | Default | Meaning |
| --- | --- | --- |
| `openelements.mcp.default-page-size` | `20` | Page size when a paginated tool call omits `size` |
| `openelements.mcp.max-page-size` | `50` | Larger requested sizes are clamped to this |
| `openelements.mcp.auth.api-key.enabled` | `true` | `X-API-Key` authentication on `/mcp` |



### Creating API keys

`spring-services-sample/core` provides an endpoint for getting the accessToken and apiKey start the CoreApplication and use the endpoint to ge the creds 

```http
### Get accessToken form keycloak
POST http://localhost:8080/my-realm/token
Content-Type: application/x-www-form-urlencoded

grant_type=password&client_id=samples-rest-api&username=jhondoe&password=password

> {%
    client.global.set("auth_token", response.body.access_token);
%}


### Create an API-Key (POST request - JWT Authentication)
POST http://localhost:8081/api/api-key
Content-Type: application/json
Authorization: Bearer {{auth_token}}

{
  "name": "MCP Token"
}

> {%
    client.global.set("api_key", response.body.key);
%}

```

## Try It

### 1. Run

```bash
docker compose up -d
./mvnw -pl mcp spring-boot:run
```

### 2. Start MCP Inspector

```bash
npx @modelcontextprotocol/inspector@latest
```

It opens `http://localhost:6274` in the browser. In the left sidebar:

| Field | Value |
| --- | --- |
| Transport Type | `Streamable HTTP` |
| URL | `http://localhost:8081/mcp`|
| Authentication → Custom Headers | Name `X-API-Key`, value `crm_…` |

Click **Connect**.

 


