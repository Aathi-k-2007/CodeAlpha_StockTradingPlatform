# Stock Trading Platform

A console-based Java stock trading simulator (CodeAlpha Java Programming, Task 2).

## Features
- Market data with simulated price changes
- Buy and sell shares, starting with 10,000 in virtual cash
- Portfolio view with profit/loss on holdings
- Transaction history and portfolio value over time
- Object-oriented design, with file I/O to save progress

## Requirements
Java 17 or later

## Run
```bash
javac -d out src/*.java
java -cp out Main
```

Prices are randomly simulated, not real market data. Progress is saved to `portfolio.txt` when you choose "Save and exit".
