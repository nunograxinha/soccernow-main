package pt.ul.fc.css.soccernow.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.ul.fc.css.soccernow.models.Championship;

public interface ChampionshipRepository extends JpaRepository<Championship, Long> {}
