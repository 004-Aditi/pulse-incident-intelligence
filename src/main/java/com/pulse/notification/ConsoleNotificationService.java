
// ConsoleNotificationService.java
package com.pulse.notification;

import com.pulse.entity.Incident;
import org.springframework.stereotype.Service;

public class ConsoleNotificationService implements NotificationService {

    @Override
    public void notifyOnCallEngineer(
            Incident incident,
            OnCallEngineer engineer) {

        System.out.println("\n==================================");
        System.out.println("       CRITICAL INCIDENT ALERT");
        System.out.println("==================================");

        System.out.println("Engineer: " + engineer.name());
        System.out.println("Email: " + engineer.email());
        System.out.println("Incident ID: " + incident.getId());
        System.out.println("Title: " + incident.getTitle());
        System.out.println("Severity: " + incident.getSeverity());
        System.out.println("Status: " + incident.getStatus());
        System.out.println("Event Count: " + incident.getEventCount());

        System.out.println("==================================\n");
    }
}
