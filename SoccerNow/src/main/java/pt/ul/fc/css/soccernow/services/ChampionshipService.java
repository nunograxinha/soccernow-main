package pt.ul.fc.css.soccernow.services;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.soccernow.dtos.ChampionshipDTO;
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
    return saveChampionship(championship);
  }

  @Transactional
  public ChampionshipDTO createChampionship(ChampionshipDTO dto) {
    Championship entity = new Championship();
    entity.setName(dto.getName());
    entity.setStartDate(dto.getStartDate());
    entity.setEndDate(dto.getEndDate());
    entity.setFormat(dto.getFormat());
    return toDTO(saveChampionship(entity));
  }

  private Championship saveChampionship(Championship championship) {
    validateDates(championship);
    return championshipRepository.save(championship);
  }

  public List<Championship> getAllChampionships() {
    return championshipRepository.findAll();
  }

  public List<ChampionshipDTO> getAllChampionshipDTOs() {
    return championshipRepository.findAll().stream().map(this::toDTO).toList();
  }

  public Championship getChampionshipById(Long id) {
    return championshipRepository
        .findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Championship not found: " + id));
  }

  public ChampionshipDTO getChampionshipDTOById(Long id) {
    return toDTO(getChampionshipById(id));
  }

  @Transactional
  public Championship updateChampionship(Long id, Championship data) {
    return applyUpdate(id, data);
  }

  @Transactional
  public ChampionshipDTO updateChampionship(Long id, ChampionshipDTO dto) {
    Championship data = new Championship();
    data.setName(dto.getName());
    data.setStartDate(dto.getStartDate());
    data.setEndDate(dto.getEndDate());
    data.setFormat(dto.getFormat());
    return toDTO(applyUpdate(id, data));
  }

  private Championship applyUpdate(Long id, Championship data) {
    validateDates(data);
    Championship existing = getChampionshipById(id);
    existing.setName(data.getName());
    existing.setStartDate(data.getStartDate());
    existing.setEndDate(data.getEndDate());
    existing.setFormat(data.getFormat());
    return championshipRepository.save(existing);
  }

  private ChampionshipDTO toDTO(Championship c) {
    return new ChampionshipDTO(
        c.getId(), c.getName(), c.getStartDate(), c.getEndDate(), c.getFormat(), null, null);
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
