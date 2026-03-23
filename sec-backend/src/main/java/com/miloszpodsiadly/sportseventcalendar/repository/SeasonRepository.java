package com.miloszpodsiadly.sportseventcalendar.repository;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Season;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SeasonRepository extends JpaRepository<Season, Long> {

    Optional<Season> findByCompetitionIdAndYearStart(Long competitionId, Integer yearStart);

    Optional<Season> findByCompetitionIdAndNameIgnoreCase(Long competitionId, String name);
}
