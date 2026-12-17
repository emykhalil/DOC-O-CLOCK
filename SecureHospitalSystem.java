package finalproject.backend;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 *
 * @author belal khaled
 */
public class SecureHospitalSystem implements HospitalService {

    private final HospitalService realSystem;

    public SecureHospitalSystem(HospitalService realSystem) {
        this.realSystem = realSystem;
    }

    private void requireLogin() throws UnauthorizedException {
        if (realSystem.getCurrentUser() == null) {
            throw new UnauthorizedException("Please log in first");
        }
    }

    private void require(Permission p) throws UnauthorizedException {
        requireLogin();
        if (!realSystem.getCurrentUser().hasPermission(p)) {
            throw new UnauthorizedException("You don't have permission to do this");
        }
    }

    private void requireAny(Permission a, Permission b) throws UnauthorizedException {
        requireLogin();
        if (!realSystem.getCurrentUser().hasPermission(a) && !realSystem.getCurrentUser().hasPermission(b)) {
            throw new UnauthorizedException("You don't have permission to do this");
        }
    }

    @Override
    public Staff login(String username, String password) {
        return realSystem.login(username, password);
    }

    @Override
    public void logout() {
        realSystem.logout();
    }

    @Override
    public Staff getCurrentUser() {
        return realSystem.getCurrentUser();
    }

    @Override
    public String registerPatient(String fullName, String phone, String address, LocalDate dob, String emergencyContact) throws UnauthorizedException {
        require(Permission.MANAGE_APPOINTMENTS);
        return realSystem.registerPatient(fullName, phone, address, dob, emergencyContact);
    }

    @Override
    public String updatePatient(String id, String fullName, String phone, String address, String emergencyContact) throws UnauthorizedException {
        require(Permission.MANAGE_APPOINTMENTS);
        return realSystem.updatePatient(id, fullName, phone, address, emergencyContact);
    }

    @Override
    public String deactivatePatient(String id) throws UnauthorizedException {
        require(Permission.MANAGE_APPOINTMENTS);
        return realSystem.deactivatePatient(id);
    }

    @Override
    public List<Patient> searchPatientsById(String text) throws UnauthorizedException {
        requireLogin();
        return realSystem.searchPatientsById(text);
    }

    @Override
    public List<Patient> searchPatientsByName(String text) throws UnauthorizedException {
        requireLogin();
        return realSystem.searchPatientsByName(text);
    }

    @Override
    public List<Patient> searchPatientsByPhone(String text) throws UnauthorizedException {
        requireLogin();
        return realSystem.searchPatientsByPhone(text);
    }

    @Override
    public Patient getPatient(String id) throws UnauthorizedException {
        requireLogin();
        return realSystem.getPatient(id);
    }

    @Override
    public String addStaff(Role role, String fullName, String username, String password) throws UnauthorizedException {
        require(Permission.MANAGE_USERS);
        return realSystem.addStaff(role, fullName, username, password);
    }

    @Override
    public String addDoctor(String fullName, String username, String password, String specialty, double fee, int slotMinutes, String departmentId, LocalTime workStart, LocalTime workEnd) throws UnauthorizedException {
        require(Permission.MANAGE_USERS);
        return realSystem.addDoctor(fullName, username, password, specialty, fee, slotMinutes, departmentId, workStart, workEnd);
    }

    @Override
    public String updateDoctor(String id, String specialty, double fee, int slotMinutes, LocalTime workStart, LocalTime workEnd) throws UnauthorizedException {
        require(Permission.MANAGE_USERS);
        return realSystem.updateDoctor(id, specialty, fee, slotMinutes, workStart, workEnd);
    }

    @Override
    public String deactivateStaff(String id) throws UnauthorizedException {
        require(Permission.MANAGE_USERS);
        return realSystem.deactivateStaff(id);
    }

    @Override
    public List<Staff> getAllStaff() throws UnauthorizedException {
        require(Permission.MANAGE_USERS);
        return realSystem.getAllStaff();
    }

    @Override
    public List<Doctor> getDoctors() throws UnauthorizedException {
        requireLogin();
        return realSystem.getDoctors();
    }

    @Override
    public String addDepartment(String name, String description) throws UnauthorizedException {
        require(Permission.MANAGE_USERS);
        return realSystem.addDepartment(name, description);
    }

    @Override
    public List<Department> getDepartments() throws UnauthorizedException {
        requireLogin();
        return realSystem.getDepartments();
    }

    @Override
    public String bookAppointment(String patientId, String doctorId, LocalDate date, LocalTime time) throws UnauthorizedException {
        require(Permission.MANAGE_APPOINTMENTS);
        return realSystem.bookAppointment(patientId, doctorId, date, time);
    }

    @Override
    public String rescheduleAppointment(String id, LocalDate date, LocalTime time) throws UnauthorizedException {
        require(Permission.MANAGE_APPOINTMENTS);
        return realSystem.rescheduleAppointment(id, date, time);
    }

    @Override
    public String cancelAppointment(String id) throws UnauthorizedException {
        require(Permission.MANAGE_APPOINTMENTS);
        return realSystem.cancelAppointment(id);
    }

    @Override
    public List<LocalTime> getAvailableSlots(String doctorId, LocalDate date) throws UnauthorizedException {
        require(Permission.MANAGE_APPOINTMENTS);
        return realSystem.getAvailableSlots(doctorId, date);
    }

    @Override
    public List<Appointment> getDoctorSchedule(String doctorId, LocalDate date) throws UnauthorizedException {
        requireLogin();
        return realSystem.getDoctorSchedule(doctorId, date);
    }

    @Override
    public String checkIn(String appointmentId, Priority priority) throws UnauthorizedException {
        require(Permission.MANAGE_APPOINTMENTS);
        return realSystem.checkIn(appointmentId, priority);
    }

    @Override
    public QueueEntry callNext(String doctorId) throws UnauthorizedException {
        require(Permission.CONSULT);
        return realSystem.callNext(doctorId);
    }

    @Override
    public String markNoResponse(String token) throws UnauthorizedException {
        require(Permission.MANAGE_APPOINTMENTS);
        return realSystem.markNoResponse(token);
    }

    @Override
    public String markDone(String token) throws UnauthorizedException {
        require(Permission.CONSULT);
        return realSystem.markDone(token);
    }

    @Override
    public List<QueueEntry> getWaiting(String doctorId) throws UnauthorizedException {
        requireLogin();
        return realSystem.getWaiting(doctorId);
    }

    @Override
    public String startConsultation(String appointmentId) throws UnauthorizedException {
        require(Permission.CONSULT);
        return realSystem.startConsultation(appointmentId);
    }

    @Override
    public String saveConsultation(String id, String symptoms, String diagnosis, String notes, VitalSigns vitals) throws UnauthorizedException {
        require(Permission.CONSULT);
        return realSystem.saveConsultation(id, symptoms, diagnosis, notes, vitals);
    }

    @Override
    public String requestTest(String consultationId, String testName) throws UnauthorizedException {
        require(Permission.CONSULT);
        return realSystem.requestTest(consultationId, testName);
    }

    @Override
    public String completeConsultation(String id) throws UnauthorizedException {
        require(Permission.CONSULT);
        return realSystem.completeConsultation(id);
    }

    @Override
    public List<Consultation> getPatientHistory(String patientId) throws UnauthorizedException {
        require(Permission.CONSULT);
        return realSystem.getPatientHistory(patientId);
    }

    @Override
    public String addPrescription(String consultationId, List<PrescriptionItem> items) throws UnauthorizedException {
        require(Permission.CONSULT);
        return realSystem.addPrescription(consultationId, items);
    }

    @Override
    public List<Prescription> getPendingPrescriptions() throws UnauthorizedException {
        require(Permission.DISPENSE);
        return realSystem.getPendingPrescriptions();
    }

    @Override
    public String dispense(String prescriptionId, String medicationId, int quantity) throws UnauthorizedException {
        require(Permission.DISPENSE);
        return realSystem.dispense(prescriptionId, medicationId, quantity);
    }

    @Override
    public String rejectPrescription(String id) throws UnauthorizedException {
        require(Permission.DISPENSE);
        return realSystem.rejectPrescription(id);
    }

    @Override
    public String addMedication(String name, String category, int stock, int reorderLevel, double unitPrice) throws UnauthorizedException {
        require(Permission.DISPENSE);
        return realSystem.addMedication(name, category, stock, reorderLevel, unitPrice);
    }

    @Override
    public String addStock(String medicationId, int quantity) throws UnauthorizedException {
        require(Permission.DISPENSE);
        return realSystem.addStock(medicationId, quantity);
    }

    @Override
    public List<Medication> getMedications() throws UnauthorizedException {
        requireLogin();
        return realSystem.getMedications();
    }

    @Override
    public String createInvoice(String appointmentId, DiscountStrategy discount) throws UnauthorizedException {
        require(Permission.BILLING);
        return realSystem.createInvoice(appointmentId, discount);
    }

    @Override
    public String recordPayment(String invoiceId, double amount, PaymentMethod method) throws UnauthorizedException {
        require(Permission.BILLING);
        return realSystem.recordPayment(invoiceId, amount, method);
    }

    @Override
    public List<Invoice> getUnpaidInvoices() throws UnauthorizedException {
        require(Permission.BILLING);
        return realSystem.getUnpaidInvoices();
    }

    @Override
    public List<Invoice> getPatientInvoices(String patientId) throws UnauthorizedException {
        require(Permission.BILLING);
        return realSystem.getPatientInvoices(patientId);
    }

    @Override
    public String getDailyReport(LocalDate date) throws UnauthorizedException {
        require(Permission.VIEW_REPORTS);
        return realSystem.getDailyReport(date);
    }

    @Override
    public String getRevenueReport(LocalDate from, LocalDate to) throws UnauthorizedException {
        require(Permission.VIEW_REPORTS);
        return realSystem.getRevenueReport(from, to);
    }

    @Override
    public String getLowStockReport() throws UnauthorizedException {
        requireAny(Permission.DISPENSE, Permission.VIEW_REPORTS);
        return realSystem.getLowStockReport();
    }

    @Override
    public int countPatients() throws UnauthorizedException {
        requireLogin();
        return realSystem.countPatients();
    }

    @Override
    public int countAppointmentsToday() throws UnauthorizedException {
        requireLogin();
        return realSystem.countAppointmentsToday();
    }

    @Override
    public int countWaiting() throws UnauthorizedException {
        requireLogin();
        return realSystem.countWaiting();
    }

    @Override
    public double getRevenueToday() throws UnauthorizedException {
        requireLogin();
        return realSystem.getRevenueToday();
    }
}