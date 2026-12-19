package finalproject.backend;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Invoice {

    private String invoiceId;
    private String patientId;
    private String appointmentId;
    private LocalDate createdDate;

    private double subtotal;
    private double discount;
    private double total;
    private double paidAmount;
    private double remainingBalance;

    private InvoiceStatus status;

    private List<InvoiceItem> items;
    private List<Payment> payments;

    // attributes for validation
    private boolean valid;
    private String validationMessage;

    //constructor
    public Invoice(String invoiceId, String patientId,
                   String appointmentId, LocalDate createdDate,
                   double subtotal, double discount, double total,
                   double paidAmount, double remainingBalance,
                   InvoiceStatus status) {

        this.invoiceId = invoiceId;
        this.patientId = patientId;
        this.appointmentId = appointmentId;
        this.createdDate = createdDate;

        this.subtotal = subtotal;
        this.discount = discount;
        this.total = total;
        this.paidAmount = paidAmount;
        this.remainingBalance = remainingBalance;

        this.status = status;

        this.items = new ArrayList<>();
        this.payments = new ArrayList<>();

        validate();
    }

    //getters for all fields
    public String getInvoiceId() {
        return invoiceId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDiscount() {
        return discount;
    }

    public double getTotal() {
        return total;
    }

    public double getPaidAmount() {
        return paidAmount;
    }

    public double getRemainingBalance() {
        return remainingBalance;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public List<InvoiceItem> getItems() {
        return new ArrayList<>(items);
    }

    public List<Payment> getPayments() {
        return new ArrayList<>(payments);
    }

    //validation getters
    public boolean isValid() {
        return valid;
    }

    public String getValidationMessage() {
        return validationMessage;
    }

    // Validate invoice information
    private void validate() {

        StringBuilder errors = new StringBuilder();

        // ID validation
        if (invoiceId == null || invoiceId.trim().isEmpty()) {
            errors.append("Invoice ID cannot be empty. ");
        }

        if (patientId == null || patientId.trim().isEmpty()) {
            errors.append("Patient ID cannot be empty. ");
        }

        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            errors.append("Appointment ID cannot be empty. ");
        }

        if (createdDate == null) {
            errors.append("Invoice date cannot be empty. ");
        }

        // Monetary values validation
        if (!Double.isFinite(subtotal) || subtotal < 0) {
            errors.append("Subtotal must be a valid non-negative amount. ");
        }

        if (!Double.isFinite(discount) || discount < 0) {
            errors.append("Discount must be a valid non-negative amount. ");
        }

        if (!Double.isFinite(total) || total < 0) {
            errors.append("Total must be a valid non-negative amount. ");
        }

        if (!Double.isFinite(paidAmount) || paidAmount < 0) {
            errors.append("Paid amount must be a valid non-negative amount. ");
        }

        if (!Double.isFinite(remainingBalance) || remainingBalance < 0) {
            errors.append("Remaining balance must be a valid non-negative amount. ");
        }

        // Check discount
        if (Double.isFinite(subtotal) && Double.isFinite(discount)
                && discount > subtotal) {
            errors.append("Discount cannot exceed subtotal. ");
        }

        // Check invoice calculations
        if (Double.isFinite(subtotal) && Double.isFinite(discount)
                && Double.isFinite(total)
                && Math.abs(total - (subtotal - discount)) > 0.01) {

            errors.append("Invoice total does not match subtotal minus discount. ");
        }

        if (Double.isFinite(total) && Double.isFinite(paidAmount)
                && Double.isFinite(remainingBalance)
                && Math.abs(remainingBalance - (total - paidAmount)) > 0.01) {

            errors.append("Remaining balance does not match total minus paid amount. ");
        }

        if (Double.isFinite(paidAmount) && Double.isFinite(total)
                && paidAmount > total) {
            errors.append("Paid amount cannot exceed invoice total. ");
        }

        // Status validation
        if (status == null) {
            errors.append("Invoice status cannot be empty. ");

        } else if (Double.isFinite(paidAmount)
                && Double.isFinite(remainingBalance)) {

            if (paidAmount == 0 && status != InvoiceStatus.UNPAID) {
                errors.append("Invoice status should be UNPAID. ");
            } else if (remainingBalance > 0 && paidAmount > 0
                    && status != InvoiceStatus.PARTIALLY_PAID) {
                errors.append("Invoice status should be PARTIALLY_PAID. ");
            } else if (remainingBalance == 0 && paidAmount > 0
                    && status != InvoiceStatus.PAID) {
                errors.append("Invoice status should be PAID. ");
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

    // Add an invoice item
    public synchronized void addItem(InvoiceItem item) {

        if (item == null) {
            validationMessage = "Invoice item cannot be null.";
            valid = false;
            return;
        }
        if (!item.isValid()) {
            validationMessage = item.getValidationMessage();
            valid = false;
            return; }

        double lineTotal = item.getLineTotal();

        if (!Double.isFinite(lineTotal) || lineTotal < 0) {
            validationMessage = "Invoice item must have a valid non-negative line total.";
            valid = false;
            return;
        }

        items.add(item);
        recalculate();
    }

    // Add a payment
    public synchronized void addPayment(Payment p) {

        if (p == null) {
            validationMessage = "Payment cannot be null.";
            valid = false;
            return;
        }

        if (p.getPaymentId() == null
                || p.getPaymentId().trim().isEmpty()) {
            validationMessage = "Payment ID cannot be empty.";
            valid = false;
            return;
        }

        if (p.getInvoiceId() == null
                || !p.getInvoiceId().equals(invoiceId)) {
            validationMessage = "Payment does not belong to this invoice.";
            valid = false;
            return;
        }

        if (!Double.isFinite(p.getAmount()) || p.getAmount() <= 0) {
            validationMessage = "Payment amount must be a positive valid number.";
            valid = false;
            return;
        }

        for (Payment existing : payments) {

            if (existing.getPaymentId() != null
                    && existing.getPaymentId().equals(p.getPaymentId())) {

                validationMessage = "This payment has already been recorded.";
                valid = false;
                return;
            }
        }

        if (p.getAmount() > remainingBalance) {
            validationMessage = "Payment cannot exceed the remaining balance.";
            valid = false;
            return;
        }

        payments.add(p);
        paidAmount = roundMoney(paidAmount + p.getAmount());

        recalculate();
    }

    // Apply a discount
    public synchronized void applyDiscount(DiscountStrategy d) {

        if (d == null) {
            validationMessage = "Discount strategy cannot be null.";
            valid = false;
            return;
        }

        double discountAmount = d.apply(subtotal);

        if (!Double.isFinite(discountAmount) || discountAmount < 0) {
            validationMessage = "Discount amount must be valid and non-negative.";
            valid = false;
            return;
        }

        double maximumDiscount = subtotal - paidAmount;

        if (maximumDiscount < 0) {
            maximumDiscount = 0;
        }

        discount = Math.min(discountAmount, maximumDiscount);

        recalculate();
    }

    // Recalculate invoice amounts
    public synchronized void recalculate() {

        if (!items.isEmpty()) {

            subtotal = 0;

            for (InvoiceItem item : items) {
                subtotal += item.getLineTotal();
            }
        }

        if (discount > subtotal - paidAmount) {
            discount = Math.max(0, subtotal - paidAmount);
        }

        subtotal = roundMoney(subtotal);
        discount = roundMoney(discount);

        total = roundMoney(subtotal - discount);

        remainingBalance = roundMoney(total - paidAmount);

        if (remainingBalance < 0) {
            remainingBalance = 0;
        }

        //update invoice status
        if (paidAmount <= 0) {
            status = InvoiceStatus.UNPAID;
        } else if (remainingBalance <= 0) {
            status = InvoiceStatus.PAID;
        } else {
            status = InvoiceStatus.PARTIALLY_PAID;
        }

        validate();
    }

    //round to two decimal places
    private double roundMoney(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    // Remove a payment if saving fails
    public synchronized boolean removePayment(String paymentId) {

        if (paymentId == null || paymentId.trim().isEmpty()) {
            return false;
        }

        for (int i = 0; i < payments.size(); i++) {

            Payment payment = payments.get(i);

            if (paymentId.equals(payment.getPaymentId())) {

                payments.remove(i);

                paidAmount = roundMoney(paidAmount - payment.getAmount());

                if (paidAmount < 0) {
                    paidAmount = 0;
                }

                recalculate();
                return true;
            }
        }

        return false;
    }

   
    // Load an existing payment without changing saved invoice totals
    public synchronized void loadPayment(Payment payment) {

        if (payment == null) {
            return;
        }

        if (payment.getPaymentId() == null
                || payment.getPaymentId().trim().isEmpty()) {
            return;
        }

        if (payment.getInvoiceId() == null
                || !invoiceId.equals(payment.getInvoiceId())) {
            return;
        }

        if (!Double.isFinite(payment.getAmount())
                || payment.getAmount() <= 0) {
            return;
        }

        for (Payment existing : payments) {

            if (existing.getPaymentId() != null
                    && existing.getPaymentId().equals(
                            payment.getPaymentId())) {
                return;
            }
        }

        payments.add(payment);
    } }

