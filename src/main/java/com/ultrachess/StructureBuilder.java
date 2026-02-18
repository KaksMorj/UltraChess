package com.ultrachess;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.command.CommandSender;
import org.bukkit.structure.Structure;

import com.github.bhlangonijr.chesslib.PieceType;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;

import java.util.Map;
import java.util.Random;

public class StructureBuilder {
    private Map<String, Structure> loadedStructures;
    private Location chessBoardLocation;
    private final UltraChessPlugin plugin;

    public StructureBuilder(UltraChessPlugin plugin) {
        this.plugin = plugin;
        this.loadedStructures = plugin.loadedStructures;
    }

    public void buildChessBoard(CommandSender sender) {
        Location playerLocation = sender.getServer().getPlayer(sender.getName()).getLocation();
        Location currentLocation = playerLocation.clone().add(-1, -1, -1);

        for (int x = 0; x <= 8 * 8 + 1; x++) {
            Bukkit.dispatchCommand(sender, "setblock " + (currentLocation.getBlockX() + x) + " " + currentLocation.getBlockY() + " " + currentLocation.getBlockZ() + " minecraft:black_terracotta");
            Bukkit.dispatchCommand(sender, "setblock " + (currentLocation.getBlockX() + x) + " " + currentLocation.getBlockY() + " " + (currentLocation.getBlockZ() + 8 * 8 + 1) + " minecraft:black_terracotta");
        }
        for (int z = 0; z <= 8 * 8 + 1; z++) {
            Bukkit.dispatchCommand(sender, "setblock " + currentLocation.getBlockX() + " " + currentLocation.getBlockY() + " " + (currentLocation.getBlockZ() + z) + " minecraft:black_terracotta");
            Bukkit.dispatchCommand(sender, "setblock " + (currentLocation.getBlockX() + 8 * 8 + 1) + " " + currentLocation.getBlockY() + " " + (currentLocation.getBlockZ() + z) + " minecraft:black_terracotta");
        }

        currentLocation = playerLocation.clone().add(0, -1, 0);
        chessBoardLocation = currentLocation.clone();
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                String structureName = ((x + z) % 2 == 0) ? "white_square" : "black_square";
                Structure structure = loadedStructures.get(structureName);
                structure.place(currentLocation, false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
                currentLocation.add(8, 0, 0); 
            }
            currentLocation.setX(playerLocation.getX()); 
            currentLocation.add(0, 0, 8); 
        }

        currentLocation = playerLocation.clone().add(0, 0, 8);

        Structure whitePawn = loadedStructures.get("white_pawn");

        for (int x = 0; x < 8; x++) {
            Location pieceLocation = currentLocation.clone().add(x * 8, 0, 0);
            whitePawn.place(pieceLocation, false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        }

        currentLocation.add(0, 0, -8);

        Structure whiteRook = loadedStructures.get("white_rook");
        whiteRook.place(currentLocation, false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        whiteRook.place(currentLocation.clone().add(7 * 8, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure whiteKnight = loadedStructures.get("white_knight");
        whiteKnight.place(currentLocation.clone().add(8, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        whiteKnight.place(currentLocation.clone().add(8 * 6, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure whiteBishop = loadedStructures.get("white_bishop");
        whiteBishop.place(currentLocation.clone().add(8 * 2, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        whiteBishop.place(currentLocation.clone().add(8 * 5, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure whiteQueen = loadedStructures.get("white_queen");
        whiteQueen.place(currentLocation.clone().add(8 * 4, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure whiteKing = loadedStructures.get("white_king");
        whiteKing.place(currentLocation.clone().add(8 * 3, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        currentLocation = playerLocation.clone().add(0, 0, 8 * 6);

        Structure blackPawn = loadedStructures.get("black_pawn");

        for (int x = 0; x < 8; x++) {
            Location pieceLocation = currentLocation.clone().add(x * 8, 0, 0);
            blackPawn.place(pieceLocation, false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        }

        currentLocation.add(0, 0, 8);

        Structure blackRook = loadedStructures.get("black_rook");
        blackRook.place(currentLocation, false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        blackRook.place(currentLocation.clone().add(7 * 8, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure blackKnight = loadedStructures.get("black_knight");
        blackKnight.place(currentLocation.clone().add(8, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        blackKnight.place(currentLocation.clone().add(8 * 6, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure blackBishop = loadedStructures.get("black_bishop");
        blackBishop.place(currentLocation.clone().add(8 * 2, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        blackBishop.place(currentLocation.clone().add(8 * 5, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure blackQueen = loadedStructures.get("black_queen");
        blackQueen.place(currentLocation.clone().add(8 * 4, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        Structure blackKing = loadedStructures.get("black_king");
        blackKing.place(currentLocation.clone().add(8 * 3, 0, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
    }

    public Location convertChessNotationToLocation(String notation) {
        char file = notation.charAt(0);
        file = Character.toLowerCase(file);
        int rank = Character.getNumericValue(notation.charAt(1));

        int x = (file - 'a') * 8; 
        int z = (rank - 1) * 8; 

        return chessBoardLocation.clone().add(56 - x, 1, z);
    }

    public void replacePiece(Square square, PieceType newType) {
        Location pieceLocation = convertChessNotationToLocation(square.toString());
        String pieceName = newType.toString().toLowerCase();
        pieceName = (plugin.chessBoard.getSideToMove() == Side.BLACK) ? ("white_" + pieceName) : ("black_" + pieceName);

        Structure piece = loadedStructures.get(pieceName);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "fill " + pieceLocation.getBlockX() + " " + pieceLocation.getBlockY() + " " + pieceLocation.getBlockZ() + " " 
                + (pieceLocation.getBlockX() + 8) + " " + (pieceLocation.getBlockY() + 40) + " " + (pieceLocation.getBlockZ() + 8) 
                + " air");
        piece.place(pieceLocation.clone(), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
    }

    public void removePiece(Square square) {
        Location pieceLocation = convertChessNotationToLocation(square.toString());
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "fill " + pieceLocation.getBlockX() + " " + pieceLocation.getBlockY() + " " + pieceLocation.getBlockZ() + " " 
                + (pieceLocation.getBlockX() + 8) + " " + (pieceLocation.getBlockY() + 40) + " " + (pieceLocation.getBlockZ() + 8) 
                + " air");
    }

    public Square convertLocationToChessNotation(Location location) {
        if (location.getY() < chessBoardLocation.getY() || location.getY() > chessBoardLocation.getY() + 30) {
            return null; 
        }
        if (location.getX() < chessBoardLocation.getX() || location.getX() > chessBoardLocation.getX() + 8 * 8 ||
            location.getZ() < chessBoardLocation.getZ() || location.getZ() > chessBoardLocation.getZ() + 8 * 8) {
            return null; 
        }

        int x = (int) ((location.getX() - chessBoardLocation.getX()) / 8);
        int z = (int) ((location.getZ() - chessBoardLocation.getZ()) / 8);

        char file = (char) ('A' + (7 - x)); 
        int rank = z + 1; 

        return Square.valueOf("" + file + rank);
    }

    public Location getChessBoardLocation() {
        return chessBoardLocation;
    }

    public void movePiece(CommandSender sender, String from, String to, Side sideToMove, PieceType type) {
        String pieceName = type.toString().toLowerCase();
        pieceName = (sideToMove == Side.BLACK) ? ("black_" + pieceName) : ("white_" + pieceName);

        plugin.getLogger().info("Moving piece: " + pieceName + " from " + from + " to " + to);

        Location fromLocation = convertChessNotationToLocation(from);
        Location toLocation = convertChessNotationToLocation(to);

        plugin.getLogger().info("From location: " + fromLocation);
        plugin.getLogger().info("To location: " + toLocation);

        removePiece(Square.valueOf(from.toUpperCase()));
        removePiece(Square.valueOf(to.toUpperCase()));
        
        Structure piece = loadedStructures.get(pieceName);
        piece.place(toLocation.clone(), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
    }
}
