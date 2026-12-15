package finalproject.filehandling;
import finalproject.backend.*;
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
    private final String queueFilePath;
    private final StaffFactory factory;

    // Initializes the file paths used for reading and writing data
    public FileHandler(StaffFactory factory) {
        this.factory = factory;
        this.medicationsFilePath = "data/medications.csv";
        this.prescriptionsFilePath = "data/prescriptions.csv";
        this.prescriptionItemsFilePath = "data/prescription_items.csv";
        this.patientsFilePath = "data/patients.csv";
        this.staffFilePath = "data/staff.csv";
        this.departmentsFilePath = "data/departments.csv";
        this.appointmentsFilePath = "data/appointments.csv";
        this.consultationsFilePath = "data/consultations.csv";
        this.invoicesFilePath = "data/invoices.csv";
        this.invoiceItemsFilePath = "data/invoice_items.csv";
        this.paymentsFilePath = "data/payments.csv";
        this.queueFilePath = "data/queue.csv";
    }

    //  save medications.csv
    public boolean saveMedications(List<Medication> medications) {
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
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not save medications. Please try again.");
            return false;
        }
    }

    // load  medications.csv
    public List<Medication> loadMedications() {
        List<Medication> medications = new ArrayList<>();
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
                        System.out.println("Skipping invalid medication row: ");
                        continue;
                    }
                    String id = fields.get(0).trim();
                    String name = fields.get(1);
                    String category = fields.get(2);
                    int stock = Integer.parseInt(fields.get(3).trim());
                    int reorderLevel = Integer.parseInt(fields.get(4).trim());
                    double unitPrice = Double.parseDouble(fields.get(5).trim());

                    medications.add(new Medication(id, name, category, stock, reorderLevel, unitPrice));
                } catch (RuntimeException e) {
                    System.out.println("Skipping medication row with invalid number: ");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load medications. Returning an empty list.");
            return medications;
        }
        return medications;
    }

    // save prescriptions.csv 
    public boolean savePrescriptions(List<Prescription> prescriptions) {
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
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not save prescriptions. Please try again.");
            return false;
        }
    }

    // load prescriptions.csv 
    public List<Prescription> loadPrescriptions() {
        List<Prescription> prescriptions = new ArrayList<>();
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
                        System.out.println("Skipping invalid prescription row: ");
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
                } catch (RuntimeException e) {
                    System.out.println("Skipping invalid prescription row: ");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load prescriptions. Returning an empty list.");
            return prescriptions;
        }
        return prescriptions;
    } 

    // save prescription_items.csv
    public boolean savePrescriptionItems(List<PrescriptionItem> items) {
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
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not save prescription items. Please try again.");
            return false;
        }
    }

    // load prescription_items.csv
    public List<PrescriptionItem> loadPrescriptionItems() {
        List<PrescriptionItem> items = new ArrayList<>();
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
                        System.out.println("Skipping invalid prescription item row: ");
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
                } catch (RuntimeException e) {
                    System.out.println("Skipping prescription item row with invalid number: ");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load prescription items. Returning an empty list.");
            return items;
        }
        return items;
    }

    // save patients.csv
    public boolean savePatients(List<Patient> patients) {
       Path path = Path.of(patientsFilePath);
       try {
           if (path.getParent() != null) {
               Files.createDirectories(path.getParent());
          }
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                writer.write("patientId,fullName,phone,address,dateOfBirth,status,emergencyContact");
                writer.newLine();

                if (patients != null) {
                    for (Patient p : patients) {
                        if (p != null) {
                            String dob = p.getDateOfBirth() == null ? "" : p.getDateOfBirth().toString();

                            String row = escapeCsv(p.getId()) + ","
                                    + escapeCsv(p.getFullName()) + ","
                                    + escapeCsv(p.getPhone()) + ","
                                    + escapeCsv(p.getAddress()) + ","
                                    + escapeCsv(dob) + ","
                                    + escapeCsv(p.getStatus()) + ","
                                    + escapeCsv(p.getEmergencyContact());

                            writer.write(row);
                            writer.newLine();
                        }
                    }
              }   
           }   
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not save patients. Please try again.");
            return false;
       }
    }

        // load patients.csv
    public List<Patient> loadPatients() {
        List<Patient> patients = new ArrayList<>();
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
                        System.out.println("Skipping invalid patient row: ");
                        continue;
                    }

                    String patientId = fields.get(0).trim();
                    String fullName = fields.get(1);
                    String phone = fields.get(2);
                    String address = fields.get(3);
                    LocalDate dateOfBirth = fields.get(4).isBlank()
                        ? null : LocalDate.parse(fields.get(4).trim());
                    String status = fields.get(5).trim();
                    String emergencyContact = fields.get(6).trim();

                   patients.add(new Patient(
                            patientId,
                            fullName,
                            phone,
                            address,
                            dateOfBirth,
                            status,
                            emergencyContact
                    ));

                } catch (RuntimeException e) {
                   System.out.println("Skipping invalid patient row: ");
                }
            }

        } catch (IOException e) {
            System.out.println("Could not load patients. Returning an empty list.");
            return patients;
        }

        return patients;
    }

    // save staff.csv 
    public boolean saveStaff(List<Staff> staffList) {
        Path path = Path.of(staffFilePath);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                writer.write("id,role,fullName,username,password,active,departmentId,specialty,consultationFee,slotMinutes,workStart,workEnd");
                writer.newLine();
                if (staffList != null) {
                    for (Staff s : staffList) {
                        if (s != null) {
                            String departmentId = "";
                            String specialty = "";
                            String consultationFee = "";
                            String slotMinutes = "";
                            String workStart = "";
                            String workEnd = "";

                            if (s instanceof Doctor) {
                                Doctor doctor = (Doctor) s;
                                departmentId = doctor.getDepartmentId();
                                specialty = doctor.getSpecialty();
                                consultationFee = String.valueOf(doctor.getConsultationFee());
                                slotMinutes = String.valueOf(doctor.getSlotMinutes());
                                workStart = doctor.getWorkStart() == null
                                ? "" : doctor.getWorkStart().toString();
                                workEnd = doctor.getWorkEnd() == null
                                ? "" : doctor.getWorkEnd().toString();
                            }

                            String row = escapeCsv(s.getId()) + ","
                                    + escapeCsv(s.getRole().name()) + ","
                                    + escapeCsv(s.getFullName()) + ","
                                    + escapeCsv(s.getUsername()) + ","
                                    + escapeCsv(s.getPassword()) + ","
                                    + s.isActive() + ","
                                    + escapeCsv(departmentId) + ","
                                    + escapeCsv(specialty) + ","
                                    + consultationFee + ","
                                    + slotMinutes + ","
                                    + escapeCsv(workStart) + ","
                                    + escapeCsv(workEnd);
                            writer.write(row);
                            writer.newLine();
                        }
                    }
                }
            }
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not save staff. Please try again.");
            return false;
        }
    }

    // load staff.csv 
    public List<Staff> loadStaff() {
        List<Staff> staffList = new ArrayList<>();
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
                        System.out.println("Skipping invalid staff row: ");
                        continue;
                    }

                    String id = fields.get(0).trim();
                    Role role = Role.valueOf(fields.get(1).trim());
                    String fullName = fields.get(2);
                    String username = fields.get(3).trim();
                    String password = fields.get(4);
                    boolean active = parseBoolean(fields.get(5));
                    String departmentId = fields.get(6).trim();
                    String specialty = fields.get(7);
                    double consultationFee = fields.get(8).isBlank()
                            ? 0.0 : Double.parseDouble(fields.get(8).trim());
                    int slotMinutes = fields.get(9).isBlank()
                            ? 0 : Integer.parseInt(fields.get(9).trim());
                    LocalTime workStart = fields.get(10).isBlank()
                    ? null : LocalTime.parse(fields.get(10).trim());
                    LocalTime workEnd = fields.get(11).isBlank()
                    ? null : LocalTime.parse(fields.get(11).trim());

                    Staff staff = factory.createStaff(
                            role, id, fullName, username, password, active
                    );

                    if (staff instanceof Doctor) {
                        Doctor doctor = (Doctor) staff;
                        doctor.setDepartmentId(departmentId);
                        doctor.setSpecialty(specialty);
                        doctor.setConsultationFee(consultationFee);
                        doctor.setSlotMinutes(slotMinutes);
                        doctor.setWorkStart(workStart);
                        doctor.setWorkEnd(workEnd);
                    }

                    staffList.add(staff);
                } catch (RuntimeException e) {
                    System.out.println("Skipping invalid staff row: ");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load staff. Returning an empty list.");
            return staffList;
        }

        return staffList;
    } 

    // save departments.csv
    public boolean saveDepartments(List<Department> departments) {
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
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not save departments. Please try again.");
            return false;
        }
    }

    // load  departments.csv
    public List<Department> loadDepartments() {
        List<Department> departments = new ArrayList<>();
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
                try {
                    List<String> fields = parseCsvLine(line);
                    if (fields.size() < 3) {
                        System.out.println("Skipping invalid department row.");
                        continue;
                    }
                    String departmentId = fields.get(0).trim();
                    String departmentName = fields.get(1);
                    String description = fields.get(2);

                    departments.add(new Department(departmentId, departmentName, description));
                } catch (RuntimeException e) {
                    System.out.println("Skipping department row with invalid data.");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load departments. Returning an empty list.");
            return departments;
        }
        return departments;
    }

    // save appointments.csv
    public boolean saveAppointments(List<Appointment> appointments) {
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
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not save appointments. Please try again.");
            return false;
        }
    }

    // load appointments.csv
    public List<Appointment> loadAppointments() {
        List<Appointment> appointments = new ArrayList<>();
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
                        System.out.println("Skipping invalid appointment row: ");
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
                } catch (RuntimeException e) {
                    System.out.println("Skipping invalid appointment row: ");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load appointments. Returning an empty list.");
            return appointments;
        }
        return appointments;
    }

    // save consultations.csv 
    public boolean saveConsultations(List<Consultation> consultations) {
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
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not save consultations. Please try again.");
            return false;
        }
    }

    // load consultations.csv 
    public List<Consultation> loadConsultations() {
        List<Consultation> consultations = new ArrayList<>();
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
                        System.out.println("Skipping invalid consultation row: ");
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
                    boolean completed = parseBoolean(fields.get(13));

                    consultations.add(new Consultation(
                            id, appointmentId, patientId, doctorId, date,
                            symptoms, diagnosis, notes, bloodPressure,
                            heartRate, temperature, oxygen, tests, completed
                    ));
                } catch (RuntimeException e) {
                    System.out.println("Skipping invalid consultation row: ");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load consultations. Returning an empty list.");
            return consultations;
        }
        return consultations;
    }

    // save invoices.csv
    public boolean saveInvoices(List<Invoice> invoices) {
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
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not save invoices. Please try again.");
            return false;
        }
    }

    // loadCertainData() for Invoice <- invoices.csv
    public List<Invoice> loadInvoices() {
        List<Invoice> invoices = new ArrayList<>();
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
                        System.out.println("Skipping invalid invoice row: ");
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
                } catch (RuntimeException e) {
                    System.out.println("Skipping invalid invoice row: ");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load invoices. Returning an empty list.");
            return invoices;
        }
        return invoices;
    }

    // save invoice_items.csv
    public boolean saveInvoiceItems(List<InvoiceItem> items) {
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
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not save invoice items. Please try again.");
            return false;
        }
    }

    // load invoice_items.csv
    public List<InvoiceItem> loadInvoiceItems() {
        List<InvoiceItem> items = new ArrayList<>();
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
                        System.out.println("Skipping invalid invoice item row: ");
                        continue;
                    }
                    String itemId = fields.get(0).trim();
                    String invoiceId = fields.get(1).trim();
                    String description = fields.get(2);
                    int quantity = Integer.parseInt(fields.get(3).trim());
                    double unitPrice = Double.parseDouble(fields.get(4).trim());
                    double lineTotal = Double.parseDouble(fields.get(5).trim());

                    items.add(new InvoiceItem(itemId, invoiceId, description, quantity, unitPrice, lineTotal));
                } catch (RuntimeException e) {
                    System.out.println("Skipping invoice item row with invalid number: ");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load invoice items. Returning an empty list.");
            return items;
        }
        return items;
    }

    // save payments.csv
    public boolean savePayments(List<Payment> payments) {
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
                            String methodStr = p.getPaymentMethod() == null ? "" : p.getPaymentMethod().name();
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
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not save payments. Please try again.");
            return false;
        }
    }

    // load payments.csv
    public List<Payment> loadPayments() {
        List<Payment> payments = new ArrayList<>();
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
                        System.out.println("Skipping invalid payment row: ");
                        continue;
                    }
                    String paymentId = fields.get(0).trim();
                    String invoiceId = fields.get(1).trim();
                    double amount = Double.parseDouble(fields.get(2).trim());
                    PaymentMethod paymentMethod = PaymentMethod.valueOf(fields.get(3).trim());
                    LocalDateTime paidAt = fields.get(4).isBlank() ? null : LocalDateTime.parse(fields.get(4).trim());

                    payments.add(new Payment(paymentId, invoiceId, amount, paymentMethod, paidAt));
                } catch (RuntimeException e) {
                    System.out.println("Skipping invalid payment row: ");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load payments. Returning an empty list.");
            return payments;
        }
        return payments;
    }

    // save queue.csv
    public boolean saveQueueEntries(List<QueueEntry> entries) {
        Path path = Path.of(queueFilePath);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                writer.write("token,appointmentId,doctorId,checkInTime,priority,status");
                writer.newLine();
                if (entries != null) {
                    for (QueueEntry entry : entries) {
                        if (entry != null) {
                            String checkInTime = entry.getCheckInTime() == null ? "" : entry.getCheckInTime().toString();
                            String priority = entry.getPriority() == null ? "" : entry.getPriority().name();
                            String status = entry.getStatus() == null ? "" : entry.getStatus().name();
                            String row = escapeCsv(entry.getToken()) + ","
                                    + escapeCsv(entry.getAppointmentId()) + ","
                                    + escapeCsv(entry.getDoctorId()) + ","
                                    + escapeCsv(checkInTime) + ","
                                    + escapeCsv(priority) + ","
                                    + escapeCsv(status);
                            writer.write(row);
                            writer.newLine();
                        }
                    }
                }
            }
            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not save the queue. Please try again.");
            return false;
        }
    }

    // load queue.csv
    public List<QueueEntry> loadQueueEntries() {
        List<QueueEntry> entries = new ArrayList<>();
        Path path = Path.of(queueFilePath);
        if (!Files.exists(path)) {
            System.out.println("No queue file found yet. Starting with an empty list.");
            return entries;
        }
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                return entries;
            }
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    List<String> fields = parseCsvLine(line);
                    if (fields.size() < 6) {
                        System.out.println("Skipping invalid queue row: ");
                        continue;
                    }
                    String token = fields.get(0).trim();
                    String appointmentId = fields.get(1).trim();
                    String doctorId = fields.get(2).trim();
                    LocalDateTime checkInTime = fields.get(3).isBlank() ? null : LocalDateTime.parse(fields.get(3).trim());
                    Priority priority = fields.get(4).isBlank()
                            ? Priority.NORMAL
                            : Priority.valueOf(fields.get(4).trim());
                    QueueStatus status = fields.get(5).isBlank()
                            ? QueueStatus.WAITING
                            : QueueStatus.valueOf(fields.get(5).trim());

                    entries.add(new QueueEntry(token, appointmentId, doctorId, checkInTime, priority, status));
                } catch (RuntimeException e) {
                    System.out.println("Skipping invalid queue row: ");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load the queue. Returning an empty list.");
            return entries;
        }
        return entries;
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

    // Converts a CSV value to boolean without throwing on invalid values
    private boolean parseBoolean(String value) {
        if (value == null) {
            return false;
        }
        String cleaned = value.trim();

        if (cleaned.equalsIgnoreCase("true")) {
            return true;
        }
        return false;
    }
}