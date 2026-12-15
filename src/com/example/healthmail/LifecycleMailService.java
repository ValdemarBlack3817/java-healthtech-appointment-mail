package com.example.healthmail;

import java.io.IOException;

public final class LifecycleMailService {
    private final AppointmentMessagePolicy policy;
    private final InfraiEmailClient emailClient;

    public LifecycleMailService(AppointmentMessagePolicy policy, InfraiEmailClient emailClient) {
        this.policy = policy;
        this.emailClient = emailClient;
    }

    public String sendAppointmentNotice(String to, AppointmentRequest appointment)
            throws IOException, InterruptedException {
        return emailClient.send(to, policy.choose(appointment));
    }
}
