package finalproject.backend;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class HospitalSystem implements HospitalService {

    private final PatientManager patientManager;
    private final StaffManager staffManager;
    private final AppointmentManager appointmentManager;
    private final QueueManager queueManager;
    private final ConsultationManager consultationManager;
    private final PharmacyManager pharmacyManager;
    private final BillingManager billingManager;
    private Staff currentUser;

    public HospitalSystem(PatientManager patientManager, StaffManager staffManager,
            AppointmentManager appointmentManager, QueueManager queueManager,
            ConsultationManager consultationManager, PharmacyManager pharmacyManager,
            BillingManager billingManager) {
        this.patientManager = patientManager;
        this.staffManager = staffManager;
        this.appointmentManager = appointmentManager;
        this.queueManager = queueManager;
        this.consultationManager = consultationManager;
        this.pharmacyManager = pharmacyManager;
        this.billingManager = billingManager;
        this.currentUser = null;
    }

    @Override
    public Staff login(String username, String password) {
        currentUser = staffManager.login(username, password);
        return currentUser;
    }

    @Override
    public void logout() {
        currentUser = null;
    }

    @Override
    public Staff getCurrentUser() {
        return currentUser;
    }

    @Override
    public String registerPatient(String fullName, String phone, String address, LocalDate dob, String emergencyContact) {
        return patientManager.registerPatient(fullName, phone, address, dob, emergencyContact);
    }

    @Override
    public String updatePatient(String id, String fullName, String phone, String address, String emergencyContact) {
        return patientManager.updatePatient(id, fullName, phone, address, emergencyContact);
    }

    @Override
    public String deactivatePatient(String id) {
        return patientManager.deactivatePatient(id);
    }

    @Override
    public List<Patient> searchPatientsById(String text) {
        return patientManager.searchById(text);
    }

    @Override
    public List<Patient> searchPatientsByName(String text) {
        return patientManager.searchByName(text);
    }

    @Override
    public List<Patient> searchPatientsByPhone(String text) {
        return patientManager.searchByPhone(text);
    }

    @Override
    public Patient getPatient(String id) {
        return patientManager.findById(id);
    }

    @Override
    public String addStaff(Role role, String fullName, String username, String password) {
        return staffManager.addStaff(role, fullName, username, password);
    }

    @Override
    public String addDoctor(String fullName, String username, String password, String specialty, double fee, int slotMinutes, String departmentId, LocalTime workStart, LocalTime workEnd) {
        return staffManager.addDoctor(fullName, username, password, specialty, fee, slotMinutes, departmentId, workStart, workEnd);
    }

    @Override
    public String updateDoctor(String id, String specialty, double fee, int slotMinutes, LocalTime workStart, LocalTime workEnd) {
        return staffManager.updateDoctor(id, specialty, fee, slotMinutes, workStart, workEnd);
    }

    @Override
    public String deactivateStaff(String id) {
        return staffManager.deactivateStaff(id);
    }

    @Override
    public List<Staff> getAllStaff() {
        return staffManager.getAllStaff();
    }

    @Override
    public List<Doctor> getDoctors() {
        return staffManager.getActiveDoctors();
    }

    @Override
    public String addDepartment(String name, String description) {
        return staffManager.addDepartment(name, description);
    }

    @Override
    public List<Department> getDepartments() {
        return staffManager.getDepartments();
    }

    @Override
    public String bookAppointment(String patientId, String doctorId, LocalDate date, LocalTime time) {
        return appointmentManager.book(patientId, doctorId, date, time);
    }

    @Override
    public String rescheduleAppointment(String id, LocalDate date, LocalTime time) {
        return appointmentManager.reschedule(id, date, time);
    }

    @Override
    public String cancelAppointment(String id) {
        return appointmentManager.cancel(id);
    }

    @Override
    public List<LocalTime> getAvailableSlots(String doctorId, LocalDate date) {
        return appointmentManager.getAvailableSlots(doctorId, date);
    }

    @Override
    public List<Appointment> getDoctorSchedule(String doctorId, LocalDate date) {
        return appointmentManager.getDoctorSchedule(doctorId, date);
    }

    @Override
    public String checkIn(String appointmentId, Priority priority) {
        return queueManager.checkInAppointment(appointmentId, priority);
    }

    @Override
    public QueueEntry callNext(String doctorId) {
        return queueManager.callNext(doctorId);
    }

    @Override
    public String markNoResponse(String token) {
        return queueManager.markNoResponse(token);
    }

    @Override
    public String markDone(String token) {
        return queueManager.markDone(token);
    }

    @Override
    public List<QueueEntry> getWaiting(String doctorId) {
        return queueManager.getWaiting(doctorId);
    }

    @Override
    public String startConsultation(String appointmentId) {
        return consultationManager.start(appointmentId);
    }

    @Override
    public String saveConsultation(String id, String symptoms, String diagnosis, String notes, VitalSigns vitals) {
        return consultationManager.saveDetails(id, symptoms, diagnosis, notes, vitals);
    }

    @Override
    public String requestTest(String consultationId, String testName) {
        return consultationManager.requestTest(consultationId, testName);
    }

    @Override
    public String completeConsultation(String id) {
        return consultationManager.complete(id);
    }

    @Override
    public List<Consultation> getPatientHistory(String patientId) {
        return consultationManager.getByPatient(patientId);
    }

    @Override
    public String addPrescription(String consultationId, List<PrescriptionItem> items) {
        return pharmacyManager.addPrescription(consultationId, items);
    }

    @Override
    public List<Prescription> getPendingPrescriptions() {
        return pharmacyManager.getPending();
    }

    @Override
    public String dispense(String prescriptionId, String medicationId, int quantity) {
        return pharmacyManager.dispense(prescriptionId, medicationId, quantity);
    }

    @Override
    public String rejectPrescription(String id) {
        return pharmacyManager.reject(id);
    }

    @Override
    public String addMedication(String name, String category, int stock, int reorderLevel, double unitPrice) {
        return pharmacyManager.addMedication(name, category, stock, reorderLevel, unitPrice);
    }

    @Override
    public String addStock(String medicationId, int quantity) {
        return pharmacyManager.addStock(medicationId, quantity);
    }

    @Override
    public List<Medication> getMedications() {
        return pharmacyManager.getMedications();
    }

    @Override
    public String createInvoice(String appointmentId, DiscountStrategy discount) {
        return billingManager.createInvoice(appointmentId, discount);
    }

    @Override
    public String recordPayment(String invoiceId, double amount, PaymentMethod method) {
        return billingManager.recordPayment(invoiceId, amount, method);
    }

    @Override
    public List<Invoice> getUnpaidInvoices() {
        return billingManager.getUnpaid();
    }

    @Override
    public List<Invoice> getPatientInvoices(String patientId) {
        return billingManager.getByPatient(patientId);
    }

    @Override
    public String getDailyReport(LocalDate date) {
        return new DailyReport(appointmentManager, date).generate();
    }

    @Override
    public String getRevenueReport(LocalDate from, LocalDate to) {
        return new RevenueReport(billingManager, from, to).generate();
    }

    @Override
    public String getLowStockReport() {
        return new LowStockReport(pharmacyManager).generate();
    }

    @Override
    public int countPatients() {
        return patientManager.countPatients();
    }

    @Override
    public int countAppointmentsToday() {
        return appointmentManager.getByDate(LocalDate.now()).size();
    }

    @Override
    public int countWaiting() {
        return queueManager.countWaiting();
    }

    @Override
    public double getRevenueToday() {
        return billingManager.getRevenue(LocalDate.now(), LocalDate.now());
    }
}
