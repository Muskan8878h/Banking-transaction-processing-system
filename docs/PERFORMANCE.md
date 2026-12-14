# Performance matrix

The opt-in benchmark prints a Markdown-ready matrix for each worker count:

| Worker threads | Transactions | Successful | Failed | Duration (s) | Throughput (tx/s) |
|---:|---:|---:|---:|---:|---:|
| 1 | 50,000 | measured at runtime | measured at runtime | measured at runtime | measured at runtime |
| 5 | 50,000 | measured at runtime | measured at runtime | measured at runtime | measured at runtime |
| 10 | 50,000 | measured at runtime | measured at runtime | measured at runtime | measured at runtime |
| 20 | 50,000 | measured at runtime | measured at runtime | measured at runtime | measured at runtime |

Run from the repository root with a configured test database and customer ID
`1` present:

```powershell
.\mvnw.cmd -DrunPerformance=true -Dtest=PerformanceTest test
```

The test prints measured values as a Markdown table; no sample timings are
recorded here because throughput depends on the database and machine running
the benchmark. Treat results as a local comparison, not a production capacity
or latency guarantee.
