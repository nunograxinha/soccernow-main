package pt.ul.fc.css.soccernow.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pt.ul.fc.css.soccernow.models.Team;

public interface TeamRepository extends JpaRepository<Team, Long> {

  boolean existsByName(String name);

  boolean existsByNameAndIdNot(String name, Long id);

  @Query("SELECT t FROM Team t JOIN t.players p WHERE p.id = :playerId")
  List<Team> findTeamsByPlayerId(@Param("playerId") Long playerId);

  @Query("SELECT COUNT(t) > 0 FROM Team t JOIN t.players p WHERE t.id = :teamId AND p.id = :playerId")
  boolean existsByTeamIdAndPlayerId(@Param("teamId") Long teamId, @Param("playerId") Long playerId);
}
