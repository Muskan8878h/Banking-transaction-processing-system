# Architecture

## System overview

```mermaid
flowchart LR
    user[Admin / Customer]
    subgraph client["Client"]
        ui[React + Vite]
    end
    subgraph api["Spring Boot API"]
        security[Spring Security<br/>HTTP Basic]
        controllers[REST Controllers]
        services[Services<br/>business rules + transaction handling]
        repositories[Spring Data JPA]
        security --> controllers --> services --> repositories
    end
    subgraph data["Persistence"]
        mysql[(MySQL 8<br/>users · customers · accounts<br/>transactions · audit · failures)]
    end

    user --> ui
    ui -->|HTTP / JSON REST| security
    repositories -->|Hibernate / JDBC| mysql
```

## Responsibilities

| Layer | Responsibility |
|---|---|
| React + Vite | Admin and customer workflows |
| Controllers + Spring Security | Authenticated REST endpoints and role checks |
| Services | Account access, transaction rules, reporting, and audit/failure handling |
| Spring Data JPA + MySQL | Persistence, relationships, constraints, and indexes |

Transfers are processed by the service layer and persist their transaction and
account changes within the database transaction.

## Stack

Java 21 · Spring Boot · Spring Security · Spring Data JPA · MySQL 8 · React · Vite
