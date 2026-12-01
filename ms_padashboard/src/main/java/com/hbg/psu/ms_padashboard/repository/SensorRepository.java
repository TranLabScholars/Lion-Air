package com.hbg.psu.ms_padashboard.repository;

import com.hbg.psu.ms_padashboard.model.Sensor;
import com.hbg.psu.ms_padashboard.model.enums.SensorStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SensorRepository extends JpaRepository<Sensor,String> {
    List<Sensor> findByStatus(SensorStatus status);
    Optional<Sensor> findBySensorIndexAndStatus(String sensorIndex, SensorStatus status);

}
