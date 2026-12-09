package pt.ul.fc.css.soccernow.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.ul.fc.css.soccernow.models.Match;

public interface MatchRepository extends JpaRepository<Match, Long> {}
