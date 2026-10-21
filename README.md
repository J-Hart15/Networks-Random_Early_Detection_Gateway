# Networks-Random_Early_Detection_Gateway

Discrete event simulation of Random Early Detection (Floyd & Jacobson, 1993) and a Drop Tail
baseline, in pure Java 17. The Maven project lives in `code/`.

## Build and test

```bash
cd code
mvn clean test
```

## Run

```bash
cd code
mvn clean package
java -jar target/redsim.jar --config configs/exp2-red-vs-droptail.properties --queue.type=RED
```

Reproduce every dataset in the report: `code/scripts/run_experiments.sh`. Live demo: `code/scripts/demo.sh`.

## Layout

```
code/
  pom.xml
  src/main/java/redsim/
    Main.java, Scenario.java   CLI entry point; wires config into a runnable simulation
    config/                    SimulationConfig, ConfigLoader
    sim/                       Event, Simulator, RandomStreams
    packet/                    Packet
    queue/                     QueueDiscipline, DropTailQueue, RedQueue, RedParameters, DropReason
    gateway/                   Gateway (queue + bottleneck link), arrival/transmission events
    traffic/                   TrafficSource, PoissonSource, ParetoSource
    stats/                     TraceRecorder (CSV), FlowStats, JainFairness, SummaryReport
  src/test/java/redsim/        JUnit 5 tests, mirroring the main packages
  configs/                     One .properties file per experiment, plus base and demo
  scripts/                     run_experiments.sh, demo.sh, plot_results.py
  results/                     Generated CSVs (git-ignored)
docs/report/, docs/slides/     Report and slide deck (PDF)
```
