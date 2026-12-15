package com.example.healthmail;

public final class AppointmentMessagePolicy {
    public EmailTemplate choose(AppointmentRequest request) {
        if (request.confirmed() && !request.appointmentTime().isBlank()) {
            String subject = "Your appointment is confirmed";
            String html = "<p>Hello " + escape(request.patientName()) + ",</p>"
                    + "<p>Your appointment is scheduled for " + escape(request.appointmentTime()) + ".</p>"
                    + "<p>Please reply to your care team if you need help.</p>";
            return new EmailTemplate(subject, html);
        }
        return new EmailTemplate(
                "Complete your appointment request",
                "<p>Hello " + escape(request.patientName()) + ",</p>"
                        + "<p>Your appointment request needs one more step. Please return to the care portal.</p>");
    }

    private String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
