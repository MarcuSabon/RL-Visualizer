# Java Reinforcement Learning Project

This project implements several **Reinforcement Learning (RL) agents** (Q-Learning, Value Iteration, Policy Iteration) applied to a custom environment in Java, with an interactive JavaFX interface.

## Prerequisites

### Maven

Make sure [Maven](https://maven.apache.org/) is installed:

```bash
mvn -version
```

To install Maven on Linux:

```bash
sudo apt install maven -y
```

## Running the project

A shell script `exec` is provided to automatically compile and run the project.

1. Make the script executable (only once):

```bash
chmod +x exec
```

2. Run in terminal mode:

```bash
./exec -t
```

3. Run with the JavaFX graphical interface:

```bash
./exec
```

## Project Description

The interactive version includes **Simple Runner**, **YouTube Runner**, and **Tic-Tac-Toe**.

* For Simple Runner and YouTube Runner, it is possible to run **continuous learning simulations** to observe how different strategies behave and compare their performance.
* For Tic-Tac-Toe, training can take some time (especially for Policy Iteration), but once the model is trained, you can play and replay against it indefinitely.
