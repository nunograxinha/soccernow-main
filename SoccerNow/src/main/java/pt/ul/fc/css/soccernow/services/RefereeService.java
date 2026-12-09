package pt.ul.fc.css.soccernow.services;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.soccernow.dtos.RefereeDTO;
import pt.ul.fc.css.soccernow.mapper.Mapper;
import pt.ul.fc.css.soccernow.models.Referee;
import pt.ul.fc.css.soccernow.repositories.RefereeRepository;

@Service
public class RefereeService {

  private final RefereeRepository refereeRepository;
  private final PasswordEncoder passwordEncoder;

  public RefereeService(RefereeRepository refereeRepository, PasswordEncoder passwordEncoder) {
    this.refereeRepository = refereeRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional
  public RefereeDTO registerReferee(RefereeDTO dto) {
    if (dto.getPassword() == null || dto.getPassword().isBlank()) {
      throw new IllegalArgumentException("Password is required");
    }
    Referee referee = Mapper.toReferee(dto);
    referee.setPassword(passwordEncoder.encode(dto.getPassword()));
    return Mapper.toRefereeDTO(refereeRepository.save(referee));
  }

  @Transactional
  public RefereeDTO updateReferee(Long id, RefereeDTO dto) {
    Referee existing =
        refereeRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Referee not found: " + id));

    if (dto.getUsername() != null) existing.setUsername(dto.getUsername());
    if (dto.getEmail() != null) existing.setEmail(dto.getEmail());
    if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
      existing.setPassword(passwordEncoder.encode(dto.getPassword()));
    }
    existing.setCertified(dto.isCertified());

    return Mapper.toRefereeDTO(refereeRepository.save(existing));
  }

  public Optional<RefereeDTO> getRefereeById(Long id) {
    return refereeRepository.findById(id).map(Mapper::toRefereeDTO);
  }

  public boolean existsById(Long id) {
    return refereeRepository.existsById(id);
  }

  @Transactional
  public void deleteById(Long id) {
    if (!refereeRepository.existsById(id)) {
      throw new EntityNotFoundException("Referee not found: " + id);
    }
    refereeRepository.deleteById(id);
  }

  public List<RefereeDTO> getAllReferees() {
    return refereeRepository.findAll().stream().map(Mapper::toRefereeDTO).toList();
  }
}
