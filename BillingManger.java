
package finalproject.backend;

import finalproject.filehandling.FileHandler;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BillingManager {

    private final List<Invoice> invoices = new ArrayList<>();

    private final FileHandler fileHandler;
    private final ConsultationManager consultationManager;
    private final StaffManager staffManager;
    private final PharmacyManager pharmacyManager;

    public BillingManager(
            FileHandler fileHandler,
            ConsultationManager consultationManager,
            StaffManager staffManager,
            PharmacyManager pharmacyManager) {

        this.fileHandler = fileHandler;
        this.consultationManager = consultationManager;
        this.staffManager = staffManager;
        this.pharmacyManager = pharmacyManager;

        loadFromFile();
    }

    // Load invoices, invoice items, and payments from files
    public synchronized void loadFromFile() {

        invoices.clear();

        if (fileHandler == null) {
            return;
        }

        List<Invoice> loadedInvoices = fileHandler.loadInvoices();

        if (loadedInvoices != null) {
            invoices.addAll(loadedInvoices);
        }

        List<InvoiceItem> allItems = fileHandler.loadInvoiceItems();

        if (allItems != null) {
            for (InvoiceItem item : allItems) {

                if (item == null) {
                    continue;
                }

                Invoice invoice = findById(item.getInvoiceId());

                if (invoice != null) {
                    invoice.addItem(item);
                }
            }
        }

        List<Payment> allPayments = fileHandler.loadPayments();

        if (allPayments != null) {
            for (Payment payment : allPayments) {

                if (payment == null) {
                    continue;
                }

                Invoice invoice = findById(payment.getInvoiceId());

                if (invoice != null) {
                    // Adds payment to the payment list without
                    // increasing the already-loaded paidAmount.
                    invoice.loadPayment(payment);
                }
            }
        }
    }

    // Create an invoice for a completed consultation
    public synchronized String createInvoice(
            String appointmentId,
            DiscountStrategy discount) {

        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            return "Appointment ID is required.";
        }

        if (consultationManager == null) {
            return "Consultation manager is unavailable.";
        }

        if (staffManager == null) {
            return "Staff manager is unavailable.";
        }

        if (pharmacyManager == null) {
            return "Pharmacy manager is unavailable.";
        }

        Consultation consultation =
                consultationManager.findByAppointment(appointmentId);

        if (consultation == null) {
            return "Consultation not found.";
        }

        if (!consultation.isCompleted()) {
            return "Consultation must be completed before billing.";
        }

        // Prevent duplicate invoices for the same appointment
        for (Invoice existing : invoices) {

            if (appointmentId.equals(existing.getAppointmentId())) {
                return "An invoice already exists for this appointment.";
            }
        }

        Doctor doctor = staffManager.findDoctor(
                consultation.getDoctorId());

        if (doctor == null) {
            return "Doctor not found.";
        }

        double consultationFee = doctor.getConsultationFee();

        double medicationCharges =
                pharmacyManager.getMedicationCharges(
                        consultation.getId());

        if (!Double.isFinite(consultationFee)
                || consultationFee < 0
                || !Double.isFinite(medicationCharges)
                || medicationCharges < 0) {

            return "Invalid billing amount.";
        }

        if (discount == null) {
            discount = new NoDiscount();
        }

        String invoiceId = nextInvoiceId();

        Invoice invoice = new Invoice(
                invoiceId,
                consultation.getPatientId(),
                appointmentId,
                LocalDate.now(),
                0,
                0,
                0,
                0,
                0,
                InvoiceStatus.UNPAID
        );

        if (!invoice.isValid()) {
            return invoice.getValidationMessage();
        }

        // Add consultation fee
        InvoiceItem consultationItem = new InvoiceItem(
                nextItemId(),
                invoiceId,
                "Consultation fee",
                1,
                consultationFee,
                consultationFee
        );

        if (!consultationItem.isValid()) {
            return consultationItem.getValidationMessage();
        }

        invoice.addItem(consultationItem);

        if (!invoice.isValid()) {
            return invoice.getValidationMessage();
        }

        // Add medication charges when they exist
        if (medicationCharges > 0) {

            InvoiceItem medicationItem = new InvoiceItem(
                    nextItemId(),
                    invoiceId,
                    "Medication charges",
                    1,
                    medicationCharges,
                    medicationCharges
            );

            if (!medicationItem.isValid()) {
                return medicationItem.getValidationMessage();
            }

            invoice.addItem(medicationItem);

            if (!invoice.isValid()) {
                return invoice.getValidationMessage();
            }
        }

        // Apply selected discount strategy
        try {
            invoice.applyDiscount(discount);
        } catch (IllegalArgumentException e) {
            return "Invalid discount: " + e.getMessage();
        }

        if (!invoice.isValid()) {
            return invoice.getValidationMessage();
        }

        invoices.add(invoice);

        if (!saveAll()) {
            invoices.remove(invoice);
            return "Invoice could not be saved.";
        }

        return "Invoice created successfully. ID: " + invoiceId;
    }

    // Record a payment after validating it
    public synchronized String recordPayment(
            String invoiceId,
            double amount,
            PaymentMethod method) {

        if (invoiceId == null || invoiceId.trim().isEmpty()) {
            return "Please select a valid invoice.";
        }

        Invoice invoice = findById(invoiceId);

        if (invoice == null) {
            return "Invoice not found.";
        }

        if (!Double.isFinite(amount)) {
            return "Payment amount must be a valid number.";
        }

        if (amount <= 0) {
            return "Payment amount must be greater than zero.";
        }

        if (method == null) {
            return "Please select a payment method.";
        }

        if (!invoice.isValid()) {
            return "Invoice is invalid: "
                    + invoice.getValidationMessage();
        }

        if (invoice.getRemainingBalance() <= 0) {
            return "This invoice has already been fully paid.";
        }

        if (amount > invoice.getRemainingBalance()) {
            return "Payment exceeds the remaining balance. Remaining balance: "
                    + invoice.getRemainingBalance();
        }

        Payment payment = new Payment(
                nextPaymentId(),
                invoiceId,
                amount,
                method,
                LocalDateTime.now()
        );

        // Invoice.addPayment() returns void.
        invoice.addPayment(payment);

        // Check whether Invoice accepted the payment.
        if (!invoice.isValid()) {
            return "Unable to add payment: "
                    + invoice.getValidationMessage();
        }

        // Save all billing data.
        if (!saveAll()) {

            // Restore the in-memory invoice if saving failed.
            invoice.removePayment(payment.getPaymentId());

            return "Payment could not be saved. Please try again.";
        }

        return "Payment recorded successfully.";
    }

    // Return invoices that are not fully paid
    public synchronized List<Invoice> getUnpaid() {

        List<Invoice> unpaidInvoices = new ArrayList<>();

        for (Invoice invoice : invoices) {

            if (invoice.getStatus() != InvoiceStatus.PAID) {
                unpaidInvoices.add(invoice);
            }
        }

        return unpaidInvoices;
    }

    // Return invoices belonging to a specific patient
    public synchronized List<Invoice> getByPatient(String patientId) {

        List<Invoice> patientInvoices = new ArrayList<>();

        if (patientId == null || patientId.trim().isEmpty()) {
            return patientInvoices;
        }

        for (Invoice invoice : invoices) {

            if (patientId.equals(invoice.getPatientId())) {
                patientInvoices.add(invoice);
            }
        }

        return patientInvoices;
    }

    // Calculate revenue from payments within a date range
    public synchronized double getRevenue(
            LocalDate from,
            LocalDate to) {

        if (from == null || to == null || from.isAfter(to)) {
            return 0.0;
        }

        double revenue = 0.0;

        for (Invoice invoice : invoices) {

            for (Payment payment : invoice.getPayments()) {

                if (payment.getPaidAt() == null) {
                    continue;
                }

                LocalDate paymentDate =
                        payment.getPaidAt().toLocalDate();

                if (!paymentDate.isBefore(from)
                        && !paymentDate.isAfter(to)) {

                    revenue += payment.getAmount();
                }
            }
        }

        return Math.round(revenue * 100.0) / 100.0;
    }

    // Find an invoice using its ID
    public synchronized Invoice findById(String id) {

        if (id == null || id.trim().isEmpty()) {
            return null;
        }

        for (Invoice invoice : invoices) {

            if (id.equals(invoice.getInvoiceId())) {
                return invoice;
            }
        }

        return null;
    }

    // Generate the next invoice ID
    private String nextInvoiceId() {

        List<String> ids = new ArrayList<>();

        for (Invoice invoice : invoices) {
            ids.add(invoice.getInvoiceId());
        }

        return nextId("INV-", ids);
    }

    // Generate the next invoice item ID
    private String nextItemId() {

        List<String> ids = new ArrayList<>();

        for (Invoice invoice : invoices) {

            for (InvoiceItem item : invoice.getItems()) {
                ids.add(item.getItemId());
            }
        }

        return nextId("ITEM-", ids);
    }

    // Generate the next payment ID
    private String nextPaymentId() {

        List<String> ids = new ArrayList<>();

        for (Invoice invoice : invoices) {

            for (Payment payment : invoice.getPayments()) {
                ids.add(payment.getPaymentId());
            }
        }

        return nextId("PAY-", ids);
    }

    // Common ID generation method
    private String nextId(String prefix, List<String> ids) {

        int highest = 0;

        for (String id : ids) {

            if (id == null || !id.startsWith(prefix)) {
                continue;
            }

            try {
                int number = Integer.parseInt(
                        id.substring(prefix.length()));

                if (number > highest) {
                    highest = number;
                }

            } catch (NumberFormatException e) {
                // Ignore IDs with an invalid number.
            }
        }

        return prefix + String.format("%03d", highest + 1);
    }

    // Save all billing data
    private boolean saveAll() {

        if (fileHandler == null) {
            return false;
        }

        List<InvoiceItem> allItems = new ArrayList<>();
        List<Payment> allPayments = new ArrayList<>();

        for (Invoice invoice : invoices) {

            allItems.addAll(invoice.getItems());
            allPayments.addAll(invoice.getPayments());
        }

        boolean invoicesSaved =
                fileHandler.saveInvoices(invoices);

        boolean itemsSaved =
                fileHandler.saveInvoiceItems(allItems);

        boolean paymentsSaved =
                fileHandler.savePayments(allPayments);

        return invoicesSaved && itemsSaved && paymentsSaved;
    }
}
