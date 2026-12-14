package finalproject.backend;
public class PrescriptionItem{

    private final String itemId;
    private final String prescriptionId;
    private final String medicationId;
    private final String dosage;
    private final String frequency;
    private final int durationDays;
    private final String instructions;
    private final int quantity;
    private int dispensedQty;
    public PrescriptionItem(String itemId, String prescriptionId, String medicationId, String dosage,
                            String frequency, int durationDays, String instructions,
                            int quantity, int dispensedQty) {
        this.itemId = itemId;
        this.prescriptionId = prescriptionId;
        this.medicationId = medicationId;
        this.dosage = dosage;
        this.frequency = frequency;
        this.durationDays = durationDays;
        this.instructions = instructions;
        this.quantity = quantity;
        this.dispensedQty = dispensedQty;
    }
    public void addDispensed(int q) {
        if (q <= 0 || q > remaining()) {
            return;
        }
        dispensedQty += q;
    }
    public int remaining() {
        return quantity - dispensedQty;
    }
    //getters 
    public String getItemId() {
        return itemId;
    }

    public String getPrescriptionId() {
        return prescriptionId;
    }

    public String getMedicationId() {
        return medicationId;
    }

    public String getDosage() {
        return dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public String getInstructions() {
        return instructions;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getDispensedQty() {
        return dispensedQty;
    }

}