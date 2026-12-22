package payment;

import java.util.Locale;

import payable.Payable;

public class Payment implements Payable {
    private static int nextId=1;
    private final int paymentId;
    private final double amount;
    private final String paymentMethod;
    private String paymentStatus="PENDING";
    public Payment(double amount, String paymentMethod) { this.paymentId=nextId++; this.amount=amount; this.paymentMethod=paymentMethod; }
    public int getPaymentId() { return paymentId; }
    public double getAmount() { return amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    @Override public boolean processPayment() { if (amount<0 || !paymentStatus.equals("PENDING")) return false; paymentStatus="PAID"; return true; }
    @Override public boolean refundPayment() { if (!paymentStatus.equals("PAID")) return false; paymentStatus="REFUNDED"; return true; }
    public void displayPayment() { System.out.printf(Locale.US, "Payment #%d: %s, %.2f TL (%s)\n",paymentId,paymentMethod,amount,paymentStatus); }
}
