# 🚚 SmartLoad API: Freight Optimization Engine

## 📖 The "Elevator Pitch" (What does this do?)
Imagine playing a high-stakes game of Tetris, but instead of blocks, you are packing 44,000-pound trucks with commercial freight. Every order pays a different amount, takes up a different amount of space, and has strict rules (e.g., hazardous materials cannot ride with standard freight).

The SmartLoad API is an intelligent decision-making engine. A dispatcher feeds it a truck's physical limits and a list of available orders. Within milliseconds, the API calculates the absolute most profitable combination of orders that can legally fit on that specific truck, ensuring the carrier maximizes revenue on every single trip.

---

## 🧠 The Brains: How the Algorithm Works
Choosing the highest-paying orders first (a "Greedy" approach) often leads to wasted space and lost money. For example, taking one massive 3,000 dollar order might leave no room for two smaller 2,000 dollar orders, costing the company 1,000 dollar in potential revenue.

To solve this, I implemented a **0/1 Knapsack algorithm using 1D Array Bitmask Dynamic Programming (DP)**.

### Why this approach?
1. **Mathematical Certainty:** Instead of guessing, the bitmask evaluates every single possible combination of orders ($2^N$ states).
2. **Constraint Isolation:** Before the math begins, the API safely isolates incompatible freight (like Hazmat vs. Non-Hazmat) into separate execution routes, guaranteeing legal compliance.
3. **High Performance:** Standard recursive DP can be slow and memory-heavy. By compressing the problem into a 1D bitmask array, the engine easily processes $N=22$ orders (over 4.1 million combinations) in just a few milliseconds, crushing standard performance benchmarks.

---

## 🏗️ Enterprise Architecture & Design Patterns
This application was built following strict Separation of Concerns to ensure it is production-ready, testable, and maintainable.

* **Anti-Corruption Layer:** Strict separation between Web Layer DTOs (used for JSON parsing) and Domain Entities (used for core business logic). Changes to the API contract will never break the mathematical engine.
* **Global Exception Handling (`@ControllerAdvice`):** A centralized security net that catches unreadable JSON, applies field-level `jakarta.validation`, and gracefully handles custom business logic failures (e.g., time-traveling delivery dates) without leaking internal server stack traces to the client.
* **In-Memory Caching:** Implemented **Caffeine Cache** for rapid retrieval. If a dispatcher requests the same load configuration twice within a 10-minute window, the API bypasses the DP engine entirely and returns the cached result in < 1ms, protecting server resources during traffic spikes.

---

## 🚀 How to Clone the Application
1. Clone the repository:
   ```bash
   git clone https://github.com/shivam-thakur-82/optimal-load-planner.git
   
2. Navigate to the project directory:
   ```bash
   cd optimal-load-planner

## 🚀 How to Run the Application

### Option 1: Using Docker (Recommended)
Make sure you have Docker Desktop running.
1. Build the Java artifact:
   ```bash
   ./gradlew clean build

2. Build and Run the Container
Run the following command to tell Docker to grab the .jar file, package it into a container, and start the server:
    ```bash
    docker-compose up -d --build

3. To confirm your application is up and healthy, run:
    ```bash
    docker-compose ps
   
4. To stop the container, run:
    ```bash
    docker-compose down
   
### Health Check Curl Command
To verify the service/api is running, run the following curl command:
```bash
curl --location 'http://localhost:8080/actuator/health'