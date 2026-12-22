package payable;

// Course reference: Week 9 - Interfaces as contracts.
public interface Payable {
    boolean processPayment();
    boolean refundPayment();
}
