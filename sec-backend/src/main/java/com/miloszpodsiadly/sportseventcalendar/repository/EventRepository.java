package com.miloszpodsiadly.sportseventcalendar.repository;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Event;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.time.LocalDate;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Override
    @EntityGraph(attributePaths = {"competition", "competition.sport", "season", "stage", "homeTeam", "awayTeam", "venue"})
    List<Event> findAll();

    @Override
    @EntityGraph(attributePaths = {"competition", "competition.sport", "season", "stage", "homeTeam", "awayTeam", "venue"})
    Optional<Event> findById(Long id);

    @Query("""
        select case when count(e) > 0 then true else false end
        from Event e
        where e.competition.id = :competitionId
          and e.season.id = :seasonId
          and e.startTimeUtc = :startTimeUtc
          and ((:homeTeamId is null and e.homeTeam is null) or e.homeTeam.id = :homeTeamId)
          and ((:awayTeamId is null and e.awayTeam is null) or e.awayTeam.id = :awayTeamId)
    """)
    boolean existsImportedEvent(
        @Param("competitionId") Long competitionId,
        @Param("seasonId") Long seasonId,
        @Param("startTimeUtc") java.time.LocalDateTime startTimeUtc,
        @Param("homeTeamId") Long homeTeamId,
        @Param("awayTeamId") Long awayTeamId
    );

    @EntityGraph(attributePaths = {"competition", "competition.sport", "season", "stage", "homeTeam", "awayTeam", "venue"})
    @Query("""
        select e
        from Event e
        where e.dateVenue between :dateFrom and :dateTo
        order by e.dateVenue asc, e.startTimeUtc asc
    """)
    List<Event> findCalendarEventsInRange(
        @Param("dateFrom") LocalDate dateFrom,
        @Param("dateTo") LocalDate dateTo
    );
}
