package finalproject.backend;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RevenueReport extends Report {

    private final BillingManager billingManager;
    private final LocalDate from;
    private final LocalDate to;

    public RevenueReport(BillingManager billingManager, LocalDate from, LocalDate to) {
        this.billingManager = billingManager;
        this.from = from;
        this.to = to;
    }

    @Override
    protected String getTitle() {
        return "Revenue Report - " + from + " to " + to;
    }

    @Override
    protected List<String> collectLines() {
        List<String> lines = new ArrayList<>();
        lines.add("Total revenue: " + billingManager.getRevenue(from, to));
        lines.add("Unpaid invoices: " + billingManager.getUnpaid().size());
        return lines;
    }
}
