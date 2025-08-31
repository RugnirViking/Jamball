package events.eventTypes;

import game.Batter;
import game.Pitcher;
import game.Team;

import java.time.Instant;

public record OutRecorded(String gameId, long sequence, Instant occurredAt,
                          Batter batter, Pitcher pitcher, SubjectType subjectType, OutType outType) implements GameEvent {}
