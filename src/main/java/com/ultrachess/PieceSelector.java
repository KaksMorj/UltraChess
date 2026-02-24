package com.ultrachess;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.PieceType;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;

import net.kyori.adventure.text.TextComponent;

public class PieceSelector {
    Map<Player, Square> playerCursorPositions;
    Store store;
    GameManager gameManager;

    public PieceSelector(Store store, GameManager gameManager) {
        this.playerCursorPositions = new java.util.HashMap<>();
        this.store = store;
        this.gameManager = gameManager;
    }

    private void clickOnSquare(Player player) {
        ChessGame game = store.getPlayerGame(player);

        if (game == null) {
            ChessErrors.NOT_PLAYING.sendTo(player);
            return;
        }

        Vector lookDirection = getRayTraceResult(player).getHitPosition();
        Location selectedLocation = lookDirection.toLocation(player.getWorld());
        UUID gameId = game.getGameId();
        Location chessBoardLocation = store.getGame(gameId).getChessBoardLocation();
        Square square = LocationHelper.convertLocationToChessNotation(chessBoardLocation, selectedLocation);
        Side sideToMove = game.getBoard().getSideToMove();
        Board board = game.getBoard();
        Player currentPlayer = (sideToMove == Side.WHITE) ? game.getWhitePlayer() : game.getBlackPlayer();
        List<Move> legalMoves = board.legalMoves();

        UltraChessPlugin.log("square: " + square);

        if (!player.equals(currentPlayer)) {
            ChessErrors.WRONG_TURN.sendTo(player);
            return;
        }

        if (game.getStatus() == ChessGame.GameStatus.CREATED) {
            ChessErrors.GAME_NOT_STARTED.sendTo(player);
            return;
        }

        if (game.getStatus() == ChessGame.GameStatus.FINISHED) {
            ChessErrors.GAME_FINISHED.sendTo(player);
            return;
        }
        
        if (playerCursorPositions.containsKey(player) && playerCursorPositions.get(player) != null) {
            Square fromSquare = playerCursorPositions.get(player);
            Square toSquare = square;

            if (fromSquare.equals(toSquare)) {
                player.sendMessage("Selection cancelled.");
                playerCursorPositions.put(player, null);
                return;
            }

            UltraChessPlugin.log("Attempting move " + new Move(fromSquare, toSquare).toString());

            for (Move move : legalMoves) {
                UltraChessPlugin.log("Legal move: " + move.toString());
            }

            if (legalMoves.contains(new Move(fromSquare, toSquare)) || 
                legalMoves.contains(new Move(fromSquare, toSquare, Piece.WHITE_QUEEN)) || 
                legalMoves.contains(new Move(fromSquare, toSquare, Piece.BLACK_QUEEN))) {
                PieceType pieceType = board.getPiece(fromSquare).getPieceType();
                Move move = new Move(fromSquare, toSquare);
                int rank = toSquare.getRank().ordinal() + 1;
                if (pieceType == PieceType.PAWN && (rank == 1 || rank == 8)) {
                    player.sendMessage("Please select a piece to promote to by clicking on the corresponding item in your inventory.");
                    game.setPromotionMove(move);
                    gameManager.pickPromotion(player, move);
                    playerCursorPositions.put(player, null);
                    return;
                }
                gameManager.makeMove(player, move);
                playerCursorPositions.put(player, null);
            } else {
                ChessErrors.ILLEGAL_MOVE.sendTo(player);
                return;
            }
        } else {
            UltraChessPlugin.log("square: " + square);
            Piece piece = board.getPiece(square);
            if (Piece.NONE.equals(piece)) {
                ChessErrors.EMPTY_SQUARE.sendTo(player);
                return;
            }
            
            if (piece.getPieceSide() != sideToMove) {
                ChessErrors.NOT_YOUR_PIECE.sendTo(player);
                return;
            }

            List<Square> movesForPiece = new ArrayList<>();
            
            for (Move move : legalMoves) {
                if (move.getFrom() == square) {
                    movesForPiece.add(move.getTo());
                }
            }

            if (movesForPiece.isEmpty()) {
                ChessErrors.NO_MOVES.sendTo(player);
                return;
            }

            playerCursorPositions.put(player, square);
            player.sendMessage("Selected piece at " + square.toString());
        }
    }

    private static RayTraceResult getRayTraceResult(Player player) {
        return player.rayTraceBlocks(100);
    }

    public void determineAction(Player player, ItemStack item) {
        TextComponent nameComponent = (TextComponent) item.getItemMeta().customName();
        String name = nameComponent.content();

        if (name.startsWith("Promote to ")) {
            ChessGame game = store.getPlayerGame(player);

            if (game == null) {
                ChessErrors.NOT_PLAYING.sendTo(player);
                return;
            }

            Move promotionMove = game.getPromotionMove();

            if (promotionMove == null) {
                ChessErrors.NULL_PROMOTION_MOVE.sendTo(player);
                return;
            }

            String pieceTypeStr = name.substring("Promote to ".length()).toUpperCase();
            PieceType pieceType = PieceType.valueOf(pieceTypeStr);
            Side side = store.getPlayerGame(player).getBoard().getSideToMove();
            UltraChessPlugin.log("Side to move: " + side.toString());
            Piece piece = Piece.make(side, pieceType);
            Move move = new Move(promotionMove.getFrom(), promotionMove.getTo(), piece);
            gameManager.makePromotion(player, move, piece);
            game.setPromotionMove(null);

        } else {
            clickOnSquare(player);
        }
    }
}
