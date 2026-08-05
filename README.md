# Order Matching Engine (Simplified — matches your resume exactly)

Six flat files, no packages, no imports between your own classes — just:

```
Order.java        OrderSide.java      OrderStatus.java
Trade.java         OrderBook.java      Main.java
```

## How to run it

```bash
javac -d out src/*.java
java -cp out Main
```

## What changed from the earlier version, and why

Your resume claims exactly three things — so the code now does exactly
three things, nothing more:

1. *"matches buy and sell orders using price-time priority rules"*
2. *"heap-based order books... insertion, retrieval, and matching"*
3. *"partial order execution, order cancellation, and trade generation
   while maintaining order book consistency"*

**Removed, because the resume doesn't claim it:**
- The `MatchingEngine` multi-symbol wrapper and the `symbol` field on every
  `Order`/`Trade`. Your bullets never say "multiple instruments," so there's
  no reason to carry that extra layer or explain it if asked. There's now
  just **one** `OrderBook` — which *is* the order matching engine.
- Nested packages (`com.ordermatching.model`, `com.ordermatching.engine`).
  Everything now lives in one flat folder with no `package` statements, so
  there's nothing to explain about Java's package/folder structure — one
  less thing to trip over if an interviewer asks "walk me through your
  files."
- `AtomicLong` for the sequence/trade-id counters, replaced with a plain
  `static long counter`. Thread-safety was never claimed on your resume;
  a plain counter is simpler to explain and still 100% correct for how
  this runs (one order processed at a time).
- The `TreeMap`-based depth snapshot, replaced with a simple "copy the
  heap into a list, sort it, print it" method — same output, far less to
  explain, and it's clearly commented as *display-only*, not part of the
  real matching logic.

**Kept, because these ARE your resume bullets and still carry real value:**
- The two-heap design (`buyOrders` max-heap, `sellOrders` min-heap) — this
  is "heap-based order books" and the core DSA content an interviewer will
  actually probe.
- The full matching loop in `OrderBook.submit()` — this is "matches buy and
  sell orders using price-time priority."
- Partial fills, cancellation via lazy deletion, and trade generation —
  this is your third bullet, word for word.

**Nothing here is fake or hand-waved.** Every method that's left is small
enough to redraw on a whiteboard from memory once you've traced it a few
times. The heap mechanics, the price-time priority logic, the complexity
analysis, and the interview Q&A from your existing study guide
(`Order_Matching_Engine_Mentor_Guide.md`) still all apply — none of that
changed, only the amount of *code* around the core idea did. This version
is just less surface area to defend, which is exactly what you asked for
given you're now prepping for many companies, not one deep-dive.
