package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.util.DateUtil;

/** Concrete observer that prints a notification to the console. */
public class ConsoleNotifier implements AppointmentObserver {

    @Override
    public void onEvent(AppointmentEvent event, Appointment a) {
        String when = DateUtil.format(a.getDateTime());
        switch (event) {
            case REMINDER:
                System.out.println("\n[REMINDER] " + a.getPatient().getName() + " has an appointment with Dr. "
                        + a.getDoctor().getName() + " at " + when);
                break;
            default:
                System.out.println("[NOTIFY] Appointment #" + a.getId() + " " + event + " ("
                        + a.getPatient().getName() + " / Dr. " + a.getDoctor().getName() + " / " + when + ")");
        }
    }
}
