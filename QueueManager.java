/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finalproject.backend;

import finalproject.filehandling.FileHandler;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class QueueManager {

    private List<QueueEntry> entries;
    private int nextTokenNumber;
    private AppointmentManager appointmentManager;
    private FileHandler fileHandler;

    public QueueManagser(FileHandler fileHandler,
                        AppointmentManager appointmentManager) {

        this.fileHandler = fileHandler;
        this.appointmentManager = appointmentManager;
        this.entries = new ArrayList<>();
        this.nextTokenNumber = 1;

        loadFromFile();
    }

    private void loadFromFile() {
        List<QueueEntry> loadedEntries = fileHandler.loadQueueEntries();

        if (loadedEntries != null) {
            entries = loadedEntries;
        }

        updateNextTokenNumber();
    }

    // Check in an appointment and add it to the queue
    public synchronized String checkInAppointment(
            String appointmentId, Priority priority) {

        if (appointmentId == null || appointmentId.isBlank()) {
            return "Appointment ID is required.";
        }

        if (priority == null) {
            return "Priority is required.";
        }

        if (appointmentManager == null || fileHandler == null) {
            return "Queue Manager is not properly initialized.";
        }

        Appointment appointment =
                appointmentManager.findById(appointmentId);

        if (appointment == null) {
            return "Appointment not found.";
        }

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            return "Only booked appointments can check in.";
        }

        if (appointment.getDate() == null
                || !appointment.getDate().equals(LocalDate.now())) {
            return "Only today's appointments can check in.";
        }

        if (appointment.getDoctorId() == null
                || appointment.getDoctorId().isBlank()) {
            return "Appointment has no valid doctor assigned.";
        }

        if (findByAppointmentId(appointmentId) != null) {
            return "Appointment is already in the queue.";
        }

        String token = generateToken();

        QueueEntry entry = new QueueEntry(
                token,
                appointmentId,
                appointment.getDoctorId(),
                LocalDateTime.now(),
                priority,
                QueueStatus.WAITING
        );

        entries.add(entry);

        if (!fileHandler.saveQueueEntries(entries)) {
            entries.remove(entry);
            return "Could not save queue entry.";
        }

        String result = appointmentManager.checkIn(appointmentId);

        if (appointment.getStatus() != AppointmentStatus.CHECKED_IN) {

            entries.remove(entry);

            if (!fileHandler.saveQueueEntries(entries)) {
                return "Check-in failed and queue rollback could not be saved.";
            }

            return result;
        }

        return "Check-in successful. Token: " + token;
    }

    // Call the next waiting patient for a specific doctor
    public synchronized QueueEntry callNext(String doctorId) {

        if (doctorId == null || doctorId.isBlank()) {
            return null;
        }

        // Only one active called patient per doctor
        for (QueueEntry entry : entries) {
            if (isValidEntry(entry)
                    && doctorId.equals(entry.getDoctorId())
                    && entry.getStatus() == QueueStatus.CALLED) {
                return null;
            }
        }

        QueueEntry selected = null;

        for (QueueEntry entry : entries) {

            if (!isValidEntry(entry)
                    || !doctorId.equals(entry.getDoctorId())
                    || entry.getStatus() != QueueStatus.WAITING) {
                continue;
            }

            if (selected == null
                    || hasHigherPriority(entry, selected)) {
                selected = entry;
            }
        }

        if (selected == null) {
            return null;
        }

        selected.setStatus(QueueStatus.CALLED);

        if (!fileHandler.saveQueueEntries(entries)) {
            selected.setStatus(QueueStatus.WAITING);
            return null;
        }

        return selected;
    }

    // Mark a called patient as not responding
    public synchronized String markNoResponse(String token) {

        if (token == null || token.isBlank()) {
            return "Token is required.";
        }

        QueueEntry entry = findByToken(token);

        if (entry == null) {
            return "Queue token not found.";
        }

        if (entry.getStatus() != QueueStatus.CALLED) {
            return "Only called patients can be marked as no response.";
        }

        entry.setStatus(QueueStatus.NO_RESPONSE);

        if (!fileHandler.saveQueueEntries(entries)) {
            entry.setStatus(QueueStatus.CALLED);
            return "Could not save queue changes.";
        }

        return "Patient marked as no response.";
    }

    // Complete the appointment and mark the queue entry as done
    public synchronized String markDone(String token) {

        if (token == null || token.isBlank()) {
            return "Token is required.";
        }

        QueueEntry entry = findByToken(token);

        if (entry == null) {
            return "Queue token not found.";
        }

        if (entry.getStatus() != QueueStatus.CALLED) {
            return "Only called patients can be marked as done.";
        }

        Appointment appointment =
                appointmentManager.findById(entry.getAppointmentId());

        if (appointment == null) {
            return "Appointment not found.";
        }

        // Start the appointment automatically if it is only checked in
        if (appointment.getStatus() == AppointmentStatus.CHECKED_IN) {

            String startResult =
                    appointmentManager.start(entry.getAppointmentId());

            if (appointment.getStatus() != AppointmentStatus.IN_PROGRESS) {
                return startResult;
            }
        }

        if (appointment.getStatus() != AppointmentStatus.IN_PROGRESS) {
            return "Appointment cannot be completed in its current status.";
        }

        String result =
                appointmentManager.complete(entry.getAppointmentId());

        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            return result;
        }

        entry.setStatus(QueueStatus.DONE);

        if (!fileHandler.saveQueueEntries(entries)) {
            entry.setStatus(QueueStatus.CALLED);
            return "Appointment completed, but queue changes could not be saved.";
        }

        return "Patient marked as done successfully.";
    }

    // Return waiting patients for a specific doctor
    public synchronized List<QueueEntry> getWaiting(String doctorId) {

        List<QueueEntry> waiting = new ArrayList<>();

        if (doctorId == null || doctorId.isBlank()) {
            return waiting;
        }

        for (QueueEntry entry : entries) {
            if (isValidEntry(entry)
                    && doctorId.equals(entry.getDoctorId())
                    && entry.getStatus() == QueueStatus.WAITING) {
                waiting.add(entry);
            }
        }

        waiting.sort((a, b) -> {
            if (a.getPriority() != b.getPriority()) {
                return a.getPriority() == Priority.URGENT ? -1 : 1;
            }

            return compareCheckInTime(a, b);
        });

        return waiting;
    }

    // Count all waiting patients
    public synchronized int countWaiting() {

        int count = 0;

        for (QueueEntry entry : entries) {
            if (isValidEntry(entry)
                    && entry.getStatus() == QueueStatus.WAITING) {
                count++;
            }
        }

        return count;
    }

    // Find an entry using its appointment ID
    private QueueEntry findByAppointmentId(String appointmentId) {

        for (QueueEntry entry : entries) {
            if (isValidEntry(entry)
                    && appointmentId.equals(entry.getAppointmentId())) {
                return entry;
            }
        }

        return null;
    }

    // Find an entry using its token
    private QueueEntry findByToken(String token) {

        for (QueueEntry entry : entries) {
            if (isValidEntry(entry)
                    && token.equals(entry.getToken())) {
                return entry;
            }
        }

        return null;
    }

    // Check whether a loaded queue entry has the required data
    private boolean isValidEntry(QueueEntry entry) {

        return entry != null
                && entry.getToken() != null
                && !entry.getToken().isBlank()
                && entry.getAppointmentId() != null
                && !entry.getAppointmentId().isBlank()
                && entry.getDoctorId() != null
                && !entry.getDoctorId().isBlank()
                && entry.getCheckInTime() != null
                && entry.getPriority() != null
                && entry.getStatus() != null;
    }

    // Check which entry should come first
    private boolean hasHigherPriority(
            QueueEntry first, QueueEntry second) {

        if (first.getPriority() == Priority.URGENT
                && second.getPriority() == Priority.NORMAL) {
            return true;
        }

        if (first.getPriority() == second.getPriority()) {
            return compareCheckInTime(first, second) < 0;
        }

        return false;
    }

    // Compare patients by check-in time
    private int compareCheckInTime(
            QueueEntry first, QueueEntry second) {

        return first.getCheckInTime()
                .compareTo(second.getCheckInTime());
    }

    // Generate a unique queue token
    private String generateToken() {

        String token;

        do {
            token = String.format("A-%03d", nextTokenNumber);
            nextTokenNumber++;
        } while (findByToken(token) != null);

        return token;
    }

    // Restore the next token number after loading the CSV file
    private void updateNextTokenNumber() {

        int max = 0;

        for (QueueEntry entry : entries) {

            if (entry == null || entry.getToken() == null) {
                continue;
            }

            try {
                String token = entry.getToken();

                int number = Integer.parseInt(
                        token.replaceAll("[^0-9]", "")
                );

                if (number > max) {
                    max = number;
                }

            } catch (NumberFormatException e) {
                // Ignore tokens that do not contain a valid number
            }
        }

        nextTokenNumber = max + 1;
    }
} 

