package com.example.healthmail;

public final class AppointmentMessagePolicyTest {
    public static void main(String[] args) {
        AppointmentMessagePolicy policy = new AppointmentMessagePolicy();
        EmailTemplate confirmed = policy.choose(new AppointmentRequest("Sam", "Friday at 09:00", true));
        require(confirmed.subject().equals("Your appointment is confirmed"));
        require(confirmed.html().contains("Friday at 09:00"));

        EmailTemplate incomplete = policy.choose(new AppointmentRequest("Sam", "", false));
        require(incomplete.subject().equals("Complete your appointment request"));
        require(!incomplete.html().contains("scheduled for"));
        System.out.println("AppointmentMessagePolicyTest passed");
    }

    private static void require(boolean condition) {
        if (!condition) throw new AssertionError("business decision did not match the expected message");
    }
}
