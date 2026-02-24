package com.ultrachess;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.PieceType;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;

public class GameManager {

    private Store store;
    private WorldBuilder worldBuilder;
    private ChessController chessController;

    public GameManager(Store store, WorldBuilder worldBuilder, ChessController chessController) {
        this.store = store;
        this.worldBuilder = worldBuilder;
        this.chessController = chessController;
    }
    
    public void createGame(CommandSender sender) {
        Player hostPlayer = sender.getServer().getPlayer(sender.getName());

        if (store.getPlayerGame(hostPlayer) != null) {
            ChessErrors.ALREADY_PLAYING.sendTo(hostPlayer);
            return;
        }

        Location chessBoardLocation = hostPlayer.getLocation().clone().add(0, -1, 0);
        UltraChessPlugin.log("Creating game for player " + hostPlayer.getName() + " at location " + chessBoardLocation.toString());
        ChessGame game = new ChessGame(hostPlayer, chessBoardLocation);
        worldBuilder.buildChessBoard(hostPlayer.getLocation().clone());
        store.addGame(game);
        store.addPlayerGame(hostPlayer, game);
    }

    public void joinGame(CommandSender sender, String hostPlayerName) {
        Player player = sender.getServer().getPlayer(sender.getName());
        Player hostPlayer = sender.getServer().getPlayer(hostPlayerName);
        ChessGame game = store.getPlayerGame(hostPlayer);

        if (game == null) {
            ChessErrors.GAME_DOESNT_EXIST.sendTo(hostPlayer);
            return;
        }

        if (game.getBlackPlayer() != null) {
            ChessErrors.GAME_IS_FULL.sendTo(hostPlayer);
            return;
        }
        
        game.setBlackPlayer(player);
        store.addPlayerGame(player, game);
        Player whitePlayer = game.getWhitePlayer();
        chessController.giveControllerItems(player);
        chessController.giveControllerItems(whitePlayer);
        game.setGameStatus(ChessGame.GameStatus.ACTIVE);
    }

    public void resetBoard(CommandSender sender) {
        Player player = sender.getServer().getPlayer(sender.getName());
        ChessGame game = store.getPlayerGame(player);

        if (game == null) {
            ChessErrors.GAME_DOESNT_EXIST.sendTo(player);
            return;
        }

        worldBuilder.deleteBoard(game.getChessBoardLocation());
        worldBuilder.buildChessBoard(game.getChessBoardLocation().clone().add(0, 1, 0));

        game.getBoard().loadFromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
    }

    public void finishGame(CommandSender sender) {
        Player player = sender.getServer().getPlayer(sender.getName());
        ChessGame game = store.getPlayerGame(player);

        if (game == null) {
            ChessErrors.GAME_DOESNT_EXIST.sendTo(player);
            return;
        }

        store.removeGame(game);
    
        worldBuilder.deleteBoard(game.getChessBoardLocation());
    }

    public void makeMove(Player player, Move move) {
        ChessGame game = store.getPlayerGame(player);
        Board board = game.getBoard();
        
        Square enPassantSquare = board.getEnPassant();
        PieceType type = board.getPiece(move.getFrom()).getPieceType();

        char fileFrom = move.getFrom().getFile().toString().charAt(5);
        char fileTo = move.getTo().getFile().toString().charAt(5);

        int delta = fileFrom - fileTo;
        if (delta < 0) delta = -delta;
        UltraChessPlugin.log("fileFrom: " + fileFrom + " fileTo: " + fileTo + "delta: " + delta);

        if (move.getTo().equals(enPassantSquare) && type == PieceType.PAWN) {
            worldBuilder.movePiece(game.getGameId(), move, board.getEnPassantTarget(), null);
        } else if (type == PieceType.KING && delta > 1) {
            String castledRookSquare = "";
            if (fileTo == 'G') castledRookSquare += "H";
            else castledRookSquare += "A";
            if (board.getSideToMove() == Side.BLACK) castledRookSquare += "8";
            else castledRookSquare += "1";
            UltraChessPlugin.log("Rook is at: " + castledRookSquare);
            worldBuilder.movePiece(game.getGameId(), move, null, Square.valueOf(castledRookSquare));
        } else {
            worldBuilder.movePiece(game.getGameId(), move, null, null);
        }
        game.getBoard().doMove(move);
    }

    public void pickPromotion(Player player, Move move) {
        ChessGame game = store.getPlayerGame(player);
        worldBuilder.movePiece(game.getGameId(), move, null, null);
        player.getInventory().clear();
        chessController.givePromotionOptions(player);
    }

    public void makePromotion(Player player, Move move, Piece promotionPiece) {
        ChessGame game = store.getPlayerGame(player);
        worldBuilder.promotePawn(game.getGameId(), move.getTo(), promotionPiece.getPieceType());
        game.getBoard().doMove(move);
        player.getInventory().clear();
        chessController.giveControllerItems(player);
    }
}
