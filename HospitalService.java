package finalproject.backend;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface HospitalService {

    Staff login(String username, String password);

    void logout();

    Staff getCurrentUser();

    String registerPatient(String fullName, String phone, String address, LocalDate dob, String emergencyContact) throws UnauthorizedException;

    String updatePatient(String id, String fullName, String phone, String address, String emergencyContact) throws UnauthorizedException;

    String deactivatePatient(String id) throws UnauthorizedException;

    List<Patient> searchPatientsById(String text) throws UnauthorizedException;

    List<Patient> searchPatientsByName(String text) throws UnauthorizedException;

    List<Patient> searchPatientsByPhone(String text) throws UnauthorizedException;

    Patient getPatient(String id) throws UnauthorizedException;

    String addStaff(Role role, String fullName, String username, String password) throws UnauthorizedException;

    String addDoctor(String fullName, String username, String password, String specialty, double fee, int slotMinutes, String departmentId, LocalTime workStart, LocalTime workEnd) throws UnauthorizedException;

    String updateDoctor(String id, String specialty, double fee, int slotMinutes, LocalTime workStart, LocalTime workEnd) throws UnauthorizedException;

    String deactivateStaff(String id) throws UnauthorizedException;

    List<Staff> getAllStaff() throws UnauthorizedException;

    List<Doctor> getDoctors() throws UnauthorizedException;

    String addDepartment(String name, String description) throws UnauthorizedException;

    List<Department> getDepartments() throws UnauthorizedException;

    String bookAppointment(String patientId, String doctorId, LocalDate date, LocalTime time) throws UnauthorizedException;

    String rescheduleAppointment(String id, LocalDate date, LocalTime time) throws UnauthorizedException;

    String cancelAppointment(String id) throws UnauthorizedException;

    List<LocalTime> getAvailableSlots(String doctorId, LocalDate date) throws UnauthorizedException;

    List<Appointment> getDoctorSchedule(String doctorId, LocalDate date) throws UnauthorizedException;

    String checkIn(String appointmentId, Priority priority) throws UnauthorizedException;

    QueueEntry callNext(String doctorId) throws UnauthorizedException;

    String markNoResponse(String token) throws UnauthorizedException;

    String markDone(String token) throws UnauthorizedException;

    List<QueueEntry> getWaiting(String doctorId) throws UnauthorizedException;

    String startConsultation(String appointmentId) throws UnauthorizedException;

    String saveConsultation(String id, String symptoms, String diagnosis, String notes, VitalSigns vitals) throws UnauthorizedException;

    String requestTest(String consultationId, String testName) throws UnauthorizedException;

    String completeConsultation(String id) throws UnauthorizedException;

    List<Consultation> getPatientHistory(String patientId) throws UnauthorizedException;

    String addPrescription(String consultationId, List<PrescriptionItem> items) throws UnauthorizedException;

    List<Prescription> getPendingPrescriptions() throws UnauthorizedException;

    String dispense(String prescriptionId, String medicationId, int quantity) throws UnauthorizedException;

    String rejectPrescription(String id) throws UnauthorizedException;

    String addMedication(String name, String category, int stock, int reorderLevel, double unitPrice) throws UnauthorizedException;

    String addStock(String medicationId, int quantity) throws UnauthorizedException;

    List<Medication> getMedications() throws UnauthorizedException;

    String createInvoice(String appointmentId, DiscountStrategy discount) throws UnauthorizedException;

    String recordPayment(String invoiceId, double amount, PaymentMethod method) throws UnauthorizedException;

    List<Invoice> getUnpaidInvoices() throws UnauthorizedException;

    List<Invoice> getPatientInvoices(String patientId) throws UnauthorizedException;

    String getDailyReport(LocalDate date) throws UnauthorizedException;

    String getRevenueReport(LocalDate from, LocalDate to) throws UnauthorizedException;

    String getLowStockReport() throws UnauthorizedException;

    int countPatients() throws UnauthorizedException;

    int countAppointmentsToday() throws UnauthorizedException;

    int countWaiting() throws UnauthorizedException;

    double getRevenueToday() throws UnauthorizedException;
}