
package com.hbg.psu.ms_padashboard.model;

import com.hbg.psu.ms_padashboard.model.enums.SensorStatus;
import com.hbg.psu.ms_padashboard.model.enums.SensorType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@Entity
@Table(name = "sensors")
@NoArgsConstructor
public class Sensor {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private String id;

    @Column(name = "sensorIndex", nullable = false)
    private String sensorIndex;

    @Column(name = "sensorName", nullable = false)
    private String sensorName;

    @Enumerated(EnumType.STRING)
    @Column(name = "sensorType", nullable = false)
    private SensorType sensorType;

    @Column(name = "readKey")
    private String readKey;

    @Column(name = "location", nullable = false)
    private String location;

    @Column(name = "createdAt", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updatedAt", nullable = false)
    private Instant updatedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SensorStatus status;

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }

        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
        status=SensorStatus.ACTIVE;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
