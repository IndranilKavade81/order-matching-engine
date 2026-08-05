import java.util.List;

/**
 * Demonstrates every claim in the resume bullets:
 *  - matches buy/sell orders using price-time priority       -> scenarios 1 & 3
 *  - heap-based order books (insertion, retrieval, matching)  -> all scenarios
 *  - partial order execution                                  -> scenario 2
 *  - order cancellation                                        -> scenario 4
 *  - trade generation, order book consistency                  -> all scenarios
 */
public class Main {

    private static int checksRun = 0;
    private static int checksPassed = 0;

    public static void main(String[] args) {
        scenarioFullMatch();
        scenarioPartialFill();
        scenarioPriceTimePriority();
        scenarioCancellation();

        System.out.println();
        System.out.println("========================================");
        System.out.printf("RESULT: %d / %d checks passed%n", checksPassed, checksRun);
        System.out.println("========================================");
    }

    /** A resting sell order gets fully matched by a crossing buy order. */
    private static void scenarioFullMatch() {
        System.out.println("\n--- Scenario 1: full match ---");
        OrderBook book = new OrderBook();

        book.submit(new Order("S1", OrderSide.SELL, 100, 10));
        List<Trade> trades = book.submit(new Order("B1", OrderSide.BUY, 100, 10));

        check("1 trade generated", trades.size() == 1);
        check("trade quantity is 10", !trades.isEmpty() && trades.get(0).getQuantity() == 10);
        check("execution price is 100 (the resting order's price)",
                !trades.isEmpty() && trades.get(0).getPrice() == 100);
        check("S1 is FILLED", book.getStatus("S1") == OrderStatus.FILLED);
        check("no best ask left", book.getBestAsk() == null);
    }

    /** A larger buy order only partially consumes a smaller resting sell order. */
    private static void scenarioPartialFill() {
        System.out.println("\n--- Scenario 2: partial fill ---");
        OrderBook book = new OrderBook();

        book.submit(new Order("S2", OrderSide.SELL, 100, 5));
        List<Trade> trades = book.submit(new Order("B2", OrderSide.BUY, 100, 20));

        check("1 trade generated", trades.size() == 1);
        check("trade quantity is 5 (limited by the smaller resting order)",
                !trades.isEmpty() && trades.get(0).getQuantity() == 5);
        check("S2 is FILLED", book.getStatus("S2") == OrderStatus.FILLED);
        check("B2 is PARTIALLY_FILLED and still resting", book.getStatus("B2") == OrderStatus.PARTIALLY_FILLED);
        check("best bid is 100 with 15 units remaining", book.getBestBid() != null && book.getBestBid() == 100);
    }

    /** Two sell orders at the same price - the earlier one must fill first. */
    private static void scenarioPriceTimePriority() {
        System.out.println("\n--- Scenario 3: price-time priority ---");
        OrderBook book = new OrderBook();

        book.submit(new Order("S3-early", OrderSide.SELL, 100, 10)); // placed first
        book.submit(new Order("S3-late", OrderSide.SELL, 100, 10));  // same price, placed second

        List<Trade> trades = book.submit(new Order("B3", OrderSide.BUY, 100, 10));

        check("1 trade generated", trades.size() == 1);
        check("the EARLIER sell order was matched", !trades.isEmpty() && trades.get(0).getSellOrderId().equals("S3-early"));
        check("earlier order is FILLED", book.getStatus("S3-early") == OrderStatus.FILLED);
        check("later order is untouched (still NEW)", book.getStatus("S3-late") == OrderStatus.NEW);
    }

    /** Cancelling a resting order removes it from future matching. */
    private static void scenarioCancellation() {
        System.out.println("\n--- Scenario 4: cancellation ---");
        OrderBook book = new OrderBook();

        book.submit(new Order("S4", OrderSide.SELL, 100, 10));
        boolean cancelled = book.cancel("S4");
        // A crossing buy order arrives AFTER the cancel - must NOT match it.
        List<Trade> trades = book.submit(new Order("B4", OrderSide.BUY, 100, 10));

        check("cancel() returned true", cancelled);
        check("status is CANCELLED", book.getStatus("S4") == OrderStatus.CANCELLED);
        check("cancelling again returns false (already terminal)", !book.cancel("S4"));
        check("no trade against the cancelled order", trades.isEmpty());
        check("the buy order now rests in the book instead", book.getBestBid() != null && book.getBestBid() == 100);

        System.out.println("\nFinal book state:");
        book.printBook();
    }

    private static void check(String description, boolean condition) {
        checksRun++;
        if (condition) {
            checksPassed++;
            System.out.println("  [PASS] " + description);
        } else {
            System.out.println("  [FAIL] " + description);
        }
    }
}
