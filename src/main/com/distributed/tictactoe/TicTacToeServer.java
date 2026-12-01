import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class TicTacToeServer {
    private static final class Game extends UnicastRemoteObject implements TicTacToeService {
        private final Map<String, PlayerInfo> players = new LinkedHashMap<>();
        private final char[] board = new char[9];
        private char currentSymbol;
        private char winner;
        private boolean draw;
        private boolean started;
        private boolean gameOver;
        private long version;

        Game() throws RemoteException {
            super();
        }

        @Override
        public synchronized PlayerInfo joinGame(String name) throws RemoteException {
            if (players.size() >= 2) {
                throw new RemoteException("This game already has two players.");
            }

            String playerName = name == null || name.trim().isEmpty()
                    ? "Player " + (players.size() + 1)
                    : name.trim();
            char symbol = players.isEmpty()
                    ? (ThreadLocalRandom.current().nextBoolean() ? 'X' : 'O')
                    : opposite(players.values().iterator().next().symbol);
            PlayerInfo player = new PlayerInfo(
                    UUID.randomUUID().toString(), playerName, null, symbol);
            players.put(player.id, player);
            System.out.println(player.name + " joined; waiting for another player.");

            if (players.size() == 2) {
                PlayerInfo[] joinedPlayers = players.values().toArray(new PlayerInfo[0]);
                replacePlayer(joinedPlayers[0], joinedPlayers[1].name);
                replacePlayer(joinedPlayers[1], joinedPlayers[0].name);
                currentSymbol = joinedPlayers[0].symbol;
                started = true;
                version++;
                notifyAll();
                System.out.println("Both players joined. Game started.");
            } else {
                while (!started) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new RemoteException("Interrupted while waiting for the second player.", e);
                    }
                }
            }

            return players.get(player.id);
        }

        @Override
        public synchronized TicTacToeState getState(String playerId) throws RemoteException {
            requirePlayer(playerId);
            return snapshot();
        }

        @Override
        public synchronized TicTacToeState awaitState(String playerId, long knownVersion)
                throws RemoteException {
            requirePlayer(playerId);
            while (version == knownVersion && !gameOver) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RemoteException("Interrupted while waiting for the next move.", e);
                }
            }
            return snapshot();
        }

        @Override
        public synchronized TicTacToeState makeMove(String playerId, int cell)
                throws RemoteException {
            PlayerInfo player = requirePlayer(playerId);
            if (!started || gameOver) {
                throw new RemoteException("The game is not accepting moves.");
            }
            if (player.symbol != currentSymbol) {
                throw new RemoteException("It is not your turn.");
            }
            if (cell < 0 || cell >= board.length || board[cell] != '\0') {
                throw new RemoteException("Choose an empty cell from 1 to 9.");
            }

            board[cell] = player.symbol;
            winner = hasWon(player.symbol) ? player.symbol : '\0';
            draw = winner == '\0' && isBoardFull();
            gameOver = winner != '\0' || draw;
            if (!gameOver) {
                currentSymbol = opposite(currentSymbol);
            }
            version++;
            notifyAll();
            return snapshot();
        }

        private void replacePlayer(PlayerInfo oldPlayer, String opponentName) {
            players.put(oldPlayer.id, new PlayerInfo(
                    oldPlayer.id, oldPlayer.name, opponentName, oldPlayer.symbol));
        }

        private PlayerInfo requirePlayer(String playerId) throws RemoteException {
            PlayerInfo player = players.get(playerId);
            if (player == null) {
                throw new RemoteException("Unknown player.");
            }
            return player;
        }

        private TicTacToeState snapshot() {
            return new TicTacToeState(
                    board, currentSymbol, winner, draw, gameOver, version);
        }

        private boolean hasWon(char symbol) {
            int[][] lines = {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
                {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
                {0, 4, 8}, {2, 4, 6}
            };
            for (int[] line : lines) {
                if (board[line[0]] == symbol
                        && board[line[1]] == symbol
                        && board[line[2]] == symbol) {
                    return true;
                }
            }
            return false;
        }

        private boolean isBoardFull() {
            for (char cell : board) {
                if (cell == '\0') {
                    return false;
                }
            }
            return true;
        }

        private static char opposite(char symbol) {
            return symbol == 'X' ? 'O' : 'X';
        }
    }

    public static void main(String[] args) {
        try {
            int port = args.length > 0 ? Integer.parseInt(args[0]) : 1100;
            Registry registry = LocateRegistry.createRegistry(port);
            Game game = new Game();
            registry.rebind("TicTacToeService", game);
            System.out.println("Tic-Tac-Toe server is ready on port " + port
                    + "; waiting for two players.");
        } catch (Exception e) {
            System.err.println("Could not start the Tic-Tac-Toe server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
