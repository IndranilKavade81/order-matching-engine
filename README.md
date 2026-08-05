# Order Matching Engine

A Java implementation of an Order Matching Engine that matches buy and sell orders using **price-time priority**. The project uses heap-based order books to efficiently process orders while supporting partial execution, order cancellation, and trade generation.

## Features

- Matches buy and sell orders using price-time priority.
- Heap-based order books for efficient order insertion, retrieval, and matching.
- Supports partial order execution.
- Supports order cancellation.
- Generates trade records after successful matches.
- Maintains order book consistency throughout execution.

## Tech Stack

- Java
- PriorityQueue (Heap)
- HashMap
- Object-Oriented Programming

## Project Structure

```
Main.java
Order.java
OrderBook.java
OrderSide.java
OrderStatus.java
Trade.java
README.md
```

## How It Works

1. Buy and sell orders are submitted to the order book.
2. Buy orders are stored in a max-heap, while sell orders are stored in a min-heap.
3. The engine continuously compares the highest buy price with the lowest sell price.
4. If the buy price is greater than or equal to the sell price, a trade is executed according to price-time priority.
5. Orders are fully or partially matched until no further matches are possible.

## Time Complexity

| Operation | Complexity |
|----------|------------|
| Add Order | O(log n) |
| Cancel Order | O(1) (lazy cancellation) |
| Match Order | O(log n) per heap operation |
| Peek Best Buy/Sell | O(1) |

## How to Run

Compile:

```bash
javac *.java
```

Run:

```bash
java Main
```

## Sample Features Demonstrated

- Price-Time Priority
- Partial Order Execution
- Order Cancellation
- Trade Generation
- Heap-based Order Book Management

## Future Improvements

- Support multiple trading symbols.
- Market order support.
- Persistent storage using a database.
- REST API for order submission.
- Concurrent order processing.

## Author

**Indranil Kavade**
