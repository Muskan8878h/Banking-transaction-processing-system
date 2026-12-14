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
```

Customers may own multiple accounts. Each transaction can have an optional
source and destination account; deposits and withdrawals may leave one side
empty. A transaction can have at most one failed-transaction row, while its
audit history can contain multiple entries. User/customer association is
optional and one-to-one (admin users need no customer).
