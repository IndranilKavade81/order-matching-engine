import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class OrderBook {

    private final PriorityQueue<Order> buyOrders = new PriorityQueue<>(
            Comparator.comparingLong(Order::getPrice).reversed()
                      .thenComparingLong(Order::getSequence));

    private final PriorityQueue<Order> sellOrders = new PriorityQueue<>(
            Comparator.comparingLong(Order::getPrice)
                      .thenComparingLong(Order::getSequence));

    private final Map<String, Order> orderIndex = new HashMap<>();

    private final List<Trade> trades = new ArrayList<>();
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
            long executionPrice = best.getPrice(); 

            incoming.reduceRemainingBy(tradeQty);
            best.reduceRemainingBy(tradeQty);

            Trade trade = (incoming.getSide() == OrderSide.BUY)
                    ? new Trade(incoming.getOrderId(), best.getOrderId(), executionPrice, tradeQty)
                    : new Trade(best.getOrderId(), incoming.getOrderId(), executionPrice, tradeQty);
            trades.add(trade);
            newTrades.add(trade);

            if (best.getRemainingQuantity() == 0) {
                best.markFilled();
                opposite.poll(); 
            }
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
