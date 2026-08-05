/**
 * Lifecycle of an order:
 * NEW              -> just placed, nothing traded yet
 * PARTIALLY_FILLED -> some quantity traded, some still resting in the book
 * FILLED           -> fully traded, no longer in the book
 * CANCELLED        -> withdrawn before being fully filled
 */
public enum OrderStatus {
    NEW,
    PARTIALLY_FILLED,
    FILLED,
    CANCELLED
}
