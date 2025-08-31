package game;

import events.Events;
import events.GameEventPublisher;
import events.eventTypes.HitType;
import events.eventTypes.OutType;
import events.eventTypes.ScoreCause;
import events.eventTypes.SubjectType;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;


public class GameRunner {
    // Represents the main class to run the baseball game simulation.
    // it should use timers to provide short delays between actions
    // and random events to simulate a real game.

    private int delayMillis;
    private GameState gameState; // The current state of the game
    private OutputService outputService; // Service to output game status

    private int numDelays;

    private final Random rng;
    private final Queue<Runnable> eventQueue = new LinkedList<>();
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    private final GameEventPublisher events;
    private final GameStatsView stats;
    private final GameBattingStatsView battingStatsView;
    private final GamePitchingStatsView pitchingStatsView;


    public GameRunner(int delayMillis, GameState gameState, OutputService outputService, GameEventPublisher events, GameStatsView stats, Random rng, GameBattingStatsView battingStatsView, GamePitchingStatsView pitchingStatsView) {
        this.delayMillis = delayMillis;
        this.gameState = gameState;
        this.outputService = outputService;
        this.rng = rng;
        this.numDelays = 0;
        this.events = events;
        this.stats = stats;
        this.battingStatsView = battingStatsView;
        this.pitchingStatsView = pitchingStatsView;


        // provide an update to the output service saying the game has started
        outputService.sendStatus("### Game started between " + gameState.getHomeTeam().getName()
                + " and " + gameState.getAwayTeam().getName() + ".");
    }

    // Fluent step registration
    public GameRunner then(Runnable action) {
        eventQueue.add(action);
        return this;
    }

    // Starts execution of queued events
    public void start() {
        scheduleNext();
    }

    private void scheduleNext() {
        Runnable next = eventQueue.poll();
        if (next != null) {
            executor.schedule(() -> {
                next.run();
                scheduleNext();
            }, delayMillis, TimeUnit.MILLISECONDS);
            this.numDelays++;
        } else {
            executor.shutdown();
            outputService.sendStatus("### Game simulation complete." +
                    " Total delays: " + numDelays + ".");
            outputService.sendStatus("### Final Stats: " + stats.toString());
            outputService.sendStatus("### Batting Stats: ");
            outputService.sendStatus(battingStatsView.toString());
            outputService.sendStatus("### Pitching Stats: ");
            outputService.sendStatus(pitchingStatsView.toString());


            Scanner sc = new Scanner(System.in);
            System.out.print("Enter output filename: ");
            String filename = sc.nextLine().trim();

            System.out.println("Saving to: " + filename + "_batting.csv");
            battingStatsView.writeCsv(java.nio.file.Paths.get(filename+"_batting.csv"));

            System.out.println("Saving to: " + filename + "_pitching.csv");
            pitchingStatsView.writeCsv(java.nio.file.Paths.get(filename+"_pitching.csv"));

            sc.close();
        }
    }

    public void startGame() {

        // Kick off the first state print
        then(this::printState)
                .then(this::simulatePitch)
                .then(this::checkInning)
                .then(this::checkGameOver)
                .start();

    }

    private void checkGameOver() {
        // Check if the game is over and print the final score
        if (gameState.isGameOver) {
            outputService.sendStatus("### Game Over! Final Score: "
                    + gameState.getHomeTeam().getName() + " " + gameState.homeScore + " - "
                    + gameState.getAwayTeam().getName() + " " + gameState.awayScore);
        } else {
            // Queue the next cycle
            then(this::printState)
                    .then(this::simulatePitch)
                    .then(this::checkInning)
                    .then(this::checkGameOver);
        }
    }

    private void checkInning() {
        // Check if the current inning is over and switch teams if necessary
        gameState.checkInningsEndAndSwitchIfAppropriate();
    }

    private void printState() {
        // Print the current state of the game using the gameState's output service
        gameState.currentStateOutput();
    }

    private int calculateRbisForHit(HitType hitType) {
        switch (hitType){
            case SINGLE -> {
                int rbi = 0;
                if (gameState.isBaseOccupied(2)){
                    rbi +=1;
                }
                return rbi;
            }
            case DOUBLE -> {
                int rbi = 0;
                if (gameState.isBaseOccupied(2)){
                    rbi +=1;
                }
                if (gameState.isBaseOccupied(1)){
                    rbi +=1;
                }
                return rbi;
            }
            case TRIPLE -> {
                int rbi = 0;
                if (gameState.isBaseOccupied(2)){
                    rbi +=1;
                }
                if (gameState.isBaseOccupied(1)){
                    rbi +=1;
                }
                if (gameState.isBaseOccupied(0)){
                    rbi +=1;
                }
                return rbi;
            }
            case HOME_RUN -> {
                int rbi = 1;
                if (gameState.isBaseOccupied(2)){
                    rbi +=1;
                }
                if (gameState.isBaseOccupied(1)){
                    rbi +=1;
                }
                if (gameState.isBaseOccupied(0)){
                    rbi +=1;
                }
                return rbi;
            }
            default -> {
                return 0;
            }
        }
    }

    private void simulatePitch() {
        int pitchRoll = rng.nextInt(100);              // 0–99
        OutputService out = this.outputService;
        /* ------------------------------------------------------------------ */
        /* -------------------------  STRIKE branch  ------------------------ */
        /* ------------------------------------------------------------------ */
        if (pitchRoll < 43) {
            boolean isFoul = pitchRoll >= 25;                    // 10 % are fouls
            if (isFoul) {
                out.sendStatus("Foul ball!");
                if (gameState.strikes < 2) gameState.strikes++;
                return;
            }

            out.sendStatus("Strike!");
            gameState.strikes++;
            if (gameState.strikes >= 3) {
                out.sendStatus("Strikeout!");
                events.emit(Events.OutRecorded(gameState.getCurrentBatter(), gameState.getCurrentPitcher(), SubjectType.BATTER, OutType.STRIKEOUT));
                resetCount();
                gameState.outs++;
                gameState.nextBatter();
            }
            return;
        /* ------------------------------------------------------------------ */
        /* --------------------------  BALL branch  ------------------------- */
        /* ------------------------------------------------------------------ */
        } else if (pitchRoll < 75) {
            out.sendStatus("Ball.");
            this.gameState.balls++;
            if (this.gameState.balls >= 4) {
                out.sendStatus("Walk!");
                events.emit(Events.WalkIssued(gameState.getCurrentBatter(), gameState.getCurrentPitcher()));
                resetCount();
                // advance the runners
                this.gameState.advanceRunnersWalk();
                this.gameState.nextBatter();
            }
        /* ------------------------------------------------------------------ */
        /* ------------------------  CONTACT branch  ------------------------ */
        /* ------------------------------------------------------------------ */
        } else {
            resetCount();
            int contactRoll = rng.nextInt(100);            // 0–99

            if (contactRoll < 60) {                        // ~60 % of contacts are outs
                out.sendStatus("Hit ball - Out!");
                events.emit(Events.OutRecorded(gameState.getCurrentBatter(), gameState.getCurrentPitcher(), SubjectType.BATTER, OutType.CONTACT));
                gameState.outs++;
                gameState.nextBatter();
                return;
            }
            String hitLabel;
            if (contactRoll < 86) {                        // 26 % single
                out.sendStatus("Single!");
                events.emit(Events.BallInPlay(gameState.getCurrentBatter(), gameState.getCurrentPitcher(), SubjectType.BATTER, HitType.SINGLE, calculateRbisForHit(HitType.SINGLE)));
                gameState.advanceRunners(1, ScoreCause.HIT);
            } else if (contactRoll < 96) {                 // 10 % double
                out.sendStatus("Double!");
                events.emit(Events.BallInPlay(gameState.getCurrentBatter(), gameState.getCurrentPitcher(), SubjectType.BATTER, HitType.DOUBLE, calculateRbisForHit(HitType.DOUBLE)));
                gameState.advanceRunners(2, ScoreCause.HIT);
            } else if (contactRoll < 98) {                 // 2 % triple
                out.sendStatus("Triple!");
                events.emit(Events.BallInPlay(gameState.getCurrentBatter(), gameState.getCurrentPitcher(), SubjectType.BATTER, HitType.TRIPLE, calculateRbisForHit(HitType.TRIPLE)));
                gameState.advanceRunners(3, ScoreCause.HIT);
            } else {                                       // 2 % home run
                out.sendStatus("Home Run!");
                events.emit(Events.BallInPlay(gameState.getCurrentBatter(), gameState.getCurrentPitcher(), SubjectType.BATTER, HitType.HOME_RUN, calculateRbisForHit(HitType.HOME_RUN)));
                gameState.advanceRunners(4, ScoreCause.HIT);
            }

            this.gameState.nextBatter(); // regardless of hit outcome, we advance to the next batter
        }
    }
    private void resetCount() {
        gameState.balls = 0;
        gameState.strikes = 0;
    }
}
