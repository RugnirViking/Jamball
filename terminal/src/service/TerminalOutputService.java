package service;

import game.OutputService;

public class TerminalOutputService implements OutputService {
    /**
     * Represents a service for outputting game status to the terminal.
     * This class implements the game.OutputService interface and provides a method to send the current status of the game.
     */
    public void sendStatus(String status) {
        // Print the status to the terminal
        //System.out.println(status);

        // new implementation with terminal color support
        String coloredStatus = "\u001B[32m" + status + "\u001B[0m"; // Green text
        System.out.println(coloredStatus);


        // Optionally, you can add more formatting or colors as needed
        // For example, to print in red, you can use "\u001B[31m" for red text
        // System.out.println("\u001B[31m" + status + "\u001B[0m"); // Red text

    }
}