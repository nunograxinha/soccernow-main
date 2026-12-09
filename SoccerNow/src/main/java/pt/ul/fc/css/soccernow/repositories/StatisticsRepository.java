package pt.ul.fc.css.soccernow.repositories;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pt.ul.fc.css.soccernow.models.Statistics;

public interface StatisticsRepository extends JpaRepository<Statistics, Long> {

  @Query("SELECT s FROM Statistics s WHERE s.player.id = :playerId ORDER BY s.match.dateTime DESC")
  List<Statistics> findByPlayerId(@Param("playerId") Long playerId);

  @Query("SELECT s FROM Statistics s WHERE s.match.id = :matchId ORDER BY s.player.username")
  List<Statistics> findByMatchId(@Param("matchId") Long matchId);

  @Query("SELECT s FROM Statistics s WHERE CAST(s.match.dateTime AS date) = :date ORDER BY s.player.username")
  List<Statistics> findByDate(@Param("date") LocalDate date);

  @Query(
      "SELECT s FROM Statistics s WHERE CAST(s.match.dateTime AS date) BETWEEN :startDate AND :endDate ORDER BY s.match.dateTime DESC")
  List<Statistics> findByDateBetween(
      @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

  @Query("SELECT COUNT(s) > 0 FROM Statistics s WHERE s.player.id = :playerId AND s.match.id = :matchId")
  boolean existsByPlayerIdAndMatchId(@Param("playerId") Long playerId, @Param("matchId") Long matchId);

  @Query("SELECT s FROM Statistics s WHERE s.goals > 0 ORDER BY s.match.dateTime DESC")
  List<Statistics> findStatisticsWithGoals();

  @Query("SELECT s FROM Statistics s WHERE (s.yellowCards > 0 OR s.redCards > 0) ORDER BY s.match.dateTime DESC")
  List<Statistics> findStatisticsWithCards();

  @Query(
      "SELECT s FROM Statistics s WHERE s.match.homeTeam.id = :teamId OR s.match.awayTeam.id = :teamId ORDER BY s.match.dateTime DESC")
  List<Statistics> findByTeamId(@Param("teamId") Long teamId);

  @Query(
      "SELECT s.player.id, s.player.username, SUM(s.goals) as totalGoals FROM Statistics s WHERE s.goals > 0 GROUP BY s.player.id, s.player.username ORDER BY totalGoals DESC")
  List<Object[]> findTopScorers();
}
