package model;

/**
 * An order of one product placed by a user.
 */
public class Order {
    private String orderId;
    private String userId;
    private String proId;
    private String orderTime;

    /**
     * Constructs an order object.
     *
     * @param orderId   unique ID, format o_5 digits
     * @param userId    ID of the user who placed the order
     * @param proId     ID of the ordered product
     * @param orderTime format DD-MM-YYYY_HH:MM:SS
     */
    public Order(String orderId, String userId, String proId, String orderTime) {
        this.orderId = orderId;
        this.userId = userId;
        this.proId = proId;
        this.orderTime = orderTime;
    }

    /** Constructs an order with default values. */
    public Order() {
        this("o_00000", "", "", "01-01-2000_00:00:00");
    }

    /**
     * Returns the order information in a JSON-like format.
     *
     * @return the formatted string
     */
    @Override
    public String toString() {
        return String.format("{\"order_id\":\"%s\", \"user_id\":\"%s\", "
                + "\"pro_id\":\"%s\", \"order_time\":\"%s\"}",
                orderId, userId, proId, orderTime);
    }

    /** Returns the order ID. */
    public String getOrderId() {
        return orderId;
    }

    /** Returns the ID of the user. */
    public String getUserId() {
        return userId;
    }

    /** Returns the product ID. */
    public String getProId() {
        return proId;
    }

    /** Returns the order time. */
    public String getOrderTime() {
        return orderTime;
    }
}
