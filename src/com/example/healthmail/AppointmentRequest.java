package com.example.healthmail;

public record AppointmentRequest(String patientName, String appointmentTime, boolean confirmed) {
}
