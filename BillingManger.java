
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

    public synchronized void loadFromFile() {

        invoices.clear();

        if (fileHandler == null) {
            return;
        }

        List<Invoice> loadedInvoices = fileHandler.loadInvoices();

        if (loadedInvoices != null) {
            for (Invoice invoice : loadedInvoices) {
                if (invoice != null) {
                    invoices.add(invoice);
                }
            }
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
                    invoice.loadPayment(payment);
                }
            }
        }
    }

    public synchronized String createInvoice(
            String appointmentId,
            DiscountStrategy discount) {

        if (appointmentId == null || appointmentId.trim().isEmpty()) {
            return "Appointment ID is required.";
        }

        if (consultationManager == null
                || staffManager == null
                || pharmacyManager == null) {
            return "Billing services are not available.";
        }

        Consultation consultation =
                consultationManager.findByAppointment(appointmentId);

        if (consultation == null) {
            return "Consultation not found.";
        }

        if (!consultation.isCompleted()) {
            return "Consultation must be completed before billing.";
        }

        for (Invoice existing : invoices) {
            if (appointmentId.equals(existing.getAppointmentId())) {
                return "An invoice already exists for this appointment.";
            }
        }

        Doctor doctor = staffManager.findDoctor(consultation.getDoctorId());

        if (doctor == null) {
            return "Doctor not found.";
        }

        double consultationFee = doctor.getConsultationFee();

        double medicationCharges =
                pharmacyManager.getMedicationCharges(consultation.getId());

        if (!Double.isFinite(consultationFee) || consultationFee < 0
                || !Double.isFinite(medicationCharges)
                || medicationCharges < 0) {
            return "Invalid billing amount.";
        }

        if (discount == null) {
            discount = new NoDiscount();
        }

        try {
            InvoiceBuilder builder = new InvoiceBuilder(
                    nextInvoiceId(),
                    consultation.getPatientId(),
                    appointmentId,
                    LocalDate.now()
            );

            builder.addItem(
                    nextItemId(),
                    "Consultation fee",
                    1,
                    consultationFee
            );

            if (medicationCharges > 0) {
                builder.addItem(
                        nextItemId(),
                        "Medication charges",
                        1,
                        medicationCharges
                );
            }

            Invoice invoice = builder
                    .setDiscount(discount)
                    .build();

            if (!invoice.isValid()) {
                return invoice.getValidationMessage();
            }

            invoices.add(invoice);

            if (!saveAll()) {
                invoices.remove(invoice);
                return "Invoice could not be saved.";
            }

            return "";

        } catch (IllegalArgumentException | IllegalStateException e) {
            return e.getMessage();
        }
    }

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

        if (!Double.isFinite(amount) || amount <= 0) {
            return "Payment amount must be a valid number greater than zero.";
        }

        if (invoice.getRemainingBalance() <= 0) {
            return "This invoice has already been fully paid.";
        }

        if (amount > invoice.getRemainingBalance()) {
            return "Payment exceeds the remaining balance. Remaining balance: "
                    + invoice.getRemainingBalance();
        }

        if (method == null) {
            return "Please select a payment method.";
        }

        Payment payment;

        try {
            payment = new Payment(
                    nextPaymentId(),
                    invoiceId,
                    amount,
                    method,
                    LocalDateTime.now()
            );
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }

        invoice.addPayment(payment);

        if (!invoice.isValid()) {
            invoice.removePayment(payment.getPaymentId());
            return "Unable to record payment: "
                    + invoice.getValidationMessage();
        }

        if (!saveAll()) {
            invoice.removePayment(payment.getPaymentId());
            return "Payment could not be saved.";
        }

        return "";
    }

    public synchronized List<Invoice> getUnpaid() {

        List<Invoice> unpaidInvoices = new ArrayList<>();

        for (Invoice invoice : invoices) {
            if (invoice.getStatus() != InvoiceStatus.PAID) {
                unpaidInvoices.add(invoice);
            }
        }

        return unpaidInvoices;
    }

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

    public synchronized double getRevenue(LocalDate from, LocalDate to) {

        if (from == null || to == null || from.isAfter(to)) {
            return 0.0;
        }

        double revenue = 0.0;

        for (Invoice invoice : invoices) {
            for (Payment payment : invoice.getPayments()) {

                if (payment.getPaidAt() == null) {
                    continue;
                }

                LocalDate paymentDate = payment.getPaidAt().toLocalDate();

                if (!paymentDate.isBefore(from)
                        && !paymentDate.isAfter(to)) {
                    revenue += payment.getAmount();
                }
            }
        }

        return Math.round(revenue * 100.0) / 100.0;
    }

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

    private String nextInvoiceId() {

        List<String> ids = new ArrayList<>();

        for (Invoice invoice : invoices) {
            ids.add(invoice.getInvoiceId());
        }

        return nextId("INV-", ids);
    }

    private String nextItemId() {

        List<String> ids = new ArrayList<>();

        for (Invoice invoice : invoices) {
            for (InvoiceItem item : invoice.getItems()) {
                ids.add(item.getItemId());
            }
        }

        return nextId("ITEM-", ids);
    }

    private String nextPaymentId() {

        List<String> ids = new ArrayList<>();

        for (Invoice invoice : invoices) {
            for (Payment payment : invoice.getPayments()) {
                ids.add(payment.getPaymentId());
            }
        }

        return nextId("PAY-", ids);
    }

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
                // Ignore IDs with an invalid numeric suffix.
            }
        }

        return prefix + String.format("%03d", highest + 1);
    }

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

        boolean invoicesSaved = fileHandler.saveInvoices(invoices);
        boolean itemsSaved = fileHandler.saveInvoiceItems(allItems);
        boolean paymentsSaved = fileHandler.savePayments(allPayments);

        return invoicesSaved && itemsSaved && paymentsSaved;
    }
}
