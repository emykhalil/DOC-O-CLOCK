
package finalproject.backend;

public class InvoiceItem {

    private String itemId;
    private String invoiceId;
    private String description;
    private int quantity;
    private double unitPrice;
    private double lineTotal;

    // Validation attributes
    private boolean valid;
    private String validationMessage;

    // Constructor
    public InvoiceItem(String itemId, String invoiceId,
                       String description, int quantity,
                       double unitPrice, double lineTotal) {

        this.itemId = itemId;
        this.invoiceId = invoiceId;
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;

        validate();
    }

    // Getters
    public String getItemId() {
        return itemId;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getDescription() {
        return description;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getLineTotal() {
        return lineTotal;
    }

    // Validation getters
    public boolean isValid() {
        return valid;
    }

    public String getValidationMessage() {
        return validationMessage;
    }

    // Validate invoice item information
    private void validate() {

        StringBuilder errors = new StringBuilder();

        // ID validation
        if (itemId == null || itemId.trim().isEmpty()) {
            errors.append("Item ID cannot be empty. ");
        }

        if (invoiceId == null || invoiceId.trim().isEmpty()) {
            errors.append("Invoice ID cannot be empty. ");
        }

        // Description validation
        if (description == null || description.trim().isEmpty()) {
            errors.append("Item description cannot be empty. ");
        }

        // Quantity validation
        if (quantity <= 0) {
            errors.append("Quantity must be greater than zero. ");
        }

        // Unit price validation
        if (!Double.isFinite(unitPrice) || unitPrice < 0) {
            errors.append("Unit price must be a valid non-negative amount. ");
        }

        // Line total validation
        if (!Double.isFinite(lineTotal) || lineTotal < 0) {
            errors.append("Line total must be a valid non-negative amount. ");
        }

        // Check line total calculation
        if (quantity > 0 && Double.isFinite(unitPrice)
                && unitPrice >= 0 && Double.isFinite(lineTotal)) {

            double expectedTotal = roundMoney(quantity * unitPrice);

            if (Math.abs(lineTotal - expectedTotal) > 0.01) {
                errors.append("Line total must equal quantity multiplied by unit price. ");
            }
        }

        // Set validation result
        if (errors.length() == 0) {
            valid = true;
            validationMessage = "";
        } else {
            valid = false;
            validationMessage = errors.toString().trim();
        }
    }

    // Round monetary values to two decimal places
    private double roundMoney(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
