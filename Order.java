/**
 * A single buy or sell order.
 *
 * price and quantity are `long`, not `double` - money should never use
 * floating point (0.1 + 0.2 != 0.3 exactly in binary floating point).
 * Real systems store price as an integer number of the smallest currency
 * unit (paise instead of rupees).
 *
 * `sequence` is a simple incrementing counter, NOT wall-clock time.
 * Two orders placed microseconds apart could get the same timestamp -
 * a counter gives a clean, gap-free arrival order, which is exactly what
 * "time priority" needs.
 */
public class Order {

    private static long sequenceCounter = 0;

    private final String orderId;
    private final OrderSide side;
    private final long price;
    private final long quantity;        // original quantity requested
    private long remainingQuantity;     // shrinks as the order gets (partially) filled
    private final long sequence;        // arrival order - used as the tie-breaker
    private OrderStatus status;

    public Order(String orderId, OrderSide side, long price, long quantity) {
        if (price <= 0 || quantity <= 0) {
            throw new IllegalArgumentException("price and quantity must be positive");
        }
        this.orderId = orderId;
        this.side = side;
        this.price = price;
        this.quantity = quantity;
        this.remainingQuantity = quantity;
        this.sequence = ++sequenceCounter;
        this.status = OrderStatus.NEW;
    }

    public void reduceRemainingBy(long tradedQuantity) {
        if (tradedQuantity <= 0 || tradedQuantity > remainingQuantity) {
            throw new IllegalStateException("invalid trade quantity for order " + orderId);
        }
        this.remainingQuantity -= tradedQuantity;
    }

    public void markPartiallyFilled() { this.status = OrderStatus.PARTIALLY_FILLED; }
    public void markFilled() { this.status = OrderStatus.FILLED; }
    public void markCancelled() { this.status = OrderStatus.CANCELLED; }

    public String getOrderId() { return orderId; }
    public OrderSide getSide() { return side; }
    public long getPrice() { return price; }
    public long getQuantity() { return quantity; }
    public long getRemainingQuantity() { return remainingQuantity; }
    public long getSequence() { return sequence; }
    public OrderStatus getStatus() { return status; }

    @Override
    public String toString() {
        return String.format("Order{id=%s, %s, price=%d, qty=%d/%d, status=%s}",
                orderId, side, price, remainingQuantity, quantity, status);
    }
}
