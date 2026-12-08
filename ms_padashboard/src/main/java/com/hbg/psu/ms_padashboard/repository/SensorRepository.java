package com.hbg.psu.ms_padashboard.repository;

import com.hbg.psu.ms_padashboard.model.Sensor;
import com.hbg.psu.ms_padashboard.model.enums.SensorStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SensorRepository extends JpaRepository<Sensor,String> {
    Page<Sensor> findByStatus(SensorStatus status, Pageable pageable);
    Optional<Sensor> findBySensorIndexAndStatus(String sensorIndex, SensorStatus status);

}
