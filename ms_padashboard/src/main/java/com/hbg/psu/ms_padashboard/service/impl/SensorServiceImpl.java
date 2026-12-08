package com.hbg.psu.ms_padashboard.service.impl;

import com.hbg.psu.ms_padashboard.model.Sensor;
import com.hbg.psu.ms_padashboard.model.enums.SensorStatus;
import com.hbg.psu.ms_padashboard.repository.SensorRepository;
import com.hbg.psu.ms_padashboard.service.SensorService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SensorServiceImpl implements SensorService {
    private final SensorRepository sensorRepository;

    /**
     * METHOD: Add a sensor
     * Check if the sensor isn't already registered and active
     * @param sensorInfo
     * @return Sensor
     */
    @Override
    public Sensor createSensor(Sensor sensorInfo){
        //Check if an active sensor with the same name doesn't exist already
        if (sensorRepository.findBySensorIndexAndStatus(sensorInfo.getSensorIndex(), SensorStatus.ACTIVE).isPresent()){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A sensor with the index "+ sensorInfo.getSensorIndex()+" is already registered!");
        }
        // If no sensor with the same index, add sensor to repository and return
        return sensorRepository.save(sensorInfo);
    }

    /**
     * METHOD: Remove a sensor
     * Check if the sensor is active and registered and set its status to DELETED
     * @param sensorIndex
     */
    @Override
    @Transactional
    public void removeSensor(String sensorIndex) {
        // Check if the sensor exists
        Sensor existing=  sensorRepository.findBySensorIndexAndStatus(sensorIndex, SensorStatus.ACTIVE).orElseThrow(()->
            new NullPointerException(
                "There is no sensor with index "+ sensorIndex
            ));
        // Set the sensor's status to DELETED so that it's not shown on the list anymore
        existing.setStatus(SensorStatus.DELETED);
        sensorRepository.save(existing);
    }

    /**
     * METHOD: Retrieve sensor list
     * Return a list of all active sensors
     * @return List of sensors
     */
    @Override
    public Page<Sensor> findAll(Pageable pageable) {
        // Return all sensors with active status

        return sensorRepository.findByStatus(SensorStatus.ACTIVE, pageable);
    }

    /**
     * METHOD: Retrieve one sensor
     * @param id
     * @return Sensor(optional)
     */
    @Override
    public Optional<Sensor> findSensorById(String id) {
        return sensorRepository.findById(id);
    }

}
