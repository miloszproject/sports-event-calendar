package com.miloszpodsiadly.sportseventcalendar.repository;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Stage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StageRepository extends JpaRepository<Stage, Long> {

    Optional<Stage> findBySeasonIdAndNameIgnoreCase(Long seasonId, String name);

    Optional<Stage> findBySeasonIdAndExternalId(Long seasonId, String externalId);
}
