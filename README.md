# Real-time systems in Java

[![Java](https://github.com/DevBhodia7/ECTE331/actions/workflows/java.yml/badge.svg)](https://github.com/DevBhodia7/ECTE331/actions/workflows/java.yml)

Three small programs about keeping software correct when sensors fail and threads compete: a drone that votes between sensors, two threads that must take turns, and a robotic arm that shows how a low-priority task can hold up an urgent one.

I wrote them for ECTE331 Real-Time Embedded Systems at the University of Wollongong in Dubai (Spring 2026). They use plain Java with no libraries.

| Program | What it shows |
|---|---|
| [Drone navigation](drone-navigation/Part1_Drone) | Majority voting, fallback values and a safe mode |
| [Thread synchronisation](thread-synchronisation/Part2_Threads) | Strict ordering between two threads, using semaphores |
| [Robotic arm](robotic-arm/Part3_RoboticArm) | Priority inversion, inheritance and ceiling |

## Run them

You need Java 11 or later.

    javac -d out */*/*.java
    java -cp out Part1_Drone.DroneNavigationApp 50
    java -cp out Part2_Threads.Problem2App 100000
    java -cp out Part3_RoboticArm.RoboticArmSimulation 5

The number at the end is optional. It sets how many cycles, iterations or runs to do.

## Drone navigation

Three simulated altitude sensors are read every cycle. Each one can fail or return a value outside 0–200 m.

```mermaid
flowchart LR
  S[Read 3 sensors] --> V[Drop failed and out-of-range values]
  V --> M{Do two agree?}
  M -- yes --> U[Use that altitude]
  M -- no --> F[Use the last good altitude]
  F --> C{Second failure in a row?}
  C -- yes --> X[Safe mode]
  C -- no --> S
  U --> S
```

Every reading, vote and failure is written to `log.txt` with a timestamp. The sensors are random, so each run is different, and most runs end in safe mode after a few cycles.

## Thread synchronisation

Two threads each run three calculations, and most of them need a result from the other thread. Four semaphores enforce the order, so a waiting thread sleeps instead of using the processor.

```mermaid
flowchart LR
  A1 --> B2 --> A2 --> B3 --> A3
  B1
```

The program checks all six values after every iteration. In my runs, all 100,000 iterations gave the correct result.

## Robotic arm

A logger (low priority), a motion planner (medium) and a safety monitor (high) share one motor. The logger takes the motor first, so the safety monitor has to wait. The program runs this three ways: with no protection, with priority inheritance and with a priority ceiling.

**Read the timings with care.** They show the sequence of events, not a measured speed-up:

- The logger is set to hold the motor for 600 ms in the unprotected case and 300 ms in the other two. That setting causes the difference in waiting time.
- Thread priorities in Java are only hints to the operating system, so a real measurement needs a real-time operating system.

By [Dev Bhodia](https://devbhodia.com)
