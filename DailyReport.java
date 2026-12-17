package finalproject.backend;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DailyReport extends Report {

    private final AppointmentManager appointmentManager;
    private final LocalDate date;

    public DailyReport(AppointmentManager appointmentManager, LocalDate date) {
        this.appointmentManager = appointmentManager;
        this.date = date;
    }

    @Override
    protected String getTitle() {
        return "Daily Report - " + date;
    }

    @Override
    protected List<String> collectLines() {
        List<String> lines = new ArrayList<>();
        for (Appointment a : appointmentManager.getByDate(date)) {
            lines.add(a.getAppointmentId() + " | Patient " + a.getPatientId() + " | Doctor " + a.getDoctorId()
                    + " | " + a.getStartTime() + " | " + a.getStatus());
        }
        if (!lines.isEmpty()) {
            lines.add("Total appointments: " + lines.size());
        }
        return lines;
    }
}
