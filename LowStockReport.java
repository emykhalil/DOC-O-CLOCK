package finalproject.backend;

import java.util.ArrayList;
import java.util.List;

public class LowStockReport extends Report {

    private final PharmacyManager pharmacyManager;

    public LowStockReport(PharmacyManager pharmacyManager) {
        this.pharmacyManager = pharmacyManager;
    }

    @Override
    protected String getTitle() {
        return "Low Stock Report";
    }

    @Override
    protected List<String> collectLines() {
        List<String> lines = new ArrayList<>();
        for (Medication m : pharmacyManager.getLowStock()) {
            lines.add(m.getId() + " | " + m.getName() + " | stock " + m.getStock() + " | reorder at " + m.getReorderLevel());
        }
        return lines;
    }
}
