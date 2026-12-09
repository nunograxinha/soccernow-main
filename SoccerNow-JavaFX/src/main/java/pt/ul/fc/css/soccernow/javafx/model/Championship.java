package pt.ul.fc.css.soccernow.javafx.model;

import java.time.LocalDate;

public class Championship {
  private final Long id;
  private final String name;
  private LocalDate startDate;
  private LocalDate endDate;
  private String format;

  public Championship(Long id, String name) {
    this.id = id;
    this.name = name;
  }

  public Championship(Long id, String name, LocalDate startDate, LocalDate endDate, String format) {
    this.id = id;
    this.name = name;
    this.startDate = startDate;
    this.endDate = endDate;
    this.format = format;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public LocalDate getStartDate() {
    return startDate;
  }

  public LocalDate getEndDate() {
    return endDate;
  }

  public String getFormat() {
    return format;
  }

  @Override
  public String toString() {
    return name;
  }
}
