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
    Main.java                  command line entry point
    config/                    simulation parameters and config loading
    sim/                       discrete event engine (events, scheduler, seeded RNGs)
    packet/                    packet representation
    queue/                     RED and Drop Tail queue disciplines
    gateway/                   bottleneck router: queue + outgoing link
    traffic/                   Poisson and Pareto traffic sources
    stats/                     CSV traces, per-flow stats, Jain Fairness Index
  src/test/java/redsim/        JUnit 5 tests, mirroring the main packages
  configs/                     One .properties file per experiment, plus base and demo
  scripts/                     run_experiments.sh, demo.sh, plot_results.py
  results/                     Generated CSVs (git-ignored)
docs/report/, docs/slides/     Report and slide deck (PDF)
```
