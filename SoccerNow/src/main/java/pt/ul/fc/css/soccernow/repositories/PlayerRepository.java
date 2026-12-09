package pt.ul.fc.css.soccernow.repositories;

import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pt.ul.fc.css.soccernow.models.Player;

public interface PlayerRepository extends JpaRepository<Player, Long> {

  boolean existsByJerseyNumber(Integer jerseyNumber);

  boolean existsByJerseyNumberAndIdNot(Integer jerseyNumber, Long id);

  Set<Player> findByEmailIn(Set<String> emails);

  @Query("SELECT p FROM Player p WHERE NOT EXISTS (SELECT t FROM Team t JOIN t.players tp WHERE tp.id = p.id)")
  List<Player> findUnassignedPlayers();
}
