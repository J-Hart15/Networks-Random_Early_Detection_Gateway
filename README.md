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
java -jar target/redsim.jar --config=configs/base.properties --queueType=RedAlgorithm
```

Any config value can be overridden with `--key=value` (e.g. `--wq=0.005`, `--sourceRate.0=3000`).

Reproduce every dataset in the report: `bash scripts/run_all_experiments.sh` (or pass one config, e.g. `bash scripts/run_all_experiments.sh configs/exp2-red.properties`). Live demo: `bash scripts/demo.sh`. Run both from `code/` with Git Bash, WSL, macOS or Linux.

## Example Flow between One Source and Gateway assuming 8ms time to transmit packet and 1ms for packet to reach the Gateway

| Millisecond | Action By Source                                                                                                                                                                                                                                                                                                          | Action by Gateway                                                                                                                                                                                                                                                             |
| ----------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1           | SourceGetsNewPacketEvent triggers<br>- If source is currently sending a packet, queue this packet for sending later. Else, continue<br>- Source schedules TransmissionCompleteEvent for now + 8ms = ms 9<br>- Source is now unable to send other packets                                                                                         |                                                                                                                                                                                                                                                                               |
| 9           | TransmissionCompleteEvent.OnActivated<br>- Source schedules new PacketArrivedEvent on Gateway for now + 1ms = ms 10<br>- Source Schedules PacketTimeoutEvent for now + 2xdelay + 1ms buffer = 9 + 2 + 1 = ms 12<br>- Source able to send packets again, so start another packet send if we have a packet ready to be sent |                                                                                                                                                                                                                                                                               |
| 10          |                                                                                                                                                                                                                                                                                                                           | PacketArrivedEvent.OnActivated for Gateway<br>- Gateway receives the packet<br>- Gateway handles packet using RED/Drop tail<br>- If not drop: Gateway Schedules PacketArrivedEvent for ACK on now + 1ms = ms 11<br>- Gateway proceeds to handle sending this to the SINK etc. |
| 11          | If packet not dropped:<br>PacketArrivedEvent.OnActivated for Source<br>- Source updates window and sends another packet if waiting or waits for another packet to be ready to send                                                                                                                                        |                                                                                                                                                                                                                                                                               |
| 12          | Regardless of if dropped:<br>AckTimeoutEvent.OnActivated for source<br>- If not dropped: does nothing because source has ACK for this packet<br>- If dropped: Source updates window, performs slow start, and retransmits dropped packet                                                                                  |                                                                                                                                                                                                                                                                               |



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
  scripts/                     run_all_experiments.sh, demo.sh
  results/                     Generated CSVs (git-ignored)
docs/report/, docs/slides/     Report and slide deck (PDF)
```
