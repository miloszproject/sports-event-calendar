package com.miloszpodsiadly.sportseventcalendar.repository;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Sport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SportRepository extends JpaRepository<Sport, Long> {

    Optional<Sport> findByCode(String code);

    Optional<Sport> findByNameIgnoreCase(String name);
}
