package com.ultrachess;

import java.util.UUID;

import org.bukkit.entity.Player;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;

public class ChessGame {
    private final UUID gameId;
    private final Player whitePlayer;
    private final Player blackPlayer;
    private final Board board;
    private Side currentTurn = Side.WHITE;
    private GameStatus status = GameStatus.ACTIVE;
    
    public ChessGame(Player whitePlayer, Player blackPlayer) {
        this.gameId = UUID.randomUUID();
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;
        this.board = new Board();
    }

    public UUID getGameId() {
        return gameId;
    }
    
    public enum GameStatus {
        ACTIVE, CHECK, CHECKMATE, STALEMATE, DRAW
    }
}
