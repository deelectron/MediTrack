package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Background reminder thread (java.util.Timer + TimerTask). Periodically looks for CONFIRMED appointments that
 * start within the reminder window and publishes a REMINDER event once per appointment time.
 */
public class ReminderScheduler {

    private final AppointmentService service;
    private final int windowHours;
    private final long periodMillis;
    private final Set<String> alreadyReminded = ConcurrentHashMap.newKeySet();
    private Timer timer;

    public ReminderScheduler(AppointmentService service, int windowHours, int periodSeconds) {
        this.service = service;
        this.windowHours = windowHours;
        this.periodMillis = periodSeconds * 1000L;
    }

    public synchronized void start() {
        if (timer != null) {
            return;
        }
        timer = new Timer("reminder-scheduler", true);   // daemon: never blocks JVM exit
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                checkNow();
            }
        }, periodMillis, periodMillis);
    }

    public synchronized void stop() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    /** One scan; also callable from the menu. @return number of reminders sent */
    public int checkNow() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime limit = now.plusHours(windowHours);
        int sent = 0;
        for (Appointment a : service.getByStatus(AppointmentStatus.CONFIRMED)) {
            boolean upcoming = a.getDateTime().isAfter(now) && !a.getDateTime().isAfter(limit);
            // key includes the time, so a rescheduled appointment gets a fresh reminder
            if (upcoming && alreadyReminded.add(a.getId() + "@" + a.getDateTime())) {
                service.publish(AppointmentEvent.REMINDER, a);
                sent++;
            }
        }
        return sent;
    }
}
