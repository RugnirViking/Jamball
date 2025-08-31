package game;

import events.Events;
import events.GameEventPublisher;
import events.eventTypes.ScoreCause;

import java.util.List;

public class GameState {
    /**
     * Represents the current state of the baseball game.
     * This class holds the current inning, the number of outs, the current batter,
     * the current team at bat, the score for both teams, and the number of balls and strikes.
     * and the score for both
     * teams. It provides methods to update the game state, such as incrementing the inning
     * or updating the score, and to retrieve the current state of the game.
     *
     * a simple primer on baseball:
     * In baseball, a game is divided into innings, with each inning consisting of two halves:
     * the top half and the bottom half. Each team gets a chance to bat in each half-inning.
     * The game continues until nine innings are completed, or until the score is no longer tied
     * after the ninth inning, at which point extra innings may be played to determine a winner.
     *
     * an inning consists of a team batting until three outs are made, at which point the teams switch roles (and
     * the half inning ends). The game starts with the home team batting first, and the away team batting second.
     *
     * an at-bat consists of a player facing a pitcher, with the goal of hitting the ball and reaching base.
     * The player can hit the ball, strike out, or walk. A player can also
     * hit a home run, which allows them to score a run by running around all four
     * bases and returning to home plate.
     *
     * a player can also attempt to steal a base, which means they try to advance to the next base while the pitcher is pitching.
     * If the player is successful, they are safe at the base. If they are caught
     * stealing, they are out.
     *
     * a ball is a pitch that is not in the strike zone and is not swung at by the batter.
     * A strike is a pitch that is in the strike zone and is either swung at and missed by the batter,
     * or is not swung at but is in the strike zone. A hit is when the batter makes contact with the ball and it is in play.
     * A home run is when the batter hits the ball out of the park, allowing them to run around all four
     * bases and score a run.
     *
     * when there are four balls, the batter is awarded a walk and can advance to first base.
     * when there are three strikes, the batter is out and the next batter comes up to bat.
     *
     * a run is scored when a player successfully reaches home plate after touching all four bases in order.
     */
    private int inning;
    private boolean isTopOfInning; // true if it's the top half of the inning (so home team bats), false if it's the bottom half
    int outs;
    public Batter currentBatter;
    private Pitcher currentPitcher;
    public Team currentTeamAtBat; // needs a getter that references the inning status and the home/away team
    private Team homeTeam;
    private Team awayTeam;
    public int homeScore;
    public int awayScore;
    int balls;
    int strikes;
    public boolean isGameOver;
    private boolean isExtraInning;
    public int pitcherIndex;

    private GameStatsView stats;
    private final GameEventPublisher events;

    public Team getCurrentTeamAtBat() {
        return isTopOfInning ? awayTeam : homeTeam; // returns the team currently at bat based on the inning status
    }

    public Batter getCurrentBatter() {
        return currentBatter; // returns the current batter
    }
    public Pitcher getCurrentPitcher() {
        return currentPitcher; // returns the current pitcher
    }

    public int getInning() {
        return inning; // returns the current inning
    }

    public boolean isTopOfInning() {
        return isTopOfInning; // returns true if it's the top half of the inning
    }

    public Team getHomeTeam() {
        return homeTeam; // returns the home team
    }
    public Team getAwayTeam() {
        return awayTeam; // returns the away team
    }

    private List<Base> bases; // represents the bases on the field, can be used to track runners on base

    public OutputService outputService;

    public GameState(Team homeTeam, Team awayTeam, int pitcherIndex, OutputService outputService, GameStatsView stats, GameEventPublisher events) {
        this.inning = 1;
        this.isTopOfInning = true; // starts with the home team batting
        this.outs = 0;
        this.currentTeamAtBat = homeTeam; // starts with the home team at bat
        this.homeTeam = homeTeam;
        this.homeTeam.currentBatterIndex = 0;
        this.awayTeam = awayTeam;
        this.awayTeam.currentBatterIndex = 0;
        this.events = events;

        this.bases = List.of(new Base(), new Base(), new Base()); // initialize bases
        // bases[0] is first base, bases[1] is second base, bases[2] is third base
        // bases[3] would be home plate, but we don't need to track it as a separate base

        this.homeScore = 0;
        this.awayScore = 0;
        this.balls = 0;
        this.strikes = 0;
        this.isGameOver = false;
        this.isExtraInning = false;
        this.outputService = outputService;
        this.currentBatter = homeTeam.batterPlayers.get(this.homeTeam.currentBatterIndex);
        this.currentPitcher = awayTeam.pitcherPlayers.get(pitcherIndex % awayTeam.pitcherPlayers.size());
        this.pitcherIndex = pitcherIndex;
        this.stats = stats;
    }

    public void checkInningsEndAndSwitchIfAppropriate() {
        if (outs >= 3) {
            // first check if the game is over
            if (inning >= 9 && homeScore != awayScore && !isTopOfInning) {
                isGameOver = true; // game ends if we are in the 9th inning (or more) and the scores are not tied
                return;
            }
            if (inning >= 9) {
                isExtraInning = true; // mark that we are in extra innings
            }
            if (isExtraInning && inning > 9 && homeScore > awayScore && !isTopOfInning) {
                isGameOver = true; // game ends if we are in extra innings and the home team is ahead after the bottom of the inning
                return;
            }
            outs = 0;
            balls = 0;
            strikes = 0;

            // clear the bases
            for (Base base : bases) {
                base.occupiedBy = null;
            }

            if (!isTopOfInning) {
                inning++; // increment inning only when switching to the bottom half
            }
            isTopOfInning = !isTopOfInning; // switch to the other half of the inning
            // switch pitchers between innings

            if (isTopOfInning) {
                currentPitcher = awayTeam.pitcherPlayers.get(pitcherIndex % awayTeam.pitcherPlayers.size());
            } else {
                currentPitcher = homeTeam.pitcherPlayers.get(pitcherIndex % homeTeam.pitcherPlayers.size());
            }
            // switch teams if we are at the bottom of the inning
            currentTeamAtBat = isTopOfInning ? homeTeam : awayTeam;
            // update the current batter to the next player in the lineup
            int nextBatterIndex = (currentTeamAtBat.currentBatterIndex + 1) % currentTeamAtBat.batterPlayers.size();
            currentTeamAtBat.currentBatterIndex = nextBatterIndex;
            currentBatter = currentTeamAtBat.batterPlayers.get(nextBatterIndex);
        }
    }

    public void updateScore(int runs) {
        if (isTopOfInning) {
            homeScore += runs;
        } else {
            awayScore += runs;
        }
    }

    public void currentStateOutput() {
        // build a series of strings that represent the current state of the game.
        // Represent outs/balls/strikes as dots and dashes.
        // Represent score as two numbers separated by a colon.
        // represent bases using ascii art, with the bases represented as a diamond shape.

        StringBuilder sb = new StringBuilder();
        sb.append("Inning: ").append(inning).append(isTopOfInning ? " (Top Half)" : " (Bottom Half)").append("\n");
        sb.append("game.Pitcher: ").append(currentPitcher.name).append("\n");
        sb.append("at Bat: ").append(currentTeamAtBat.name).append("\n");
        sb.append("game.Batter: ").append(currentBatter.name).append("\n");
        sb.append("Score: ").append(homeTeam.name).append(" ").append(homeScore)
          .append(" : ").append(awayTeam.name).append(" ").append(awayScore).append("\n");
        sb.append("Status: ").append("o".repeat(outs)).append("-".repeat(3-outs))
            .append(" | ").append("b".repeat(balls)).append("-".repeat(4-balls))
            .append(" | ").append("s".repeat(strikes)).append("-".repeat(3-strikes)).append("\n");

        sb.append("░░"+ (this.bases.get(1).isOccupied() ? "■" : "□") + "░░").append("\n")
                .append("░/░\\░").append("\n")
                .append((this.bases.get(2).isOccupied() ? "■" : "□") + "░■░"+ (this.bases.get(0).isOccupied() ? "■" : "□")).append("\n")
                .append("░\\░/░").append("\n")
                .append("░░■░░").append("\n");


        this.outputService.sendStatus(sb.toString());
    }

    public Boolean isBaseOccupied(int baseIndex) {
        if (baseIndex < 0 || baseIndex >= bases.size()) {
            throw new IllegalArgumentException("Base index must be between 0 and " + (bases.size() - 1));
        }
        return bases.get(baseIndex).isOccupied(); // returns true if the specified base is occupied, false otherwise
    }

    public Batter getRunnerOnBase(int baseIndex) {
        if (baseIndex < 0 || baseIndex >= bases.size()) {
            throw new IllegalArgumentException("Base index must be between 0 and " + (bases.size() - 1));
        }
        return bases.get(baseIndex).occupiedBy; // returns the batter on the specified base, or null if the base is unoccupied
    }

    public void nextBatter() {
        // Advance to the next batter in the current team
        int nextBatterIndex = (currentTeamAtBat.currentBatterIndex + 1) % currentTeamAtBat.batterPlayers.size();
        currentTeamAtBat.currentBatterIndex = nextBatterIndex;
        currentBatter = currentTeamAtBat.batterPlayers.get(nextBatterIndex);
        events.emit(Events.AtBatStarted(currentBatter, currentPitcher));
    }

    public void advanceRunners(int steps, ScoreCause cause) {
        /* ---- 1. Move existing base-runners (back-to-front) ---- */
        for (int from = bases.size() - 1; from >= 0; from--) {
            Base base = bases.get(from);
            if (!base.isOccupied()) continue;

            Batter runner = base.occupiedBy;
            base.occupiedBy = null;                     // vacate current base
            moveRunner(runner, from + steps, cause);           // send him ahead
        }

        /* ---- 2. Move the batter himself ---- */
        if (currentBatter != null) {
            moveRunner(currentBatter, steps - 1, cause);       // −1 because batter starts “before” first
            currentBatter = null;                       // caller will set the next batter
        }
    }

    public void advanceRunnersWalk() {
        // Will the presence of the batter on 1st force anyone?
        boolean firstOccupied = bases.getFirst().isOccupied();
        if (firstOccupied) {
            // 3rd base runner is only forced if 2nd is occupied
            if (bases.get(2).isOccupied() && bases.get(1).isOccupied()) {
                Batter r3 = bases.get(2).occupiedBy;
                bases.get(2).occupiedBy = null;
                moveRunner(r3, 3, ScoreCause.WALK); // dest >= bases.size() -> scores
            }

            // 2nd base runner is forced only if 1st is occupied
            if (bases.get(1).isOccupied()) {
                Batter r2 = bases.get(1).occupiedBy;
                bases.get(1).occupiedBy = null;
                moveRunner(r2, 2, ScoreCause.WALK); // to 3rd
            }

            // 1st base runner is always forced (since batter will take 1st)
            Batter r1 = bases.get(0).occupiedBy;
            bases.get(0).occupiedBy = null;
            moveRunner(r1, 1, ScoreCause.WALK); // to 2nd
        }

        // Now place the batter on 1st
        if (currentBatter != null) {
            moveRunner(currentBatter, 0, ScoreCause.WALK); // to 1st
            currentBatter = null;         // caller will advance lineup
        }
    }

    private void moveRunner(Batter runner, int dest, ScoreCause cause) {
        if (dest >= bases.size()) {            // touched (or passed) 3rd → scores
            updateScore(1);
            events.emit(Events.RunScored(runner, isTopOfInning ? homeTeam : awayTeam, currentPitcher, cause));
            return;
        }

        Base target = bases.get(dest);
        if (!target.isOccupied()) {
            target.occupiedBy = runner;
        } else {
            // Collision should be impossible in a rule-correct game, but we guard anyway.
            outs++;
            outputService.sendStatus(runner.name + " is out: base already occupied.");
        }
    }

}

