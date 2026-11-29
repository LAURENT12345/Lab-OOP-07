package model;

/**
 * A product sold in the system.
 */
public class Product {
    private String proId;
    private String proModel;
    private String proCategory;
    private String proName;
    private double proCurrentPrice;
    private double proRawPrice;
    private double proDiscount;
    private int proLikesCount;

    /**
     * Constructs a product object.
     *
     * @param proId           unique product ID
     * @param proModel        product model
     * @param proCategory     product category
     * @param proName         product name
     * @param proCurrentPrice current price
     * @param proRawPrice     original price
     * @param proDiscount     discount percentage
     * @param proLikesCount   number of likes
     */
    public Product(String proId, String proModel, String proCategory,
                   String proName, double proCurrentPrice, double proRawPrice,
                   double proDiscount, int proLikesCount) {
        this.proId = proId;
        this.proModel = proModel;
        this.proCategory = proCategory;
        this.proName = proName;
        this.proCurrentPrice = proCurrentPrice;
        this.proRawPrice = proRawPrice;
        this.proDiscount = proDiscount;
        this.proLikesCount = proLikesCount;
    }

    /** Constructs a product with default values. */
    public Product() {
        this("", "", "", "", 0.0, 0.0, 0.0, 0);
    }

    /**
     * Returns the product information in a JSON-like format.
     *
     * @return the formatted string
     */
    @Override
    public String toString() {
        return String.format("{\"pro_id\":\"%s\", \"pro_model\":\"%s\", "
                + "\"pro_category\":\"%s\", \"pro_name\":\"%s\", "
                + "\"pro_current_price\":\"%s\", \"pro_raw_price\":\"%s\", "
                + "\"pro_discount\":\"%s\", \"pro_likes_count\":\"%s\"}",
                proId, proModel, proCategory, proName, proCurrentPrice,
                proRawPrice, proDiscount, proLikesCount);
    }

    /** Returns the product ID. */
    public String getProId() {
        return proId;
    }

    /** Returns the category. */
    public String getProCategory() {
        return proCategory;
    }

    /** Returns the product name. */
    public String getProName() {
        return proName;
    }

    /** Returns the current price. */
    public double getProCurrentPrice() {
        return proCurrentPrice;
    }

    /** Returns the discount percentage. */
    public double getProDiscount() {
        return proDiscount;
    }

    /** Returns the number of likes. */
    public int getProLikesCount() {
        return proLikesCount;
    }
}
