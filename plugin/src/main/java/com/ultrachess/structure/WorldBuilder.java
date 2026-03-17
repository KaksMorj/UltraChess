package com.ultrachess.structure;

import java.util.Random;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.structure.Structure;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.PieceType;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.world.block.BlockTypes;
import com.ultrachess.UltraChessPlugin;
import com.ultrachess.game.ChessGame;
import com.ultrachess.store.Store;
import com.ultrachess.visualization.ParticleEffect;
import com.ultrachess.visualization.ParticleHelper;
import com.ultrachess.visualization.SoundEffect;
import com.ultrachess.visualization.SoundHelper;

import java.awt.Rectangle;

public class WorldBuilder {
    private Store store;
    
    public WorldBuilder(Store store) {
        this.store = store;
    }

    public void buildChessBoard(Location playerLocation) {
        Location currentLocation = playerLocation.clone().add(-1, -1, -1);
        
        currentLocation = playerLocation.clone().add(0, -1, 0);
        UltraChessPlugin.log("Building chess board at location " + currentLocation.toString());
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                String structureName = ((x + z) % 2 == 0) ? "white_square" : "black_square";
                Structure structure = store.getStructure(structureName);
                structure.place(currentLocation, false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
                currentLocation.add(8, 0, 0); 
            }
            currentLocation.setX(playerLocation.getX()); 
            currentLocation.add(0, 0, 8); 
        }

        currentLocation = playerLocation.clone().add(0, 0, 8);

        Structure whitePawn = store.getStructure("white_pawn");

        for (int x = 0; x < 8; x++) {
            Location pieceLocation = currentLocation.clone().add(x * 8, 0, 0);
            whitePawn.place(pieceLocation, false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        }

        currentLocation.add(0, 0, -8);

        Structure whiteRook = store.getStructure("white_rook");
        whiteRook.place(currentLocation, false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        whiteRook.place(currentLocation.clone().add(7 * 8, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure whiteKnight = store.getStructure("white_knight");
        whiteKnight.place(currentLocation.clone().add(8, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        whiteKnight.place(currentLocation.clone().add(8 * 6, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure whiteBishop = store.getStructure("white_bishop");
        whiteBishop.place(currentLocation.clone().add(8 * 2, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        whiteBishop.place(currentLocation.clone().add(8 * 5, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure whiteQueen = store.getStructure("white_queen");
        whiteQueen.place(currentLocation.clone().add(8 * 4, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure whiteKing = store.getStructure("white_king");
        whiteKing.place(currentLocation.clone().add(8 * 3, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        currentLocation = playerLocation.clone().add(0, 0, 8 * 6);

        Structure blackPawn = store.getStructure("black_pawn");

        for (int x = 0; x < 8; x++) {
            Location pieceLocation = currentLocation.clone().add(x * 8, 0, 0);
            blackPawn.place(pieceLocation, false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        }

        currentLocation.add(0, 0, 8);

        Structure blackRook = store.getStructure("black_rook");
        blackRook.place(currentLocation, false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        blackRook.place(currentLocation.clone().add(7 * 8, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure blackKnight = store.getStructure("black_knight");
        blackKnight.place(currentLocation.clone().add(8, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        blackKnight.place(currentLocation.clone().add(8 * 6, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure blackBishop = store.getStructure("black_bishop");
        blackBishop.place(currentLocation.clone().add(8 * 2, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        blackBishop.place(currentLocation.clone().add(8 * 5, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure blackQueen = store.getStructure("black_queen");
        blackQueen.place(currentLocation.clone().add(8 * 4, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure blackKing = store.getStructure("black_king");
        blackKing.place(currentLocation.clone().add(8 * 3, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
    }

    public void movePiece(UUID gameId, Move move, Square enPassant, Square rookWhenCastles) {
        ChessGame game = store.getGame(gameId);
        Board board = game.getBoard();
        UltraChessPlugin.log("Making move " + move.toString() + " for game " + gameId.toString());
        UltraChessPlugin.log("Board: " + board.toString());
        PieceType type = board.getPiece(move.getFrom()).getPieceType();
        Square from = move.getFrom();
        Square to = move.getTo();
        String pieceName = type.toString().toLowerCase();
        Location chessBoardLocation = game.getChessBoardLocation();
        pieceName = (board.getSideToMove() == Side.BLACK) ? ("black_" + pieceName) : ("white_" + pieceName);

        Location toLocation = LocationHelper.convertChessNotationToLocation(chessBoardLocation, to.toString());

        StructureBuilder.removePiece(chessBoardLocation, from);
        StructureBuilder.removePiece(chessBoardLocation, to);
        if (enPassant != null) StructureBuilder.removePiece(chessBoardLocation, enPassant);
        if (rookWhenCastles != null) {
            Structure rook = store.getStructure((board.getSideToMove() == Side.BLACK) ? ("black_rook") : ("white_rook"));

            StructureBuilder.removePiece(chessBoardLocation, rookWhenCastles);

            Square rookSquare;

            if (board.getSideToMove() == Side.BLACK) {
                if (rookWhenCastles == Square.A8) {
                    rookSquare = Square.D8;
                } else {
                    rookSquare = Square.F8;
                }
            } else {
                if (rookWhenCastles == Square.A1) {
                    rookSquare = Square.D1;
                } else {
                    rookSquare = Square.F1;
                }
            }

            UltraChessPlugin.log("Rook will move to: " + rookSquare);

            Location rookLocation = LocationHelper.convertChessNotationToLocation(chessBoardLocation, rookSquare.toString());
            rook.place(rookLocation.clone(), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
            ParticleHelper.spawnAt(rookLocation, ParticleEffect.HEAVY_PIECE_LANDING);
            SoundHelper.playAt(rookLocation, SoundEffect.HEAVY_PIECE_LANDING);
        }
        
        Structure piece = store.getStructure(pieceName);
        pushPlayersToSquareEdge(toLocation);
        piece.place(toLocation.clone(), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        ParticleHelper.spawnAt(toLocation, ParticleEffect.HEAVY_PIECE_LANDING);
        SoundHelper.playAt(toLocation, SoundEffect.HEAVY_PIECE_LANDING);
    }

    public void promotePawn(UUID gameId, Square square, PieceType newType) {
        ChessGame game = store.getGame(gameId);
        Location chessBoardLocation = game.getChessBoardLocation();
        String pieceName = newType.toString().toLowerCase();
        Board board = game.getBoard();
        pieceName = (board.getSideToMove() == Side.BLACK) ? ("black_" + pieceName) : ("white_" + pieceName);
        Structure newPiece = store.getStructure(pieceName);
        StructureBuilder.replacePiece(chessBoardLocation, square, newPiece);
    }

    public void deleteBoard(Location chessBoardLocation) {
        if (chessBoardLocation == null) {
            return;
        }
        
        try {
            com.sk89q.worldedit.world.World weWorld = BukkitAdapter.adapt(chessBoardLocation.getWorld());
            
            BlockVector3 pos1 = BlockVector3.at(
                chessBoardLocation.getBlockX() - 1,
                chessBoardLocation.getBlockY(),
                chessBoardLocation.getBlockZ() - 1
            );
            
            BlockVector3 pos2 = BlockVector3.at(
                chessBoardLocation.getBlockX() + 71,
                chessBoardLocation.getBlockY() + 31,
                chessBoardLocation.getBlockZ() + 71
            );
            
            CuboidRegion region = new CuboidRegion(weWorld, pos1, pos2);
            
            try (EditSession editSession = WorldEdit.getInstance().newEditSession(weWorld)) {
                editSession.setBlocks(region, BlockTypes.AIR.getDefaultState());
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean isIntersecting(Location chessBoardLocation) {

        int x1 = (int) chessBoardLocation.getX() - 5;
        int y1 = (int) chessBoardLocation.getZ() - 5;
        int x2 = (int) chessBoardLocation.getX() + 70;
        int y2 = (int) chessBoardLocation.getZ() + 70;
        
        for (UUID gameId : store.getGames().keySet()) {

            Location chessBoardLocation1 = store.getGame(gameId).getChessBoardLocation();
            
            int x3 = (int) chessBoardLocation1.getX() - 5;
            int y3 = (int) chessBoardLocation1.getZ() - 5;
            int x4 = (int) chessBoardLocation1.getX() + 70;
            int y4 = (int) chessBoardLocation1.getZ() + 70;
            
            UltraChessPlugin.log("x1: " + x1 + "y1: " + y1 + "x2: " + x2 + "y2: " + y2);
            UltraChessPlugin.log("x3: " + x3 + "y3: " + y3 + "x4: " + x4 + "y4: " + y4);

            Rectangle rect1 = createRectangle(x1, y1, x2, y2);
            Rectangle rect2 = createRectangle(x3, y3, x4, y4);
            
            if (rect1.intersects(rect2)) return true;
        }
        return false;
    }

    private static Rectangle createRectangle(int x1, int y1, int x2, int y2) {
        int x = Math.min(x1, x2);
        int y = Math.min(y1, y2);
        int width = Math.abs(x2 - x1);
        int height = Math.abs(y2 - y1);
        return new Rectangle(x, y, width, height);
    }

    private void pushPlayersToSquareEdge(Location squareOrigin) {
        if (squareOrigin == null || squareOrigin.getWorld() == null) {
            return;
        }

        double minX = squareOrigin.getX();
        double maxX = minX + 8.0;
        double minZ = squareOrigin.getZ();
        double maxZ = minZ + 8.0;
        double minY = squareOrigin.getY() - 1.0;
        double maxY = squareOrigin.getY() + 12.0;

        for (Player player : squareOrigin.getWorld().getPlayers()) {
            Location playerLocation = player.getLocation();
            double x = playerLocation.getX();
            double y = playerLocation.getY();
            double z = playerLocation.getZ();

            boolean inSquare = x >= minX && x < maxX && z >= minZ && z < maxZ;
            boolean inHeight = y >= minY && y <= maxY;

            if (!inSquare || !inHeight) {
                continue;
            }

            double distanceToMinX = Math.abs(x - minX);
            double distanceToMaxX = Math.abs(maxX - x);
            double distanceToMinZ = Math.abs(z - minZ);
            double distanceToMaxZ = Math.abs(maxZ - z);

            double targetX = x;
            double targetZ = z;

            double nearest = distanceToMinX;
            targetX = minX + 0.5;
            targetZ = z;

            if (distanceToMaxX < nearest) {
                nearest = distanceToMaxX;
                targetX = maxX - 0.5;
                targetZ = z;
            }
            if (distanceToMinZ < nearest) {
                nearest = distanceToMinZ;
                targetX = x;
                targetZ = minZ + 0.5;
            }
            if (distanceToMaxZ < nearest) {
                targetX = x;
                targetZ = maxZ - 0.5;
            }

            Location target = new Location(
                squareOrigin.getWorld(),
                targetX,
                squareOrigin.getY() + 1.0,
                targetZ,
                playerLocation.getYaw(),
                playerLocation.getPitch()
            );

            player.teleport(target);
        }
    }
}
