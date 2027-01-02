
package com.pulse.notification;

import com.pulse.entity.Incident;

public interface NotificationService {

    void notifyOnCallEngineer(
            Incident incident,
            OnCallEngineer engineer);
}
