package com.hbg.psu.ms_padashboard.entities;

import com.hbg.psu.ms_padashboard.model.Sensor;
import com.hbg.psu.ms_padashboard.model.enums.SensorStatus;
import com.hbg.psu.ms_padashboard.model.enums.SensorType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Sensor entity tests")
class SensorTest {
    private Sensor sensor;

    @BeforeEach
    void setSensor(){
        sensor = new Sensor();
    }

    @Test()
    @DisplayName("Should create sensor with default constructor")
    void shouldCreateSensorWithDefaultConstructor(){
        Instant now = Instant.now();

        Sensor sensor = new Sensor();
        assertThat(sensor).isNotNull();
        assertThat(sensor.getId()).isNull();
        assertThat(sensor.getSensorIndex()).isNull();
        assertThat(sensor.getSensorName()).isNull();
        assertThat(sensor.getSensorType()).isNull();
        assertThat(sensor.getReadKey()).isNull();
        assertThat(sensor.getLocation()).isNull();
        assertThat(sensor.getCreatedAt()).isNull();
        assertThat(sensor.getUpdatedAt()).isNull();
        assertThat(sensor.getStatus()).isNull();

    }

    @Test()
    @DisplayName("Should create sensor with all parameters")
    void shouldCreateSensorWithAllParameters(){
        //Given
        Instant now = Instant.now();

        //When
        Sensor sensor = new Sensor(
            "ABC123",
            "325544",
            "Stacks",
            SensorType.INDOOR,
            "123456ABCDEF",
            "Penn State",
            now,
            now,
            SensorStatus.ACTIVE
        );

        //Then
        assertThat(sensor.getId()).isEqualTo("ABC123");
        assertThat(sensor.getSensorIndex()).isEqualTo("325544");
        assertThat(sensor.getSensorName()).isEqualTo("Stacks");
        assertThat(sensor.getSensorType()).isEqualTo(SensorType.INDOOR);
        assertThat(sensor.getReadKey()).isEqualTo("123456ABCDEF");
        assertThat(sensor.getLocation()).isEqualTo("Penn State");
        assertThat(sensor.getCreatedAt()).isEqualTo(now);
        assertThat(sensor.getUpdatedAt()).isEqualTo(now);
        assertThat(sensor.getStatus()).isEqualTo(SensorStatus.ACTIVE);

    }

    @Test()
    @DisplayName("Getter and Setter for ID should work")
    void getAndSetId(){
        sensor.setId("ABC123");
        assertThat(sensor.getId()).isEqualTo("ABC123");
    }

    @Test()
    @DisplayName("Getter and Setter for sensorIndex should work")
    void getAndSetSensorIndex(){
        sensor.setSensorIndex("325544");
        assertThat(sensor.getSensorIndex()).isEqualTo("325544");
    }

    @Test()
    @DisplayName("Getter and Setter for sensorName should work")
    void getAndSetSensorName(){
        sensor.setSensorName("Stacks");
        assertThat(sensor.getSensorName()).isEqualTo("Stacks");
    }

    @Test()
    @DisplayName("Should handle INDOOR as a type")
    void shouldHandleIndoorSensor(){
        sensor.setSensorType(SensorType.INDOOR);
        assertThat(sensor.getSensorType()).isEqualTo(SensorType.INDOOR);
    }
    @Test()
    @DisplayName("Should handle OUTDOOR as a type")
    void shouldHandleOutdoorSensor(){
        sensor.setSensorType(SensorType.OUTDOOR);
        assertThat(sensor.getSensorType()).isEqualTo(SensorType.OUTDOOR);
    }

    @Test()
    @DisplayName("Getter and Setter for readKey should work")
    void getAndSetReadKey(){
        sensor.setReadKey("123456ABCDEF");
        assertThat(sensor.getReadKey()).isEqualTo("123456ABCDEF");
    }

    @Test()
    @DisplayName("Getter and Setter for location should work")
    void getAndSetLocation(){
        sensor.setLocation("Penn State");
        assertThat(sensor.getLocation()).isEqualTo("Penn State");
    }

    @Test
    @DisplayName("Getter and Setter for creation date should work")
    void getAndSetCreationDate() {
        Instant now = Instant.now();
        sensor.setCreatedAt(now);
        assertThat(sensor.getCreatedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("Getter and Setter for update date should work")
    void getAndSetUpdateDate() {
        Instant now = Instant.now();
        sensor.setUpdatedAt(now);
        assertThat(sensor.getUpdatedAt()).isEqualTo(now);
    }


    @Test()
    @DisplayName("Should handle ACTIVE as a status")
    void shouldHandleActiveSensor(){
        sensor.setStatus(SensorStatus.ACTIVE);
        assertThat(sensor.getStatus()).isEqualTo(SensorStatus.ACTIVE);
    }

    @Test()
    @DisplayName("Should handle DELETED as a status")
    void shouldHandleDeletedSensor(){
        sensor.setStatus(SensorStatus.DELETED);
        assertThat(sensor.getStatus()).isEqualTo(SensorStatus.DELETED);
    }


}
