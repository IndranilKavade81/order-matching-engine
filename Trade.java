/**
 * A completed match between one buy order and one sell order.
 * Immutable once created - a trade, once it happens, is a historical fact
 * that should never change.
 */
public class Trade {

    private static long tradeIdCounter = 0;

    private final long tradeId;
    private final String buyOrderId;
    private final String sellOrderId;
    private final long price;      // execution price - always the RESTING order's price
    private final long quantity;

    public Trade(String buyOrderId, String sellOrderId, long price, long quantity) {
        this.tradeId = ++tradeIdCounter;
        this.buyOrderId = buyOrderId;
        this.sellOrderId = sellOrderId;
        this.price = price;
        this.quantity = quantity;
    }

    public long getTradeId() { return tradeId; }
    public String getBuyOrderId() { return buyOrderId; }
    public String getSellOrderId() { return sellOrderId; }
    public long getPrice() { return price; }
    public long getQuantity() { return quantity; }

    @Override
    public String toString() {
        return String.format("Trade#%d{buy=%s, sell=%s, price=%d, qty=%d}",
                tradeId, buyOrderId, sellOrderId, price, quantity);
    }
}
