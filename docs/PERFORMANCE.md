# Performance matrix

The opt-in benchmark prints a Markdown-ready matrix for each worker count. The
color-coded view below uses Mermaid so its cell colors render alongside the
architecture diagram:

```mermaid
block
  columns 6
  workers["Worker threads"] transactions["Transactions"] successful["Successful"] failed["Failed"] duration["Duration (s)"] throughput["Throughput (tx/s)"]
  w1["1"] t1["50,000"] s1["50,000"] f1["0"] d1["1634.72"] p1["30.59"]
  w5["5"] t5["50,000"] s5["50,000"] f5["0"] d5["503.10"] p5["99.38"]
  w10["10"] t10["50,000"] s10["50,000"] f10["0"] d10["344.81"] p10["145.01"]
  w20["20"] t20["50,000"] s20["50,000"] f20["0"] d20["251.25"] p20["199.00"]

  classDef header fill:#DBEAFE,stroke:#3B82F6,color:#1E3A8A,stroke-width:2px
  classDef workerCells fill:#EFF6FF,stroke:#3B82F6,color:#1E3A8A
  classDef success fill:#F0FDF4,stroke:#22C55E,color:#14532D
  classDef failures fill:#FAF5FF,stroke:#A855F7,color:#581C87
  classDef duration fill:#FFFBEB,stroke:#F59E0B,color:#78350F
  classDef throughput fill:#DCFCE7,stroke:#22C55E,color:#14532D
  class workers,transactions header
  class successful header
  class failed header
  class duration,throughput header
  class w1,w5,w10,w20,t1,t5,t10,t20 workerCells
  class s1,s5,s10,s20 success
  class f1,f5,f10,f20 failures
  class d1,d5,d10,d20 duration
  class p1,p5,p10,p20 throughput
```

Run from the repository root with a configured test database. The benchmark
creates its own uniquely named customer before generating accounts:

```powershell
.\mvnw.cmd -DrunPerformance=true -Dtest=PerformanceTest test
```

Treat the measurements above as environment-specific; throughput depends on
the database and machine running the benchmark. They are a local comparison,
not a production capacity or latency guarantee.
