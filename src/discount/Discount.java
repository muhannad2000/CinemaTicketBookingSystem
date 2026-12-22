package discount;

public class Discount {
    public static final String PROMO_CODE="CINEMA10";
    private static final double RATE=0.10;
    public double calculateDiscount(double price) { return calculateDiscount(price,PROMO_CODE); }
    public double calculateDiscount(double price, String code) { return code!=null && PROMO_CODE.equalsIgnoreCase(code.trim()) ? price*RATE : 0.0; }
    public double applyDiscount(double price, String code) { double result = price - calculateDiscount(price,code);
        if (result < 0.0) return 0.0;
        return result; }
}
