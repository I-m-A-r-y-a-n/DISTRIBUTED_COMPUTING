import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class TicTacToeClient {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 1100;
        try (Scanner scanner = new Scanner(System.in)) {
            Registry registry = LocateRegistry.getRegistry(host, port);
            TicTacToeService service =
                    (TicTacToeService) registry.lookup("TicTacToeService");

            System.out.print("Enter your name: ");
            TicTacToeService.PlayerInfo player = service.joinGame(scanner.nextLine());
            System.out.println("Welcome, " + player.name + "! You are " + player.symbol
                    + ". Your opponent is " + player.opponentName + ".");
            System.out.println("Both players are connected. The game has started.");

            TicTacToeService.TicTacToeState state = service.getState(player.id);
            while (!state.gameOver) {
                printBoard(state.board);
                if (state.currentSymbol == player.symbol) {
                    System.out.print("Your move (1-9): ");
                    int cell = readCell(scanner) - 1;
                    if (state.board[cell] != '\0') {
                        System.out.println("That cell is already occupied.");
                        continue;
                    }
                    state = service.makeMove(player.id, cell);
                } else {
                    System.out.println("Waiting for " + player.opponentName + "...");
                    state = service.awaitState(player.id, state.version);
                }
            }

            printBoard(state.board);
            if (state.draw) {
                System.out.println("The game is a draw.");
            } else if (state.winner == player.symbol) {
                System.out.println("You win!");
            } else {
                System.out.println(player.opponentName + " wins.");
            }
        } catch (Exception e) {
            System.err.println("Tic-Tac-Toe client error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static int readCell(Scanner scanner) {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                int cell = Integer.parseInt(input);
                if (cell >= 1 && cell <= 9) {
                    return cell;
                }
            } catch (NumberFormatException ignored) {
                // Prompt again for non-numeric input.
            }
            System.out.print("Enter a number from 1 to 9: ");
        }
    }

    private static void printBoard(char[] board) {
        System.out.println();
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                int cell = row * 3 + column;
                char value = board[cell] == '\0' ? (char) ('1' + cell) : board[cell];
                System.out.print(" " + value + " ");
                if (column < 2) {
                    System.out.print("|");
                }
            }
            System.out.println();
            if (row < 2) {
                System.out.println("---+---+---");
            }
        }
        System.out.println();
    }
}
