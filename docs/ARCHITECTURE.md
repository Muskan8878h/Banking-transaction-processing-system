# Architecture

## System overview

```mermaid
flowchart TB
    subgraph frontend["Users & Client"]
        direction LR
        user[Admin / Customer]
        subgraph client["Client"]
            direction TB
            ui[React + Vite]
        end
        user --> ui
    end

    subgraph api["Spring Boot API"]
        direction LR
        security[Spring Security<br/>HTTP Basic]
        controllers[REST Controllers]
        services[Services<br/>business rules + transaction handling]
        repositories[Spring Data JPA]
        security --> controllers --> services --> repositories
    end

    subgraph data["Persistence"]
        mysql[(MySQL 8<br/>users · customers · accounts<br/>transactions · audit · failures)]
    end

    frontend -->|HTTP / JSON REST| api
    api -->|Hibernate / JDBC| data

    style frontend fill:#EFF6FF,stroke:#3B82F6,color:#1E3A8A,stroke-width:2px
    style client fill:#DBEAFE,stroke:#60A5FA,color:#1E3A8A,stroke-width:1.5px
    style api fill:#F0FDF4,stroke:#22C55E,color:#14532D,stroke-width:2px
    style data fill:#FFFBEB,stroke:#F59E0B,color:#78350F,stroke-width:2px
    style user fill:#E0E7FF,stroke:#6366F1,color:#312E81
    style ui fill:#BFDBFE,stroke:#3B82F6,color:#1E3A8A
    style security fill:#DCFCE7,stroke:#22C55E,color:#14532D
    style controllers fill:#DCFCE7,stroke:#22C55E,color:#14532D
    style services fill:#BBF7D0,stroke:#16A34A,color:#14532D
    style repositories fill:#DCFCE7,stroke:#22C55E,color:#14532D
    style mysql fill:#FEF3C7,stroke:#F59E0B,color:#78350F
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
