package com.hbg.psu.ms_padashboard.service;

import com.hbg.psu.ms_padashboard.model.Sensor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface SensorService {
    /**
     * METHOD: Retrieve sensor page
     * Return a list of all active sensors
     * @return Page of sensors
     */
    Page<Sensor> findAll(Pageable pageable);

    /**
     * METHOD: Retrieve one sensor
     * @param id
     * @return Sensor(optional)
     */
    Optional<Sensor> findSensorById(String id);

    /**
     * METHOD: Add a sensor
     * Check if the sensor isn't already registered and active
     * @param sensor
     * @return Sensor
     */
    Sensor createSensor(Sensor sensor);

    /**
     * METHOD: Remove a sensor
     * Check if the sensor is active and registered and set its status to DELETED
     * @param sensorIndex
     */
    void removeSensor(String sensorIndex);
}
