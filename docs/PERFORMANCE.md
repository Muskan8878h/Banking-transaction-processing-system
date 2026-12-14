# Performance matrix

The opt-in benchmark prints a Markdown-ready matrix for each worker count:

| Worker threads | Transactions | Successful | Failed | Duration (s) | Throughput (tx/s) |
|---:|---:|---:|---:|---:|---:|
| 1 | 50,000 | 50,000 | 0 | 1634.72  | 30.59 |
| 5 | 50,000 | 50,000 | 0 | 503.10 | 99.38 |
| 10 | 50,000 | 50,000 | 0 |  344.81 | 145.01 |
| 20 | 50,000 | 50,000 | 0 | 251.25 | 199.00 |

Run from the repository root with a configured test database. The benchmark
creates its own uniquely named customer before generating accounts:

```powershell
.\mvnw.cmd -DrunPerformance=true -Dtest=PerformanceTest test
```

Treat the measurements above as environment-specific; throughput depends on
the database and machine running the benchmark. They are a local comparison,
not a production capacity or latency guarantee.
