# Entity relationship diagram

Core tables and their key relationships, based on
[`schema.sql`](../src/main/resources/sql/schema.sql). Non-key columns are
omitted for readability.

```mermaid
erDiagram
    CUSTOMERS ||--o{ ACCOUNTS : owns
    CUSTOMERS o|--o| USERS : login
    ACCOUNTS o|--o{ TRANSACTIONS : source
    ACCOUNTS o|--o{ TRANSACTIONS : destination
    TRANSACTIONS ||--o| FAILED_TRANSACTIONS : may_have
    TRANSACTIONS ||--o{ TRANSACTION_AUDIT : records
    ACCOUNTS o|--o{ TRANSACTION_AUDIT : relates_to

    CUSTOMERS {
        BIGINT customer_id PK
        VARCHAR email UK
        VARCHAR phone UK
    }
    USERS {
        BIGINT user_id PK
        VARCHAR username UK
        ENUM role
        BIGINT customer_id FK,UK
    }
    ACCOUNTS {
        BIGINT account_id PK
        VARCHAR account_number UK
        BIGINT customer_id FK
        DECIMAL balance
    }
    TRANSACTIONS {
        VARCHAR transaction_id PK
        BIGINT source_account_id FK
        BIGINT destination_account_id FK
        DECIMAL amount
        VARCHAR status
    }
    FAILED_TRANSACTIONS {
        BIGINT failure_id PK
        VARCHAR transaction_id FK,UK
        BIGINT account_id FK
        VARCHAR failure_category
    }
    TRANSACTION_AUDIT {
        BIGINT audit_id PK
        VARCHAR transaction_id FK
        BIGINT account_id FK
        VARCHAR result
    }

    style CUSTOMERS fill:#EFF6FF,stroke:#3B82F6,color:#1E3A8A,stroke-width:2px
    style USERS fill:#EFF6FF,stroke:#3B82F6,color:#1E3A8A,stroke-width:2px
    style ACCOUNTS fill:#F0FDF4,stroke:#22C55E,color:#14532D,stroke-width:2px
    style TRANSACTIONS fill:#FFFBEB,stroke:#F59E0B,color:#78350F,stroke-width:2px
    style FAILED_TRANSACTIONS fill:#FAF5FF,stroke:#A855F7,color:#581C87,stroke-width:2px
    style TRANSACTION_AUDIT fill:#FAF5FF,stroke:#A855F7,color:#581C87,stroke-width:2px
```

Entity colors group identity (blue), accounts (green), transactions (amber), and
failure/audit records (purple).

Customers may own multiple accounts. Each transaction can have an optional
source and destination account; deposits and withdrawals may leave one side
empty. A transaction can have at most one failed-transaction row, while its
audit history can contain multiple entries. User/customer association is
optional and one-to-one (admin users need no customer).
