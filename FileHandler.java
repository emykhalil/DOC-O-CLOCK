import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {

    private final String medicationsFilePath;
    private final String prescriptionsFilePath;
    private final String prescriptionItemsFilePath;
    private final String patientsFilePath;
    private final String staffFilePath;
    private final String departmentsFilePath;
    private final String appointmentsFilePath;
    private final String consultationsFilePath;
    private final String invoicesFilePath;
    private final String invoiceItemsFilePath;
    private final String paymentsFilePath;

    private final Object lock = new Object();

    // Initializes the file paths used for reading and writing data
    public FileHandler() {
        this.medicationsFilePath = "data\\medications.csv";
        this.prescriptionsFilePath = "data\\prescriptions.csv";
        this.prescriptionItemsFilePath = "data\\prescription_items.csv";
        this.patientsFilePath = "data\\patients.csv";
        this.staffFilePath = "data\\staff.csv";
        this.departmentsFilePath = "data\\departments.csv";
        this.appointmentsFilePath = "data\\appointments.csv";
        this.consultationsFilePath = "data\\consultations.csv";
        this.invoicesFilePath = "data\\invoices.csv";
        this.invoiceItemsFilePath = "data\\invoice_items.csv";
        this.paymentsFilePath = "data\\payments.csv";
    }

    // saveData(): Takes a List of objects and saves their attributes into the matching CSV file
    public void saveData(List<Object> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        Object first = items.get(0);
        if (first instanceof Medication) {
            saveMedications((List<Medication>) (List<?>) items);
        } else if (first instanceof Prescription) {
            savePrescriptions((List<Prescription>) (List<?>) items);
        } else if (first instanceof PrescriptionItem) {
            savePrescriptionItems((List<PrescriptionItem>) (List<?>) items);
        } else if (first instanceof Patient) {
            savePatients((List<Patient>) (List<?>) items);
        } else if (first instanceof Staff) {
            saveStaff((List<Staff>) (List<?>) items);
        } else if (first instanceof Department) {
            saveDepartments((List<Department>) (List<?>) items);
        } else if (first instanceof Appointment) {
            saveAppointments((List<Appointment>) (List<?>) items);
        } else if (first instanceof Consultation) {
            saveConsultations((List<Consultation>) (List<?>) items);
        } else if (first instanceof Invoice) {
            saveInvoices((List<Invoice>) (List<?>) items);
        } else if (first instanceof InvoiceItem) {
            saveInvoiceItems((List<InvoiceItem>) (List<?>) items);
        } else if (first instanceof Payment) {
            savePayments((List<Payment>) (List<?>) items);
        } else {
            System.err.println("Cannot save this list type in saveData.");
        }
    }

    // loadData(): Reads data from a CSV file, converts fields, creates objects, and returns an ArrayList
    public List<Object> loadData(String filePath) {
        List<Object> result = new ArrayList<>();
        if (filePath == null || filePath.isBlank()) {
            return result;
        }
        if (filePath.equals(medicationsFilePath)) {
            result.addAll(loadMedications());
        } else if (filePath.equals(prescriptionsFilePath)) {
            result.addAll(loadPrescriptions());
        } else if (filePath.equals(prescriptionItemsFilePath)) {
            result.addAll(loadPrescriptionItems());
        } else if (filePath.equals(patientsFilePath)) {
            result.addAll(loadPatients());
        } else if (filePath.equals(staffFilePath)) {
            result.addAll(loadStaff());
        } else if (filePath.equals(departmentsFilePath)) {
            result.addAll(loadDepartments());
        } else if (filePath.equals(appointmentsFilePath)) {
            result.addAll(loadAppointments());
        } else if (filePath.equals(consultationsFilePath)) {
            result.addAll(loadConsultations());
        } else if (filePath.equals(invoicesFilePath)) {
            result.addAll(loadInvoices());
        } else if (filePath.equals(invoiceItemsFilePath)) {
            result.addAll(loadInvoiceItems());
        } else if (filePath.equals(paymentsFilePath)) {
            result.addAll(loadPayments());
        } else {
            System.err.println("Unknown CSV file path in loadData: " + filePath);
        }
        return result;
    }

    //now comes specific functions

    //  save medications.csv
    public void saveMedications(List<Medication> medications) {
        synchronized (lock) {
            Path path = Path.of(medicationsFilePath);
            try {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    writer.write("id,name,category,stock,reorderLevel,unitPrice");
                    writer.newLine();
                    if (medications != null) {
                        for (Medication med : medications) {
                            if (med != null) {
                                String row = escapeCsv(med.getId()) + ","
                                        + escapeCsv(med.getName()) + ","
                                        + escapeCsv(med.getCategory()) + ","
                                        + med.getStock() + ","
                                        + med.getReorderLevel() + ","
                                        + med.getUnitPrice();
                                writer.write(row);
                                writer.newLine();
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Error saving medications: " + e.getMessage());
            }
        }
    }

    // load  medications.csv
    public List<Medication> loadMedications() {
        List<Medication> medications = new ArrayList<>();
        synchronized (lock) {
            Path path = Path.of(medicationsFilePath);
            if (!Files.exists(path)) {
                System.out.println("No medications file found yet. Starting with an empty list.");
                return medications;
            }
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String header = reader.readLine();
                if (header == null) {
                    return medications;
                }
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    try {
                        List<String> fields = parseCsvLine(line);
                        if (fields.size() < 6) {
                            System.err.println("Skipping invalid medication row: " + line);
                            continue;
                        }
                        String id = fields.get(0).trim();
                        String name = fields.get(1);
                        String category = fields.get(2);
                        int stock = Integer.parseInt(fields.get(3).trim());
                        int reorderLevel = Integer.parseInt(fields.get(4).trim());
                        double unitPrice = Double.parseDouble(fields.get(5).trim());

                        medications.add(new Medication(id, name, category, stock, reorderLevel, unitPrice));
                    } catch (NumberFormatException e) {
                        System.err.println("Skipping medication row with invalid number: " + line);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading medications: " + e.getMessage());
            }
        }
        return medications;
    }

    // save prescriptions.csv (includes consultationId and keeps doctorId)
    public void savePrescriptions(List<Prescription> prescriptions) {
        synchronized (lock) {
            Path path = Path.of(prescriptionsFilePath);
            try {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    writer.write("prescriptionId,consultationId,patientId,doctorId,createdAt,status");
                    writer.newLine();
                    if (prescriptions != null) {
                        for (Prescription rx : prescriptions) {
                            if (rx != null) {
                                String createdAt = rx.getCreatedAt() == null ? "" : rx.getCreatedAt().toString();
                                String status = rx.getStatus() == null ? "" : rx.getStatus().name();
                                String row = escapeCsv(rx.getId()) + ","
                                        + escapeCsv(rx.getConsultationId()) + ","
                                        + escapeCsv(rx.getPatientId()) + ","
                                        + escapeCsv(rx.getDoctorId()) + ","
                                        + escapeCsv(createdAt) + ","
                                        + escapeCsv(status);
                                writer.write(row);
                                writer.newLine();
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Error saving prescriptions: " + e.getMessage());
            }
        }
    }

    // load prescriptions.csv (includes consultationId and keeps doctorId)
    public List<Prescription> loadPrescriptions() {
        List<Prescription> prescriptions = new ArrayList<>();
        synchronized (lock) {
            Path path = Path.of(prescriptionsFilePath);
            if (!Files.exists(path)) {
                System.out.println("No prescriptions file found yet. Starting with an empty list.");
                return prescriptions;
            }
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String header = reader.readLine();
                if (header == null) {
                    return prescriptions;
                }
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    try {
                        List<String> fields = parseCsvLine(line);
                        if (fields.size() < 6) {
                            System.err.println("Skipping invalid prescription row: " + line);
                            continue;
                        }
                        String prescriptionId = fields.get(0).trim();
                        String consultationId = fields.get(1).trim();
                        String patientId = fields.get(2).trim();
                        String doctorId = fields.get(3).trim();
                        LocalDateTime createdAt = fields.get(4).isBlank() ? null : LocalDateTime.parse(fields.get(4).trim());
                        PrescriptionStatus status = fields.get(5).isBlank()
                                ? PrescriptionStatus.PENDING
                                : PrescriptionStatus.valueOf(fields.get(5).trim());

                        prescriptions.add(new Prescription(prescriptionId, consultationId, patientId, doctorId, createdAt, status));
                    } catch (IllegalArgumentException e) {
                        System.err.println("Skipping invalid prescription row: " + line);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading prescriptions: " + e.getMessage());
            }
        }
        return prescriptions;
    }

    // save prescription_items.csv
    public void savePrescriptionItems(List<PrescriptionItem> items) {
        synchronized (lock) {
            Path path = Path.of(prescriptionItemsFilePath);
            try {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    writer.write("itemId,prescriptionId,medicationId,dosage,frequency,durationDays,instructions,quantity,dispensedQty");
                    writer.newLine();
                    if (items != null) {
                        for (PrescriptionItem item : items) {
                            if (item != null) {
                                String row = escapeCsv(item.getItemId()) + ","
                                        + escapeCsv(item.getPrescriptionId()) + ","
                                        + escapeCsv(item.getMedicationId()) + ","
                                        + escapeCsv(item.getDosage()) + ","
                                        + escapeCsv(item.getFrequency()) + ","
                                        + item.getDurationDays() + ","
                                        + escapeCsv(item.getInstructions()) + ","
                                        + item.getQuantity() + ","
                                        + item.getDispensedQty();
                                writer.write(row);
                                writer.newLine();
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Error saving prescription items: " + e.getMessage());
            }
        }
    }

    // load prescription_items.csv
    public List<PrescriptionItem> loadPrescriptionItems() {
        List<PrescriptionItem> items = new ArrayList<>();
        synchronized (lock) {
            Path path = Path.of(prescriptionItemsFilePath);
            if (!Files.exists(path)) {
                System.out.println("No prescription items file found yet. Starting with an empty list.");
                return items;
            }
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String header = reader.readLine();
                if (header == null) {
                    return items;
                }
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    try {
                        List<String> fields = parseCsvLine(line);
                        if (fields.size() < 9) {
                            System.err.println("Skipping invalid prescription item row: " + line);
                            continue;
                        }
                        String itemId = fields.get(0).trim();
                        String prescriptionId = fields.get(1).trim();
                        String medicationId = fields.get(2).trim();
                        String dosage = fields.get(3);
                        String frequency = fields.get(4);
                        int durationDays = Integer.parseInt(fields.get(5).trim());
                        String instructions = fields.get(6);
                        int quantity = Integer.parseInt(fields.get(7).trim());
                        int dispensedQty = Integer.parseInt(fields.get(8).trim());

                        items.add(new PrescriptionItem(
                                itemId, prescriptionId, medicationId, dosage,
                                frequency, durationDays, instructions, quantity, dispensedQty
                        ));
                    } catch (NumberFormatException e) {
                        System.err.println("Skipping prescription item row with invalid number: " + line);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading prescription items: " + e.getMessage());
            }
        }
        return items;
    }

    // save patients.csv
    public void savePatients(List<Patient> patients) {
        synchronized (lock) {
            Path path = Path.of(patientsFilePath);
            try {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    writer.write("patientId,fullName,phone,address,dateOfBirth,emergencyContact,status");
                    writer.newLine();
                    if (patients != null) {
                        for (Patient p : patients) {
                            if (p != null) {
                                String dob = p.getDateOfBirth() == null ? "" : p.getDateOfBirth().toString();
                                String row = escapeCsv(p.getPatientId()) + ","
                                        + escapeCsv(p.getFullName()) + ","
                                        + escapeCsv(p.getPhone()) + ","
                                        + escapeCsv(p.getAddress()) + ","
                                        + escapeCsv(dob) + ","
                                        + escapeCsv(p.getEmergencyContact()) + ","
                                        + escapeCsv(p.getStatus());
                                writer.write(row);
                                writer.newLine();
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Error saving patients: " + e.getMessage());
            }
        }
    }

    // load patients.csv
    public List<Patient> loadPatients() {
        List<Patient> patients = new ArrayList<>();
        synchronized (lock) {
            Path path = Path.of(patientsFilePath);
            if (!Files.exists(path)) {
                System.out.println("No patients file found yet. Starting with an empty list.");
                return patients;
            }
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String header = reader.readLine();
                if (header == null) {
                    return patients;
                }
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    try {
                        List<String> fields = parseCsvLine(line);
                        if (fields.size() < 7) {
                            System.err.println("Skipping invalid patient row: " + line);
                            continue;
                        }
                        String patientId = fields.get(0).trim();
                        String fullName = fields.get(1);
                        String phone = fields.get(2);
                        String address = fields.get(3);
                        LocalDate dateOfBirth = fields.get(4).isBlank() ? null : LocalDate.parse(fields.get(4).trim());
                        String emergencyContact = fields.get(5);
                        String status = fields.get(6).trim();

                        patients.add(new Patient(patientId, fullName, phone, address, dateOfBirth, emergencyContact, status));
                    } catch (IllegalArgumentException e) {
                        System.err.println("Skipping invalid patient row: " + line);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading patients: " + e.getMessage());
            }
        }
        return patients;
    }

    // save staff.csv 
    public void saveStaff(List<Staff> staffList) {
        synchronized (lock) {
            Path path = Path.of(staffFilePath);
            try {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    writer.write("id,role,fullName,username,passwordHash,active,departmentId,specialty,consultationFee,slotMinutes,workStart,workEnd");
                    writer.newLine();
                    if (staffList != null) {
                        for (Staff s : staffList) {
                            if (s != null) {
                                String row = escapeCsv(s.getId()) + ","
                                        + escapeCsv(s.getRole()) + ","
                                        + escapeCsv(s.getFullName()) + ","
                                        + escapeCsv(s.getUsername()) + ","
                                        + escapeCsv(s.getPasswordHash()) + ","
                                        + s.isActive() + ","
                                        + escapeCsv(s.getDepartmentId()) + ","
                                        + escapeCsv(s.getSpecialty()) + ","
                                        + s.getConsultationFee() + ","
                                        + s.getSlotMinutes() + ","
                                        + escapeCsv(s.getWorkStart()) + ","
                                        + escapeCsv(s.getWorkEnd());
                                writer.write(row);
                                writer.newLine();
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Error saving staff: " + e.getMessage());
            }
        }
    }

    // load staff.csv 
    public List<Staff> loadStaff() {
        List<Staff> staffList = new ArrayList<>();
        synchronized (lock) {
            Path path = Path.of(staffFilePath);
            if (!Files.exists(path)) {
                System.out.println("No staff file found yet. Starting with an empty list.");
                return staffList;
            }
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String header = reader.readLine();
                if (header == null) {
                    return staffList;
                }
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    try {
                        List<String> fields = parseCsvLine(line);
                        if (fields.size() < 12) {
                            System.err.println("Skipping invalid staff row: " + line);
                            continue;
                        }
                        String id = fields.get(0).trim();
                        String role = fields.get(1).trim();
                        String fullName = fields.get(2);
                        String username = fields.get(3).trim();
                        String passwordHash = fields.get(4);
                        boolean active = Boolean.parseBoolean(fields.get(5).trim());
                        String departmentId = fields.get(6).trim();
                        String specialty = fields.get(7);
                        double consultationFee = fields.get(8).isBlank() ? 0.0 : Double.parseDouble(fields.get(8).trim());
                        int slotMinutes = fields.get(9).isBlank() ? 0 : Integer.parseInt(fields.get(9).trim());
                        String workStart = fields.get(10).trim();
                        String workEnd = fields.get(11).trim();

                        staffList.add(new Staff(
                                id, role, fullName, username, passwordHash, active,
                                departmentId, specialty, consultationFee, slotMinutes, workStart, workEnd
                        ));
                    } catch (NumberFormatException e) {
                        System.err.println("Skipping staff row with invalid number: " + line);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading staff: " + e.getMessage());
            }
        }
        return staffList;
    }

    // save departments.csv
    public void saveDepartments(List<Department> departments) {
        synchronized (lock) {
            Path path = Path.of(departmentsFilePath);
            try {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    writer.write("departmentId,departmentName,description");
                    writer.newLine();
                    if (departments != null) {
                        for (Department dept : departments) {
                            if (dept != null) {
                                String row = escapeCsv(dept.getDepartmentId()) + ","
                                        + escapeCsv(dept.getDepartmentName()) + ","
                                        + escapeCsv(dept.getDescription());
                                writer.write(row);
                                writer.newLine();
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Error saving departments: " + e.getMessage());
            }
        }
    }

    // load  departments.csv
    public List<Department> loadDepartments() {
        List<Department> departments = new ArrayList<>();
        synchronized (lock) {
            Path path = Path.of(departmentsFilePath);
            if (!Files.exists(path)) {
                System.out.println("No departments file found yet. Starting with an empty list.");
                return departments;
            }
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String header = reader.readLine();
                if (header == null) {
                    return departments;
                }
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    List<String> fields = parseCsvLine(line);
                    if (fields.size() < 3) {
                        System.err.println("Skipping invalid department row: " + line);
                        continue;
                    }
                    String departmentId = fields.get(0).trim();
                    String departmentName = fields.get(1);
                    String description = fields.get(2);

                    departments.add(new Department(departmentId, departmentName, description));
                }
            } catch (IOException e) {
                System.err.println("Error loading departments: " + e.getMessage());
            }
        }
        return departments;
    }

    // save appointments.csv
    public void saveAppointments(List<Appointment> appointments) {
        synchronized (lock) {
            Path path = Path.of(appointmentsFilePath);
            try {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    writer.write("appointmentId,patientId,doctorId,departmentId,date,startTime,endTime,status");
                    writer.newLine();
                    if (appointments != null) {
                        for (Appointment appt : appointments) {
                            if (appt != null) {
                                String dateStr = appt.getDate() == null ? "" : appt.getDate().toString();
                                String startStr = appt.getStartTime() == null ? "" : appt.getStartTime().toString();
                                String endStr = appt.getEndTime() == null ? "" : appt.getEndTime().toString();
                                String statusStr = appt.getStatus() == null ? "" : appt.getStatus().name();
                                String row = escapeCsv(appt.getAppointmentId()) + ","
                                        + escapeCsv(appt.getPatientId()) + ","
                                        + escapeCsv(appt.getDoctorId()) + ","
                                        + escapeCsv(appt.getDepartmentId()) + ","
                                        + escapeCsv(dateStr) + ","
                                        + escapeCsv(startStr) + ","
                                        + escapeCsv(endStr) + ","
                                        + escapeCsv(statusStr);
                                writer.write(row);
                                writer.newLine();
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Error saving appointments: " + e.getMessage());
            }
        }
    }

    // load appointments.csv
    public List<Appointment> loadAppointments() {
        List<Appointment> appointments = new ArrayList<>();
        synchronized (lock) {
            Path path = Path.of(appointmentsFilePath);
            if (!Files.exists(path)) {
                System.out.println("No appointments file found yet. Starting with an empty list.");
                return appointments;
            }
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String header = reader.readLine();
                if (header == null) {
                    return appointments;
                }
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    try {
                        List<String> fields = parseCsvLine(line);
                        if (fields.size() < 8) {
                            System.err.println("Skipping invalid appointment row: " + line);
                            continue;
                        }
                        String appointmentId = fields.get(0).trim();
                        String patientId = fields.get(1).trim();
                        String doctorId = fields.get(2).trim();
                        String departmentId = fields.get(3).trim();
                        LocalDate date = fields.get(4).isBlank() ? null : LocalDate.parse(fields.get(4).trim());
                        LocalTime startTime = fields.get(5).isBlank() ? null : LocalTime.parse(fields.get(5).trim());
                        LocalTime endTime = fields.get(6).isBlank() ? null : LocalTime.parse(fields.get(6).trim());
                        AppointmentStatus status = fields.get(7).isBlank()
                                ? AppointmentStatus.BOOKED
                                : AppointmentStatus.valueOf(fields.get(7).trim());

                        appointments.add(new Appointment(
                                appointmentId, patientId, doctorId, departmentId, date, startTime, endTime, status
                        ));
                    } catch (IllegalArgumentException e) {
                        System.err.println("Skipping invalid appointment row: " + line);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading appointments: " + e.getMessage());
            }
        }
        return appointments;
    }

    // save consultations.csv 
    public void saveConsultations(List<Consultation> consultations) {
        synchronized (lock) {
            Path path = Path.of(consultationsFilePath);
            try {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    writer.write("id,appointmentId,patientId,doctorId,date,symptoms,diagnosis,notes,bloodPressure,heartRate,temperature,oxygen,tests,completed");
                    writer.newLine();
                    if (consultations != null) {
                        for (Consultation con : consultations) {
                            if (con != null) {
                                String dateStr = con.getDate() == null ? "" : con.getDate().toString();
                                String row = escapeCsv(con.getId()) + ","
                                        + escapeCsv(con.getAppointmentId()) + ","
                                        + escapeCsv(con.getPatientId()) + ","
                                        + escapeCsv(con.getDoctorId()) + ","
                                        + escapeCsv(dateStr) + ","
                                        + escapeCsv(con.getSymptoms()) + ","
                                        + escapeCsv(con.getDiagnosis()) + ","
                                        + escapeCsv(con.getNotes()) + ","
                                        + escapeCsv(con.getBloodPressure()) + ","
                                        + con.getHeartRate() + ","
                                        + con.getTemperature() + ","
                                        + con.getOxygen() + ","
                                        + escapeCsv(con.getTests()) + ","
                                        + con.isCompleted();
                                writer.write(row);
                                writer.newLine();
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Error saving consultations: " + e.getMessage());
            }
        }
    }

    // load consultations.csv 
    public List<Consultation> loadConsultations() {
        List<Consultation> consultations = new ArrayList<>();
        synchronized (lock) {
            Path path = Path.of(consultationsFilePath);
            if (!Files.exists(path)) {
                System.out.println("No consultations file found yet. Starting with an empty list.");
                return consultations;
            }
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String header = reader.readLine();
                if (header == null) {
                    return consultations;
                }
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    try {
                        List<String> fields = parseCsvLine(line);
                        if (fields.size() < 14) {
                            System.err.println("Skipping invalid consultation row: " + line);
                            continue;
                        }
                        String id = fields.get(0).trim();
                        String appointmentId = fields.get(1).trim();
                        String patientId = fields.get(2).trim();
                        String doctorId = fields.get(3).trim();
                        LocalDate date = fields.get(4).isBlank() ? null : LocalDate.parse(fields.get(4).trim());
                        String symptoms = fields.get(5);
                        String diagnosis = fields.get(6);
                        String notes = fields.get(7);
                        String bloodPressure = fields.get(8);
                        int heartRate = fields.get(9).isBlank() ? 0 : Integer.parseInt(fields.get(9).trim());
                        double temperature = fields.get(10).isBlank() ? 0.0 : Double.parseDouble(fields.get(10).trim());
                        int oxygen = fields.get(11).isBlank() ? 0 : Integer.parseInt(fields.get(11).trim());
                        String tests = fields.get(12);
                        boolean completed = Boolean.parseBoolean(fields.get(13).trim());

                        consultations.add(new Consultation(
                                id, appointmentId, patientId, doctorId, date,
                                symptoms, diagnosis, notes, bloodPressure,
                                heartRate, temperature, oxygen, tests, completed
                        ));
                    } catch (IllegalArgumentException e) {
                        System.err.println("Skipping invalid consultation row: " + line);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading consultations: " + e.getMessage());
            }
        }
        return consultations;
    }

    // save invoices.csv
    public void saveInvoices(List<Invoice> invoices) {
        synchronized (lock) {
            Path path = Path.of(invoicesFilePath);
            try {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    writer.write("invoiceId,patientId,appointmentId,createdDate,subtotal,discount,total,paidAmount,remainingBalance,status");
                    writer.newLine();
                    if (invoices != null) {
                        for (Invoice inv : invoices) {
                            if (inv != null) {
                                String dateStr = inv.getCreatedDate() == null ? "" : inv.getCreatedDate().toString();
                                String statusStr = inv.getStatus() == null ? "" : inv.getStatus().name();
                                String row = escapeCsv(inv.getInvoiceId()) + ","
                                        + escapeCsv(inv.getPatientId()) + ","
                                        + escapeCsv(inv.getAppointmentId()) + ","
                                        + escapeCsv(dateStr) + ","
                                        + inv.getSubtotal() + ","
                                        + inv.getDiscount() + ","
                                        + inv.getTotal() + ","
                                        + inv.getPaidAmount() + ","
                                        + inv.getRemainingBalance() + ","
                                        + escapeCsv(statusStr);
                                writer.write(row);
                                writer.newLine();
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Error saving invoices: " + e.getMessage());
            }
        }
    }

    // loadCertainData() for Invoice <- invoices.csv
    public List<Invoice> loadInvoices() {
        List<Invoice> invoices = new ArrayList<>();
        synchronized (lock) {
            Path path = Path.of(invoicesFilePath);
            if (!Files.exists(path)) {
                System.out.println("No invoices file found yet. Starting with an empty list.");
                return invoices;
            }
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String header = reader.readLine();
                if (header == null) {
                    return invoices;
                }
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    try {
                        List<String> fields = parseCsvLine(line);
                        if (fields.size() < 10) {
                            System.err.println("Skipping invalid invoice row: " + line);
                            continue;
                        }
                        String invoiceId = fields.get(0).trim();
                        String patientId = fields.get(1).trim();
                        String appointmentId = fields.get(2).trim();
                        LocalDate createdDate = fields.get(3).isBlank() ? null : LocalDate.parse(fields.get(3).trim());
                        double subtotal = Double.parseDouble(fields.get(4).trim());
                        double discount = Double.parseDouble(fields.get(5).trim());
                        double total = Double.parseDouble(fields.get(6).trim());
                        double paidAmount = Double.parseDouble(fields.get(7).trim());
                        double remainingBalance = Double.parseDouble(fields.get(8).trim());
                        InvoiceStatus status = fields.get(9).isBlank()
                                ? InvoiceStatus.UNPAID
                                : InvoiceStatus.valueOf(fields.get(9).trim());

                        invoices.add(new Invoice(
                                invoiceId, patientId, appointmentId, createdDate,
                                subtotal, discount, total, paidAmount, remainingBalance, status
                        ));
                    } catch (IllegalArgumentException e) {
                        System.err.println("Skipping invalid invoice row: " + line);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading invoices: " + e.getMessage());
            }
        }
        return invoices;
    }

    // save invoice_items.csv
    public void saveInvoiceItems(List<InvoiceItem> items) {
        synchronized (lock) {
            Path path = Path.of(invoiceItemsFilePath);
            try {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    writer.write("itemId,invoiceId,description,quantity,unitPrice,lineTotal");
                    writer.newLine();
                    if (items != null) {
                        for (InvoiceItem item : items) {
                            if (item != null) {
                                String row = escapeCsv(item.getItemId()) + ","
                                        + escapeCsv(item.getInvoiceId()) + ","
                                        + escapeCsv(item.getDescription()) + ","
                                        + item.getQuantity() + ","
                                        + item.getUnitPrice() + ","
                                        + item.getLineTotal();
                                writer.write(row);
                                writer.newLine();
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Error saving invoice items: " + e.getMessage());
            }
        }
    }

    // load invoice_items.csv
    public List<InvoiceItem> loadInvoiceItems() {
        List<InvoiceItem> items = new ArrayList<>();
        synchronized (lock) {
            Path path = Path.of(invoiceItemsFilePath);
            if (!Files.exists(path)) {
                System.out.println("No invoice items file found yet. Starting with an empty list.");
                return items;
            }
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String header = reader.readLine();
                if (header == null) {
                    return items;
                }
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    try {
                        List<String> fields = parseCsvLine(line);
                        if (fields.size() < 6) {
                            System.err.println("Skipping invalid invoice item row: " + line);
                            continue;
                        }
                        String itemId = fields.get(0).trim();
                        String invoiceId = fields.get(1).trim();
                        String description = fields.get(2);
                        int quantity = Integer.parseInt(fields.get(3).trim());
                        double unitPrice = Double.parseDouble(fields.get(4).trim());
                        double lineTotal = Double.parseDouble(fields.get(5).trim());

                        items.add(new InvoiceItem(itemId, invoiceId, description, quantity, unitPrice, lineTotal));
                    } catch (NumberFormatException e) {
                        System.err.println("Skipping invoice item row with invalid number: " + line);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading invoice items: " + e.getMessage());
            }
        }
        return items;
    }

    // save payments.csv
    public void savePayments(List<Payment> payments) {
        synchronized (lock) {
            Path path = Path.of(paymentsFilePath);
            try {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    writer.write("paymentId,invoiceId,amount,paymentMethod,paidAt");
                    writer.newLine();
                    if (payments != null) {
                        for (Payment p : payments) {
                            if (p != null) {
                                String paidAtStr = p.getPaidAt() == null ? "" : p.getPaidAt().toString();
                                String methodStr = p.getPaymentMethod() == null ? "" : p.getPaymentMethod().toString();
                                String row = escapeCsv(p.getPaymentId()) + ","
                                        + escapeCsv(p.getInvoiceId()) + ","
                                        + p.getAmount() + ","
                                        + escapeCsv(methodStr) + ","
                                        + escapeCsv(paidAtStr);
                                writer.write(row);
                                writer.newLine();
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Error saving payments: " + e.getMessage());
            }
        }
    }

    // load payments.csv
    public List<Payment> loadPayments() {
        List<Payment> payments = new ArrayList<>();
        synchronized (lock) {
            Path path = Path.of(paymentsFilePath);
            if (!Files.exists(path)) {
                System.out.println("No payments file found yet. Starting with an empty list.");
                return payments;
            }
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String header = reader.readLine();
                if (header == null) {
                    return payments;
                }
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) {
                        continue;
                    }
                    try {
                        List<String> fields = parseCsvLine(line);
                        if (fields.size() < 5) {
                            System.err.println("Skipping invalid payment row: " + line);
                            continue;
                        }
                        String paymentId = fields.get(0).trim();
                        String invoiceId = fields.get(1).trim();
                        double amount = Double.parseDouble(fields.get(2).trim());
                        String paymentMethod = fields.get(3).trim();
                        LocalDateTime paidAt = fields.get(4).isBlank() ? null : LocalDateTime.parse(fields.get(4).trim());

                        payments.add(new Payment(paymentId, invoiceId, amount, paymentMethod, paidAt));
                    } catch (IllegalArgumentException e) {
                        System.err.println("Skipping invalid payment row: " + line);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error loading payments: " + e.getMessage());
            }
        }
        return payments;
    }

    //helper fncs

    // escapeCsv(): Formats a String value with quotation marks and escapes internal quotes
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    // parseCsvLine(): Splits a CSV row into fields while keeping commas inside quotes intact
    private List<String> parseCsvLine(String row) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < row.length(); i++) {
            char c = row.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < row.length() && row.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }
        fields.add(current.toString());
        return fields;
    }
}