package pt.ul.fc.css.soccernow.enums;

public enum MatchStatus {
  SCHEDULED("Scheduled"),
  IN_PROGRESS("In Progress"),
  FINISHED("Finished"),
  CANCELLED("Cancelled"),
  POSTPONED("Postponed");

  private final String displayName;

  MatchStatus(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }

  public boolean allowsTeamChanges() {
    return this == SCHEDULED || this == POSTPONED;
  }

  public boolean allowsResultRecording() {
    return this == IN_PROGRESS || this == FINISHED;
  }

  public boolean isCompleted() {
    return this == FINISHED;
  }

  public boolean isActive() {
    return this == SCHEDULED || this == IN_PROGRESS || this == POSTPONED;
  }

  @Override
  public String toString() {
    return displayName;
  }
}
