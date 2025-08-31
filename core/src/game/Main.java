package game;

import events.EventBus;
import events.EventStore;
import events.GameEventPublisher;
import events.InMemoryEventStore;

import java.io.IOException;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import service.TerminalOutputService;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws IOException {

        // Initialize the output service
        OutputService outputService = new TerminalOutputService();

        // Initialize the teams
        Team homeTeam = new Team("Home game.Team");
        Team awayTeam = new Team("Away game.Team");
        List<Player> homePlayers = new PlayerReader("homeplayers.json").content;
        for (Player p : homePlayers) {
            if (p.isNativePitcher) {
                homeTeam.addPitcher(Pitcher.FromPlayer(p));
            } else {
                homeTeam.addBatter(Batter.FromPlayer(p));
            }
        }
        List<Player> awayPlayers = new PlayerReader("awayplayers.json").content;
        for (Player p : awayPlayers) {
            if (p.isNativePitcher) {
                awayTeam.addPitcher(Pitcher.FromPlayer(p));
            } else {
                awayTeam.addBatter(Batter.FromPlayer(p));
            }
        }

        Scanner scanner = new Scanner(System.in);

        homeTeam.NumberPlayers();
        outputService.sendStatus(homeTeam.describeTeam());
        scanner.nextLine(); // waits until user presses Enter

        awayTeam.NumberPlayers();
        outputService.sendStatus(awayTeam.describeTeam());
        scanner.nextLine(); // waits until user presses Enter



        EventStore store;
        EventBus bus;
        String gameId = "game-001";

        GameStatsView stats = new GameStatsView();
        GameBattingStatsView battingStatsView = new GameBattingStatsView();
        GamePitchingStatsView pitchingStatsView = new GamePitchingStatsView();

        store = new InMemoryEventStore();
        bus = new EventBus();
        store.append(gameId, List.of());

        bus.subscribe(stats);
        bus.subscribe(battingStatsView);
        bus.subscribe(pitchingStatsView);

        GameEventPublisher publisher = new GameEventPublisher(gameId, store, bus);


        // Initialize the game state with the teams and output service
        GameState gameState = new GameState(homeTeam, awayTeam, 0, outputService, stats, publisher);

        // Initialize the game runner with a delay of 1000 milliseconds (1 second)
        GameRunner gameRunner = new GameRunner(10, gameState, outputService, publisher, stats, new Random(), battingStatsView, pitchingStatsView);

        gameRunner.startGame();

    }
}