import java.rmi.Remote;
import java.rmi.RemoteException;
import java.io.Serializable;

public interface TicTacToeService extends Remote {
    PlayerInfo joinGame(String name) throws RemoteException;

    TicTacToeState getState(String playerId) throws RemoteException;

    TicTacToeState awaitState(String playerId, long knownVersion) throws RemoteException;

    TicTacToeState makeMove(String playerId, int cell) throws RemoteException;

    final class PlayerInfo implements Serializable {
        private static final long serialVersionUID = 1L;

        public final String id;
        public final String name;
        public final String opponentName;
        public final char symbol;

        public PlayerInfo(String id, String name, String opponentName, char symbol) {
            this.id = id;
            this.name = name;
            this.opponentName = opponentName;
            this.symbol = symbol;
        }
    }

    final class TicTacToeState implements Serializable {
        private static final long serialVersionUID = 1L;

        public final char[] board;
        public final char currentSymbol;
        public final char winner;
        public final boolean draw;
        public final boolean gameOver;
        public final long version;

        public TicTacToeState(
                char[] board,
                char currentSymbol,
                char winner,
                boolean draw,
                boolean gameOver,
                long version) {
            this.board = board.clone();
            this.currentSymbol = currentSymbol;
            this.winner = winner;
            this.draw = draw;
            this.gameOver = gameOver;
            this.version = version;
        }
    }
}
