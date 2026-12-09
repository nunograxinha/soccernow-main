package pt.ul.fc.css.soccernow.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class ChampionshipDTO {
  private Long id;

  @NotBlank(message = "Championship name is required")
  private String name;

  @NotNull(message = "Start date is required")
  private LocalDate startDate;

  private LocalDate endDate;

  @NotBlank(message = "Format is required")
  private String format; // "LEAGUE" or "KNOCKOUT"

  private Integer completedMatchesCount;
  private Integer upcomingMatchesCount;

  public ChampionshipDTO() {}

  public ChampionshipDTO(
      Long id,
      String name,
      LocalDate startDate,
      LocalDate endDate,
      String format,
      Integer completedMatchesCount,
      Integer upcomingMatchesCount) {
    this.id = id;
    this.name = name;
    this.startDate = startDate;
    this.endDate = endDate;
    this.format = format;
    this.completedMatchesCount = completedMatchesCount;
    this.upcomingMatchesCount = upcomingMatchesCount;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public LocalDate getStartDate() {
    return startDate;
  }

  public void setStartDate(LocalDate startDate) {
    this.startDate = startDate;
  }

  public LocalDate getEndDate() {
    return endDate;
  }

  public void setEndDate(LocalDate endDate) {
    this.endDate = endDate;
  }

  public String getFormat() {
    return format;
  }

  public void setFormat(String format) {
    this.format = format;
  }

  public Integer getCompletedMatchesCount() {
    return completedMatchesCount;
  }

  public void setCompletedMatchesCount(Integer completedMatchesCount) {
    this.completedMatchesCount = completedMatchesCount;
  }

  public Integer getUpcomingMatchesCount() {
    return upcomingMatchesCount;
  }

  public void setUpcomingMatchesCount(Integer upcomingMatchesCount) {
    this.upcomingMatchesCount = upcomingMatchesCount;
  }
}
