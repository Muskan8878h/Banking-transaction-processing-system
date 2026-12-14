# Sample Banking Transaction Logs

These are illustrative examples for documentation. They are not captured from
a running server. The customer and account shown are from the optional seed
data; transaction IDs and timestamps are fictional.

The backend writes structured JSON log events to the console using
`LogstashEncoder`. The examples below are formatted for readability.

## Application events

### Successful deposit

```json
{
  "@timestamp": "2026-12-14T09:30:12.120Z",
  "level": "INFO",
  "logger_name": "com.bank.banking_system.service.AccountService",
  "thread_name": "pool-1-thread-1",
  "message": "Transaction started | transactionId=TXN-SAMPLE-0001 | accountId=101 | operation=DEPOSIT | thread=pool-1-thread-1"
}
```

```json
{
  "@timestamp": "2026-12-14T09:30:12.164Z",
  "level": "INFO",
  "logger_name": "com.bank.banking_system.service.AccountService",
  "thread_name": "pool-1-thread-1",
  "transactionId": "TXN-SAMPLE-0001",
  "accountId": "101",
  "operation": "DEPOSIT",
  "thread": "pool-1-thread-1",
  "message": "Transaction successful | transactionId=TXN-SAMPLE-0001 | accountId=101 | operation=DEPOSIT | duration=44 ms"
}
```

### Withdrawal rejected for insufficient balance

```json
{
  "@timestamp": "2026-12-14T09:31:06.305Z",
  "level": "WARN",
  "logger_name": "com.bank.banking_system.service.AccountService",
  "thread_name": "pool-1-thread-2",
  "transactionId": "TXN-SAMPLE-0002",
  "accountId": "101",
  "operation": "WITHDRAWAL",
  "thread": "pool-1-thread-2",
  "message": "Transaction failed | transactionId=TXN-SAMPLE-0002 | accountId=101 | reason=Insufficient balance"
}
```

## Failed transaction record

Failed operations are also stored for the admin Failed Transactions view.

| Transaction ID | Customer | Account | Category | Reason | Created |
|---|---|---|---|---|---|
| `TXN-SAMPLE-0002` | Priya Verma | `SEED100002` | WITHDRAWAL | Insufficient balance | Dec 14, 2026, 9:31 AM |

## Audit trail

The same rejected withdrawal is recorded in the audit trail.

| Transaction ID | Account ID | Action | Result | Reason | Thread |
|---|---:|---|---|---|---|
| `TXN-SAMPLE-0002` | 101 | WITHDRAWAL | FAILED | Insufficient balance | `pool-1-thread-2` |

Successful operations are audited with a `SUCCESS` result and no failure
reason. Account IDs, transaction IDs, and timestamps above are sample values.
