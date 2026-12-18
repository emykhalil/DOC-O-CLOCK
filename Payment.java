
package finalproject.backend;

import java.time.LocalDateTime;

public class Payment {

    // attributes
    private String paymentId;
    private String invoiceId;
    private double amount;
    private PaymentMethod method;
    private LocalDateTime paidAt;

    public Payment(String paymentId, String invoiceId,
                   double amount, PaymentMethod method,
                   LocalDateTime paidAt) {

        if (paymentId == null || paymentId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Payment ID cannot be empty.");
        }

        if (invoiceId == null || invoiceId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Invoice ID cannot be empty.");
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero.");
        }

        if (method == null) {
            throw new IllegalArgumentException(
                    "Payment method cannot be null.");
        }

        if (paidAt == null) {
            throw new IllegalArgumentException(
                    "Payment date cannot be null.");
        }

        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.amount = amount;
        this.method = method;
        this.paidAt = paidAt;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
