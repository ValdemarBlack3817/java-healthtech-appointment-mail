package com.example.healthmail;

public final class AppointmentMailExample {
    public static void main(String[] args) throws Exception {
        String key = required("INFRAI_API_KEY");
        String to = required("DEMO_EMAIL_TO");
        LifecycleMailService service = new LifecycleMailService(
                new AppointmentMessagePolicy(), new InfraiEmailClient(key));
        String messageId = service.sendAppointmentNotice(to,
                new AppointmentRequest("Alex", "Tuesday at 10:30", true));
        System.out.println("appointment email sent; message_id=" + messageId);
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalStateException(name + " is required");
        return value;
    }
}
