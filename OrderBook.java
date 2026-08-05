import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * THE ORDER MATCHING ENGINE.
 *
 * Matches buy and sell orders using PRICE-TIME PRIORITY:
 *   - best price trades first
 *   - among equal prices, whichever order arrived first trades first
 *
 * Internally this is two binary heaps:
 *   buyOrders  -> max-heap (highest price = best)
 *   sellOrders -> min-heap (lowest price = best)
 * A heap gives O(1) access to the best price and O(log n) insert, which is
 * the right trade-off for a book that's constantly changing. Both heaps
 * break ties on price using the ascending `sequence` number on Order.
 */
public class OrderBook {

    private final PriorityQueue<Order> buyOrders = new PriorityQueue<>(
            Comparator.comparingLong(Order::getPrice).reversed()
                      .thenComparingLong(Order::getSequence));

    private final PriorityQueue<Order> sellOrders = new PriorityQueue<>(
            Comparator.comparingLong(Order::getPrice)
                      .thenComparingLong(Order::getSequence));

    // Permanent record of every order ever submitted, so getStatus() still
    // works even after an order leaves the heap (filled or cancelled).
    private final Map<String, Order> orderIndex = new HashMap<>();

    private final List<Trade> trades = new ArrayList<>();

    /**
     * Submit a new order. It tries to match against the opposite side of
     * the book first; whatever quantity is left over rests in the book.
     *
     * @return the trades this single order generated (may be empty)
     */
    public List<Trade> submit(Order incoming) {
        orderIndex.put(incoming.getOrderId(), incoming);

        List<Trade> newTrades = new ArrayList<>();
        PriorityQueue<Order> opposite = (incoming.getSide() == OrderSide.BUY) ? sellOrders : buyOrders;

        while (incoming.getRemainingQuantity() > 0) {
            discardDeadOrders(opposite);
            Order best = opposite.peek();

            if (best == null || !pricesCross(incoming, best)) {
                break; // nothing left to match against at an acceptable price
            }

            long tradeQty = Math.min(incoming.getRemainingQuantity(), best.getRemainingQuantity());
            long executionPrice = best.getPrice(); // the RESTING order's price (maker/taker rule)

            incoming.reduceRemainingBy(tradeQty);
            best.reduceRemainingBy(tradeQty);

            Trade trade = (incoming.getSide() == OrderSide.BUY)
                    ? new Trade(incoming.getOrderId(), best.getOrderId(), executionPrice, tradeQty)
                    : new Trade(best.getOrderId(), incoming.getOrderId(), executionPrice, tradeQty);
            trades.add(trade);
            newTrades.add(trade);

            if (best.getRemainingQuantity() == 0) {
                best.markFilled();
                opposite.poll(); // fully consumed - remove it from the heap
            }
            // else: `best` is only partially filled. We do NOT remove and
            // re-add it - its price and sequence (the only fields the
            // comparator checks) never changed, only its quantity did, so
            // the heap is still valid with it sitting exactly where it is.
        }

        if (incoming.getRemainingQuantity() > 0) {
            if (incoming.getRemainingQuantity() < incoming.getQuantity()) {
                incoming.markPartiallyFilled();
            }
            (incoming.getSide() == OrderSide.BUY ? buyOrders : sellOrders).add(incoming);
        } else {
            incoming.markFilled();
        }

        return newTrades;
    }

    /**
     * Cancel a resting order. O(1) - PriorityQueue has no cheap way to
     * remove one specific element (remove(Object) is O(n), since it has to
     * scan to find it), so instead we just flip a status flag. The order
     * physically stays in the heap array but gets silently discarded the
     * next time it would reach the top (see discardDeadOrders below).
     * This is the standard "lazy deletion" pattern for heap-based books.
     *
     * @return true only if the order existed and was still cancellable
     */
    public boolean cancel(String orderId) {
        Order order = orderIndex.get(orderId);
        if (order == null) return false;
        if (order.getStatus() != OrderStatus.NEW && order.getStatus() != OrderStatus.PARTIALLY_FILLED) {
            return false; // already filled or already cancelled
        }
        order.markCancelled();
        return true;
    }

    public OrderStatus getStatus(String orderId) {
        Order order = orderIndex.get(orderId);
        return order != null ? order.getStatus() : null;
    }

    public Long getBestBid() {
        discardDeadOrders(buyOrders);
        return buyOrders.isEmpty() ? null : buyOrders.peek().getPrice();
    }

    public Long getBestAsk() {
        discardDeadOrders(sellOrders);
        return sellOrders.isEmpty() ? null : sellOrders.peek().getPrice();
    }

    public List<Trade> getTrades() {
        return trades;
    }

    /** Pop off anything cancelled/exhausted sitting at the top of the heap. */
    private void discardDeadOrders(PriorityQueue<Order> book) {
        while (!book.isEmpty()
                && (book.peek().getStatus() == OrderStatus.CANCELLED
                    || book.peek().getRemainingQuantity() == 0)) {
            book.poll();
        }
    }

    private boolean pricesCross(Order incoming, Order resting) {
        return incoming.getSide() == OrderSide.BUY
                ? incoming.getPrice() >= resting.getPrice()
                : incoming.getPrice() <= resting.getPrice();
    }

    /** Display-only. Copies the heap into a sorted list just to print it nicely. */
    public void printBook() {
        System.out.println("SELL orders (lowest price first):");
        printSorted(sellOrders, false);
        System.out.println("BUY orders (highest price first):");
        printSorted(buyOrders, true);
    }

    private void printSorted(PriorityQueue<Order> book, boolean highestFirst) {
        List<Order> copy = new ArrayList<>(book);
        copy.sort(highestFirst
                ? Comparator.comparingLong(Order::getPrice).reversed()
                : Comparator.comparingLong(Order::getPrice));
        for (Order o : copy) {
            if (o.getStatus() == OrderStatus.CANCELLED || o.getRemainingQuantity() == 0) continue;
            System.out.printf("   price=%d qty=%d id=%s%n", o.getPrice(), o.getRemainingQuantity(), o.getOrderId());
        }
    }
}
