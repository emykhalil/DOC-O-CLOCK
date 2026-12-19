
package finalproject.backend;

import java.time.LocalDate;

public class InvoiceBuilder {

    private final Invoice invoice;
    private DiscountStrategy discount;

    public InvoiceBuilder(String invoiceId, String patientId,
                          String appointmentId, LocalDate date) {

        if (invoiceId == null || invoiceId.trim().isEmpty()) {
            throw new IllegalArgumentException("Invoice ID cannot be empty.");
        }

        if (patientId == null || patientId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID cannot be empty.");
        }

        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Appointment ID cannot be empty.");
        }

        if (date == null) {
            throw new IllegalArgumentException("Invoice date cannot be null.");
        }

        invoice = new Invoice(
                invoiceId,
                patientId,
                appointmentId,
                date,
                0.0,
                0.0,
                0.0,
                0.0,
                0.0,
                InvoiceStatus.UNPAID
        );

        discount = new NoDiscount();
    }

    public InvoiceBuilder setDiscount(DiscountStrategy discount) {

        if (discount == null) {
            throw new IllegalArgumentException("Discount cannot be null.");
        }

        this.discount = discount;
        return this;
    }

    public InvoiceBuilder addItem(String itemId, String description,
                                  int quantity, double unitPrice) {

        if (itemId == null || itemId.trim().isEmpty()) {
            throw new IllegalArgumentException("Item ID cannot be empty.");
        }

        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        if (!Double.isFinite(unitPrice) || unitPrice < 0) {
            throw new IllegalArgumentException(
                    "Unit price must be a valid non-negative amount.");
        }

        double lineTotal = roundMoney(quantity * unitPrice);

        if (!Double.isFinite(lineTotal)) {
            throw new IllegalArgumentException("Item total is invalid.");
        }

        InvoiceItem item = new InvoiceItem(
                itemId,
                invoice.getInvoiceId(),
                description,
                quantity,
                unitPrice,
                lineTotal
        );

        if (!item.isValid()) {
            throw new IllegalArgumentException(item.getValidationMessage());
        }

        invoice.addItem(item);

        if (!invoice.isValid()) {
            throw new IllegalStateException(invoice.getValidationMessage());
        }

        return this;
    }

    public Invoice build() {

        invoice.applyDiscount(discount);

        if (!invoice.isValid()) {
            throw new IllegalStateException(invoice.getValidationMessage());
        }

        return invoice;
    }

    private double roundMoney(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
