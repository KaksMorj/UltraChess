package com.ultrachess.game;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.PieceType;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import com.ultrachess.UltraChessPlugin;
import com.ultrachess.error.ChessErrors;
import com.ultrachess.store.Store;
import com.ultrachess.structure.LocationHelper;
import com.ultrachess.structure.WorldBuilder;
import com.ultrachess.visualization.VisualizationManager;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;

public class GameManager {

    private Store store;
    private WorldBuilder worldBuilder;
    private ChessController chessController;
    private VisualizationManager visualizationManager;

    public GameManager(Store store, WorldBuilder worldBuilder, ChessController chessController, VisualizationManager visualizationManager) {
        this.store = store;
        this.worldBuilder = worldBuilder;
        this.chessController = chessController;
        this.visualizationManager = visualizationManager;
    }
    
    public void createGame(CommandSender sender, String invitedPlayerName) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return;
        }

        Player hostPlayer = (Player) sender;

        if (store.getPlayerGame(hostPlayer) != null) {
            ChessErrors.ALREADY_PLAYING.sendTo(hostPlayer);
            return;
        }

        Location chessBoardLocation = hostPlayer.getLocation().clone().add(0, -1, 0);

        if (worldBuilder.isIntersecting(chessBoardLocation)) {
            ChessErrors.INTERSECTING.sendTo(hostPlayer);
            return;
        }

        UltraChessPlugin.log("Creating game for player " + hostPlayer.getName() + " at location " + chessBoardLocation.toString());
        ChessGame game = new ChessGame(hostPlayer, chessBoardLocation);
        worldBuilder.buildChessBoard(hostPlayer.getLocation().clone());
        store.addGame(game);
        store.addPlayerGame(hostPlayer, game);

        sendJoinInvites(hostPlayer, game, invitedPlayerName);
    }

    public void joinGame(CommandSender sender, String gameSelector) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return;
        }

        Player player = (Player) sender;
        ChessGame game = resolveGame(gameSelector);

        if (game == null) {
            ChessErrors.GAME_DOESNT_EXIST.sendTo(player);
            return;
        }

        if (game.getBlackPlayer() != null) {
            ChessErrors.GAME_IS_FULL.sendTo(player);
            return;
        }

        if (store.getPlayerGame(player) != null && player != game.getWhitePlayer()) {
            ChessErrors.ALREADY_PLAYING.sendTo(player);
            return;
        }
        
        game.setBlackPlayer(player);
        store.addPlayerGame(player, game);
        Player whitePlayer = game.getWhitePlayer();
        chessController.giveControllerItems(player);
        chessController.giveControllerItems(whitePlayer);
        game.setGameStatus(ChessGame.GameStatus.ACTIVE);
        teleportPlayersToBoard(game);

        visualizationManager.sendGameTitle(player, VisualizationManager.TitleType.GAME_START, "Black");
        visualizationManager.sendGameTitle(whitePlayer, VisualizationManager.TitleType.GAME_START, "White");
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

        Player white = game.getWhitePlayer();
        Player black = game.getBlackPlayer();

        if (game.getBoard().isKingAttacked()) {
            if (player == white) {
                visualizationManager.sendGameTitle(black, VisualizationManager.TitleType.CHECK);
            } else {
                visualizationManager.sendGameTitle(white, VisualizationManager.TitleType.CHECK);
            }
        }

        if (game.getBoard().isMated()) {
            String winner = "Black";
            if (game.getBoard().getSideToMove() == Side.BLACK) winner = "White";  
            visualizationManager.sendGameTitle(black, VisualizationManager.TitleType.CHECKMATE, winner);
            visualizationManager.sendGameTitle(white, VisualizationManager.TitleType.CHECKMATE, winner);
        }

        if (game.getBoard().isStaleMate()) {
            visualizationManager.sendGameTitle(black, VisualizationManager.TitleType.STALEMATE);
            visualizationManager.sendGameTitle(white, VisualizationManager.TitleType.STALEMATE);
        }

        if (game.getBoard().isRepetition()) {
            visualizationManager.sendGameTitle(black, VisualizationManager.TitleType.REPETITION);
            visualizationManager.sendGameTitle(white, VisualizationManager.TitleType.REPETITION);
        }

        if (game.getBoard().isInsufficientMaterial()) {
            visualizationManager.sendGameTitle(black, VisualizationManager.TitleType.INSUFFICIENT);
            visualizationManager.sendGameTitle(white, VisualizationManager.TitleType.INSUFFICIENT);
        }

        if (game.getBoard().getHalfMoveCounter() >= 100) {
            visualizationManager.sendGameTitle(black, VisualizationManager.TitleType.DRAW);
            visualizationManager.sendGameTitle(white, VisualizationManager.TitleType.DRAW);
        }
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

    private ChessGame resolveGame(String gameSelector) {
        if (gameSelector == null || gameSelector.isBlank()) {
            return null;
        }

        try {
            UUID gameId = UUID.fromString(gameSelector);
            return store.getGame(gameId);
        } catch (IllegalArgumentException ignored) {
        }

        Player hostPlayer = Bukkit.getPlayerExact(gameSelector);
        if (hostPlayer == null) {
            return null;
        }

        return store.getPlayerGame(hostPlayer);
    }

    private void sendJoinInvites(Player hostPlayer, ChessGame game, String invitedPlayerName) {
        String joinCommand = "/joingame " + game.getGameId();
        Component invite = buildInviteMessage(hostPlayer.getName(), joinCommand);

        if (invitedPlayerName != null && !invitedPlayerName.isBlank()) {
            Player invitedPlayer = Bukkit.getPlayerExact(invitedPlayerName);
            if (invitedPlayer == null) {
                hostPlayer.sendMessage("Player " + invitedPlayerName + " is offline.");
                return;
            }

            invitedPlayer.sendMessage(invite);
            hostPlayer.sendMessage("Invitation sent to " + invitedPlayer.getName() + ".");
            return;
        }

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.equals(hostPlayer)) {
                continue;
            }
            onlinePlayer.sendMessage(invite);
        }
        hostPlayer.sendMessage("Public invitation sent to all online players.");
    }

    private Component buildInviteMessage(String hostPlayerName, String joinCommand) {
        return Component.text(hostPlayerName + " created a chess game. ", NamedTextColor.YELLOW)
            .append(
                Component.text("[Join]", NamedTextColor.GREEN)
                    .clickEvent(ClickEvent.runCommand(joinCommand))
                    .hoverEvent(HoverEvent.showText(Component.text("Click to join game", NamedTextColor.GRAY)))
            );
    }

    private void teleportPlayersToBoard(ChessGame game) {
        Player white = game.getWhitePlayer();
        Player black = game.getBlackPlayer();
        if (white == null || black == null) {
            return;
        }

        Location boardLocation = game.getChessBoardLocation();
        Location whiteLocation = LocationHelper.convertChessNotationToLocation(boardLocation, "E4").add(0, 1, 0);
        Location blackLocation = LocationHelper.convertChessNotationToLocation(boardLocation, "E5").add(0, 1, 0);

        white.teleport(whiteLocation);
        black.teleport(blackLocation);
    }
}
