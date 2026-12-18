
package finalproject.backend;

import java.time.LocalDateTime;

public class Payment {

    private String paymentId;
    private String invoiceId;
    private double amount;
    private PaymentMethod paymentMethod;
    private LocalDateTime paidAt;

    // Constructor
    public Payment(String paymentId, String invoiceId,
                   double amount, PaymentMethod paymentMethod,
                   LocalDateTime paidAt) {

        if (paymentId == null || paymentId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Payment ID cannot be empty."
            );
        }

        if (invoiceId == null || invoiceId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Invoice ID cannot be empty."
            );
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero."
            );
        }

        if (paymentMethod == null) {
            throw new IllegalArgumentException(
                    "Payment method cannot be null."
            );
        }

        if (paidAt == null) {
            throw new IllegalArgumentException(
                    "Payment date cannot be null."
            );
        }

        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paidAt = paidAt;
    }

    // Getters
    public String getPaymentId() {
        return paymentId;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
