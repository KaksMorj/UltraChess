package com.ultrachess.game;

import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;

public class ChessGame {
    private final UUID gameId;
    private Player whitePlayer;
    private Player blackPlayer;
    private final Board board;
    private GameStatus status;
    private Move promotionMove;
    private Move previousMove;
    Location chessBoardLocation;
    
    public ChessGame(Player hostPlayer, Location chessBoardLocation) {
        this.gameId = UUID.randomUUID();
        this.whitePlayer = hostPlayer;
        this.chessBoardLocation = chessBoardLocation;
        this.board = new Board();
        this.status = GameStatus.CREATED;
    }

    public UUID getGameId() {
        return gameId;
    }

    public Player getWhitePlayer() {
        return whitePlayer;
    }

    public Player getBlackPlayer() {
        return blackPlayer;
    }

    public Board getBoard() {
        return board;
    }

    public GameStatus getStatus() {
        return status;
    }

    public Location getChessBoardLocation() {
        return chessBoardLocation;
    }

    public Move getPromotionMove() {
        return promotionMove;
    }

    public Move getPreviousMove() {
        return previousMove;
    }

    public void setBlackPlayer(Player blackPlayer) {
        this.blackPlayer = blackPlayer;
        this.status = GameStatus.ACTIVE;
    }

    public void setPromotionMove(Move promotionMove) {
        this.promotionMove = promotionMove;
    }

    public void setGameStatus(GameStatus status) {
        this.status = status;
    }

    public void setPreviousMove(Move previousMove) {
        this.previousMove = previousMove;
    }

    public enum GameStatus {
        CREATED, ACTIVE, FINISHED
    }
}
