
package finalproject.backend;
import java.time.LocalDate;
import java.util.UUID; //for unique id's generation

public class InvoiceBuilder {

    private Invoice invoice;
    private DiscountStrategy discount;

    public InvoiceBuilder(String patientId,String appointmentId, LocalDate date) {

        if (patientId == null || patientId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID cannot be empty.");}

        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Appointment ID cannot be empty.");
        }

        if (date == null) {
            throw new IllegalArgumentException("Invoice date cannot be null.");
        }

        // Generate an invoice id internally.
        String invoiceId = UUID.randomUUID().toString();

        invoice = new Invoice(
                invoiceId,
                patientId,
                appointmentId,
                date,
                0.0,                 // subtotal
                0.0,                 // discount
                0.0,                 // total
                0.0,                 // paid amount
                0.0,                 // remaining balance
                InvoiceStatus.UNPAID
        );

        // Default to no discount.
        discount = new NoDiscount();
    }

    // Set discount strategy
    public InvoiceBuilder setDiscount(DiscountStrategy discount) {

        if (discount == null) {
            throw new IllegalArgumentException(
                    "Discount strategy cannot be null."
            );
        }

        this.discount = discount;
        return this;
    }

    // Add an item to the invoice
    public InvoiceBuilder addItem(String description,
                                  int quantity,
                                  double unitPrice) {

        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Item description cannot be empty."
            );
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
            );
        }

        if (!Double.isFinite(unitPrice) || unitPrice < 0) {
            throw new IllegalArgumentException(
                    "Unit price must be a valid non-negative amount."
            );
        }

        double lineTotal = roundMoney(quantity * unitPrice);

        String itemId = UUID.randomUUID().toString();

        InvoiceItem item = new InvoiceItem(
                itemId,
                invoice.getInvoiceId(),
                description,
                quantity,
                unitPrice,
                lineTotal
        );

        if (!item.isValid()) {
            throw new IllegalArgumentException(
                    item.getValidationMessage()
            );
        }

        invoice.addItem(item);

        if (!invoice.isValid()) {
            throw new IllegalStateException(
                    invoice.getValidationMessage()
            );
        }

        return this;
    }

    // Build and return the invoice
    public Invoice build() {

        invoice.applyDiscount(discount);

        if (!invoice.isValid()) {
            throw new IllegalStateException(
                    invoice.getValidationMessage()
            );
        }

        return invoice;
    }

    // Round monetary values to two decimal places
    private double roundMoney(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
