package finalproject.backend;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class Prescription {
    private String id;
    private String patientId;
    private String consultationId;
    private String doctorId;
    private PrescriptionStatus status;
    private LocalDateTime createdAt;
    private List<PrescriptionItem> items;

    public Prescription(String id,String consultationId, String patientId, String doctorId,LocalDateTime createdAt, PrescriptionStatus status) {
        this.id = id;
        this.patientId = patientId;
        this.consultationId = consultationId;
        this.doctorId = doctorId;
        this.status = status;
        this.createdAt = createdAt;
        this.items = new ArrayList<>();
    }
    public void addItem(PrescriptionItem item){
        if (item != null) {
            items.add(item);
        }
    }
    public void setStatus(PrescriptionStatus status) {
        this.status = status;
    }

     // Works out the status from how much of each item has been dispensed
    public void updateStatus() {
        if (status == PrescriptionStatus.REJECTED || items.isEmpty()) {
            return;
        }

        boolean anyDispensed = false;
        boolean allDispensed = true;
        for (PrescriptionItem item : items) {
            if (item.getDispensedQty() > 0) {
                anyDispensed = true;
            }
            if (item.remaining() > 0) {
                allDispensed = false;
            }
        }

        if (allDispensed) {
            status = PrescriptionStatus.DISPENSED;
        } else if (anyDispensed) {
            status = PrescriptionStatus.PARTIAL;
        } else {
            status = PrescriptionStatus.PENDING;
        }
    }
   
    // Getters
    public String getId(){
        return id; 
    }
    
    public String getPatientId() {
        return patientId;
    }

    public String getConsultationId() {
        return consultationId;
    }
    public String getDoctorId() {
        return doctorId;
    }
    public PrescriptionStatus getStatus() {
        return status;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public List<PrescriptionItem> getItems() {
        return items;
    }
}