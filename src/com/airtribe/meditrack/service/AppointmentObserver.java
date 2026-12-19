package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;

/** Observer pattern: implement this and register with {@link AppointmentService#addObserver}. */
public interface AppointmentObserver {

    void onEvent(AppointmentEvent event, Appointment appointment);
}
