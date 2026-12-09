package pt.ul.fc.css.soccernow.services;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.soccernow.models.Championship;
import pt.ul.fc.css.soccernow.repositories.ChampionshipRepository;

@Service
public class ChampionshipService {

  private final ChampionshipRepository championshipRepository;

  public ChampionshipService(ChampionshipRepository championshipRepository) {
    this.championshipRepository = championshipRepository;
  }

  @Transactional
  public Championship createChampionship(Championship championship) {
    validateDates(championship);
    return championshipRepository.save(championship);
  }

  public List<Championship> getAllChampionships() {
    return championshipRepository.findAll();
  }

  public Championship getChampionshipById(Long id) {
    return championshipRepository
        .findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Championship not found: " + id));
  }

  @Transactional
  public Championship updateChampionship(Long id, Championship data) {
    validateDates(data);
    Championship existing = getChampionshipById(id);
    existing.setName(data.getName());
    existing.setStartDate(data.getStartDate());
    existing.setEndDate(data.getEndDate());
    existing.setFormat(data.getFormat());
    return championshipRepository.save(existing);
  }

  @Transactional
  public void deleteChampionship(Long id) {
    if (!championshipRepository.existsById(id)) {
      throw new EntityNotFoundException("Championship not found: " + id);
    }
    championshipRepository.deleteById(id);
  }

  private void validateDates(Championship championship) {
    if (championship.getStartDate() != null
        && championship.getEndDate() != null
        && championship.getEndDate().isBefore(championship.getStartDate())) {
      throw new IllegalArgumentException("End date cannot be before start date");
    }
  }
}
