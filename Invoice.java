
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

    private boolean valid;
    private String validationMessage;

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

    public boolean isValid() {
        return valid;
    }

    public String getValidationMessage() {
        return validationMessage;
    }

    private void validate() {

        StringBuilder errors = new StringBuilder();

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

        if (Double.isFinite(subtotal) && Double.isFinite(discount)
                && discount > subtotal) {
            errors.append("Discount cannot exceed subtotal. ");
        }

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

        if (errors.length() == 0) {
            valid = true;
            validationMessage = "";
        } else {
            valid = false;
            validationMessage = errors.toString().trim();
        }
    }

    public synchronized void addItem(InvoiceItem item) {

        if (item == null) {
            setError("Invoice item cannot be null.");
            return;
        }

        if (!item.isValid()) {
            setError(item.getValidationMessage());
            return;
        }

        if (item.getInvoiceId() == null
                || !invoiceId.equals(item.getInvoiceId())) {
            setError("Invoice item does not belong to this invoice.");
            return;
        }

        if (item.getItemId() == null || item.getItemId().trim().isEmpty()) {
            setError("Invoice item ID cannot be empty.");
            return;
        }

        for (InvoiceItem existing : items) {
            if (item.getItemId().equals(existing.getItemId())) {
                setError("This invoice item has already been added.");
                return;
            }
        }

        if (!Double.isFinite(item.getLineTotal()) || item.getLineTotal() < 0) {
            setError("Invoice item must have a valid non-negative line total.");
            return;
        }

        items.add(item);
        recalculate();
    }

    public synchronized void addPayment(Payment payment) {

        if (payment == null) {
            setError("Payment cannot be null.");
            return;
        }

        if (payment.getPaymentId() == null
                || payment.getPaymentId().trim().isEmpty()) {
            setError("Payment ID cannot be empty.");
            return;
        }

        if (payment.getInvoiceId() == null
                || !invoiceId.equals(payment.getInvoiceId())) {
            setError("Payment does not belong to this invoice.");
            return;
        }

        if (!Double.isFinite(payment.getAmount()) || payment.getAmount() <= 0) {
            setError("Payment amount must be a positive valid number.");
            return;
        }

        for (Payment existing : payments) {
            if (payment.getPaymentId().equals(existing.getPaymentId())) {
                setError("This payment has already been recorded.");
                return;
            }
        }

        if (payment.getAmount() > remainingBalance) {
            setError("Payment cannot exceed the remaining balance.");
            return;
        }

        payments.add(payment);
        paidAmount = roundMoney(paidAmount + payment.getAmount());

        recalculate();
    }

    // Loads a persisted payment without increasing paidAmount again.
    public synchronized void loadPayment(Payment payment) {

        if (payment == null
                || payment.getPaymentId() == null
                || payment.getPaymentId().trim().isEmpty()
                || payment.getInvoiceId() == null
                || !invoiceId.equals(payment.getInvoiceId())
                || !Double.isFinite(payment.getAmount())
                || payment.getAmount() <= 0
                || payment.getPaymentMethod() == null
                || payment.getPaidAt() == null) {
            return;
        }

        for (Payment existing : payments) {
            if (payment.getPaymentId().equals(existing.getPaymentId())) {
                return;
            }
        }

        payments.add(payment);
    }

    public synchronized void applyDiscount(DiscountStrategy strategy) {

        if (strategy == null) {
            setError("Discount strategy cannot be null.");
            return;
        }

        double discountAmount = strategy.apply(subtotal);

        if (!Double.isFinite(discountAmount) || discountAmount < 0) {
            setError("Discount amount must be valid and non-negative.");
            return;
        }

        double maximumDiscount = Math.max(0, subtotal - paidAmount);
        discount = Math.min(discountAmount, maximumDiscount);

        recalculate();
    }

    public synchronized void recalculate() {

        if (!items.isEmpty()) {

            double calculatedSubtotal = 0;

            for (InvoiceItem item : items) {
                calculatedSubtotal += item.getLineTotal();
            }

            subtotal = calculatedSubtotal;
        }

        subtotal = roundMoney(subtotal);

        if (!Double.isFinite(subtotal) || subtotal < 0
                || !Double.isFinite(paidAmount) || paidAmount < 0) {
            setError("Invoice contains invalid monetary values.");
            return;
        }

        discount = Math.min(Math.max(0, discount),
                Math.max(0, subtotal - paidAmount));

        discount = roundMoney(discount);
        total = roundMoney(subtotal - discount);

        if (paidAmount > total + 0.001) {
            setError("Paid amount cannot exceed the invoice total.");
            remainingBalance = 0;
        } else {
            remainingBalance = roundMoney(Math.max(0, total - paidAmount));
        }

        if (paidAmount <= 0) {
            status = InvoiceStatus.UNPAID;
        } else if (remainingBalance <= 0) {
            status = InvoiceStatus.PAID;
        } else {
            status = InvoiceStatus.PARTIALLY_PAID;
        }

        validate();
    }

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

    private void setError(String message) {
        valid = false;
        validationMessage = message;
    }

    private double roundMoney(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
