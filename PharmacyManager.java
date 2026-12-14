import finalproject.filehandling.FileHandler; 
package finalproject.backend;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class PharmacyManager {

    private final List<Medication> medications = new ArrayList<>();
    private final List<Prescription> prescriptions = new ArrayList<>();
    // Items whose prescription was not loaded; kept so that saving does not erase them
    private final List<PrescriptionItem> unmatchedItems = new ArrayList<>();
    private final FileHandler fileHandler;
    private final ConsultationManager consultationManager;

    public PharmacyManager(FileHandler fileHandler, ConsultationManager consultationManager) {
        this.fileHandler = fileHandler;
        this.consultationManager = consultationManager;
    }

    public void loadFromFile() {
        medications.clear();
        medications.addAll(fileHandler.loadMedications());
        prescriptions.clear();
        prescriptions.addAll(fileHandler.loadPrescriptions());
        unmatchedItems.clear();
        for (PrescriptionItem item : fileHandler.loadPrescriptionItems()) {
            Prescription prescription = findPrescription(item.getPrescriptionId());
            if (prescription == null) {
                unmatchedItems.add(item);
            } else {
                prescription.addItem(item);
            }
        }
    }

    public String addMedication(String name, String category, int stock, int reorderLevel, double unitPrice) {
        if (name == null || name.isBlank() || category == null || category.isBlank()) {
            return "Name and category are required.";
        }
        if (stock < 0 || reorderLevel < 0) {
            return "Stock and reorder level cannot be negative.";
        }
        if (!Double.isFinite(unitPrice) || unitPrice < 0) {
            return "Unit price must be zero or more.";
        }

        String id = nextMedicationId();
        medications.add(new Medication(id, name.trim(), category.trim(), stock, reorderLevel, unitPrice));

        if (!fileHandler.saveMedications(medications)) {
            return "Medication " + id + " was added but could not be saved.";
        }
        return "Medication added with ID " + id + ".";
    }

    public String addStock(String medicationId, int quantity) {
        Medication medication = findMedication(medicationId);
        if (medication == null) {
            return "Medication not found.";
        }
        if (quantity <= 0) {
            return "Quantity must be greater than zero.";
        }
        if (quantity > Integer.MAX_VALUE - medication.getStock()) {
            return "Quantity is too large.";
        }

        medication.setStock(medication.getStock() + quantity);

        if (!fileHandler.saveMedications(medications)) {
            return "Stock was updated but could not be saved.";
        }
        return "Stock updated. New stock: " + medication.getStock() + ".";
    }

    public String addPrescription(String consultationId, List<PrescriptionItem> items) {
        Consultation consultation = consultationManager.findById(consultationId);
        if (consultation == null) {
            return "Consultation not found.";
        }
        if (items == null || items.isEmpty()) {
            return "A prescription needs at least one item.";
        }

        // Validate every item before changing anything
        List<String> medicationIds = new ArrayList<>();
        for (PrescriptionItem item : items) {
            if (item == null) {
                return "Prescription items cannot be empty.";
            }
            Medication medication = findMedication(item.getMedicationId());
            if (medication == null) {
                return "Medication not found: " + item.getMedicationId();
            }
            if (item.getQuantity() <= 0 || item.getDurationDays() <= 0) {
                return "Quantity and duration must be greater than zero.";
            }
            if (medicationIds.contains(medication.getId())) {
                return "Medication listed more than once: " + medication.getName();
            }
            medicationIds.add(medication.getId());
        }

        String prescriptionId = nextPrescriptionId();
        Prescription prescription = new Prescription(
                prescriptionId,
                consultation.getId(),
                consultation.getPatientId(),
                consultation.getDoctorId(),
                LocalDateTime.now(),
                PrescriptionStatus.PENDING);
        // Added before its items so that nextItemId() can see each new item
        prescriptions.add(prescription);

        for (PrescriptionItem item : items) {
            prescription.addItem(new PrescriptionItem(
                    nextItemId(),
                    prescriptionId,
                    findMedication(item.getMedicationId()).getId(),
                    item.getDosage(),
                    item.getFrequency(),
                    item.getDurationDays(),
                    item.getInstructions(),
                    item.getQuantity(),
                    0));
        }

        boolean prescriptionsSaved = fileHandler.savePrescriptions(prescriptions);
        boolean itemsSaved = fileHandler.savePrescriptionItems(allItems());
        if (!prescriptionsSaved || !itemsSaved) {
            return "Prescription " + prescriptionId + " was added but could not be fully saved.";
        }
        return "Prescription added with ID " + prescriptionId + ".";
    }

    public String dispense(String prescriptionId, String medicationId, int quantity) {
        Prescription prescription = findPrescription(prescriptionId);
        if (prescription == null) {
            return "Prescription not found.";
        }
        if (!isOpen(prescription)) {
            return "This prescription is already " + prescription.getStatus() + ".";
        }
        if (quantity <= 0) {
            return "Quantity must be greater than zero.";
        }

        Medication medication = findMedication(medicationId);
        if (medication == null) {
            return "Medication not found.";
        }

        PrescriptionItem target = null;
        for (PrescriptionItem item : prescription.getItems()) {
            if (item.getMedicationId().equalsIgnoreCase(medication.getId())) {
                target = item;
                break;
            }
        }
        if (target == null) {
            return "This medication is not on the prescription.";
        }

        int remaining = target.remaining();
        if (quantity > remaining) {
            return "Only " + remaining + " left to dispense for this item.";
        }
        if (quantity > medication.getStock()) {
            return "Not enough stock. Available: " + medication.getStock() + ".";
        }

        medication.setStock(medication.getStock() - quantity);
        target.addDispensed(quantity);
        prescription.updateStatus();

        boolean medicationsSaved = fileHandler.saveMedications(medications);
        boolean itemsSaved = fileHandler.savePrescriptionItems(allItems());
        boolean prescriptionsSaved = fileHandler.savePrescriptions(prescriptions);
        if (!medicationsSaved || !itemsSaved || !prescriptionsSaved) {
            return "Dispensed, but the changes could not be fully saved.";
        }
        return "Dispensed " + quantity + " of " + medication.getName()
                + ". Status: " + prescription.getStatus() + ".";
    }

    public String reject(String prescriptionId) {
        Prescription prescription = findPrescription(prescriptionId);
        if (prescription == null) {
            return "Prescription not found.";
        }
        if (prescription.getStatus() != PrescriptionStatus.PENDING) {
            return "Only pending prescriptions can be rejected.";
        }

        prescription.setStatus(PrescriptionStatus.REJECTED);

        if (!fileHandler.savePrescriptions(prescriptions)) {
            return "Prescription was rejected but could not be saved.";
        }
        return "Prescription rejected.";
    }

    // Includes partially dispensed prescriptions, since they still need work
    public List<Prescription> getPending() {
        List<Prescription> pending = new ArrayList<>();
        for (Prescription prescription : prescriptions) {
            if (isOpen(prescription)) {
                pending.add(prescription);
            }
        }
        return pending;
    }

    public List<Medication> getMedications() {
        return new ArrayList<>(medications);
    }
    //gets list of medicine with low stock 
    public List<Medication> getLowStock() {
        List<Medication> lowStock = new ArrayList<>();
        for (Medication medication : medications) {
            if (medication.isLowStock()) {
                lowStock.add(medication);
            }
        }
        return lowStock;
    }

    // Charges only what was actually dispensed, at the current unit price
    public double getMedicationCharges(String consultationId) {
        double total = 0.0;
        for (Prescription prescription : prescriptions) {
            if (!prescription.getConsultationId().equalsIgnoreCase(consultationId)) {
                continue;
            }
            for (PrescriptionItem item : prescription.getItems()) {
                Medication medication = findMedication(item.getMedicationId());
                if (medication != null) {
                    total += item.getDispensedQty() * medication.getUnitPrice();
                }
            }
        }
        return total;
    }

    public Medication findMedication(String id) {
        if (id == null) {
            return null;
        }
        for (Medication medication : medications) {
            if (medication.getId().equalsIgnoreCase(id.trim())) {
                return medication;
            }
        }
        return null;
    }

    private Prescription findPrescription(String id) {
        if (id == null) {
            return null;
        }
        for (Prescription prescription : prescriptions) {
            if (prescription.getId().equalsIgnoreCase(id.trim())) {
                return prescription;
            }
        }
        return null;
    }

    // Every item in one list, which is the form FileHandler saves
    private List<PrescriptionItem> allItems() {
        List<PrescriptionItem> items = new ArrayList<>(unmatchedItems);
        for (Prescription prescription : prescriptions) {
            items.addAll(prescription.getItems());
        }
        return items;
    }

    private boolean isOpen(Prescription prescription) {
        return prescription.getStatus() == PrescriptionStatus.PENDING
                || prescription.getStatus() == PrescriptionStatus.PARTIAL;
    }

    private String nextMedicationId() {
        List<String> ids = new ArrayList<>();
        for (Medication medication : medications) {
            ids.add(medication.getId());
        }
        return nextId("MED-", ids);
    }

    private String nextPrescriptionId() {
        List<String> ids = new ArrayList<>();
        for (Prescription prescription : prescriptions) {
            ids.add(prescription.getId());
        }
        return nextId("RX-", ids);
    }

    private String nextItemId() {
        List<String> ids = new ArrayList<>();
        for (PrescriptionItem item : allItems()) {
            ids.add(item.getItemId());
        }
        return nextId("ITEM-", ids);
    }

    // Highest existing number + 1, padded to the same width as that ID
    private String nextId(String prefix, List<String> ids) {
        int highest = 0; // stays 0 only if there are no IDs yet, so the first one is 1
        int width = 1;
        for (String id : ids) {
            if (id != null && id.startsWith(prefix)) {
                String digits = id.substring(prefix.length());
                try {
                    int number = Integer.parseInt(digits);
                    if (number > highest) {
                        highest = number;
                        width = digits.length();// Keep the width of the highest number
                    }
                } catch (NumberFormatException e) {
                    // Ignore IDs that don't follow the prefix + number format
                }
            }
        }
        return prefix + String.format("%0" + width + "d", highest + 1);// Pad with leading zeros to match the width of the highest number
    }
}