package com.ultrachess.structure;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.structure.Structure;

import com.github.bhlangonijr.chesslib.Square;

import java.util.Random;

public class StructureBuilder {

    public static void replacePiece(Location chessBoardLocation, Square square, Structure piece) {
        Location pieceLocation = LocationHelper.convertChessNotationToLocation(chessBoardLocation, square.toString());

        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "fill " + pieceLocation.getBlockX() + " " + pieceLocation.getBlockY() + " " + pieceLocation.getBlockZ() + " " 
                + (pieceLocation.getBlockX() + 8) + " " + (pieceLocation.getBlockY() + 40) + " " + (pieceLocation.getBlockZ() + 8) 
                + " air");
        piece.place(pieceLocation.clone(), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
    }

    public static void removePiece(Location chessBoardLocation, Square square) {
        Location pieceLocation = LocationHelper.convertChessNotationToLocation(chessBoardLocation, square.toString());
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "fill " + pieceLocation.getBlockX() + " " + pieceLocation.getBlockY() + " " + pieceLocation.getBlockZ() + " " 
                + (pieceLocation.getBlockX() + 8) + " " + (pieceLocation.getBlockY() + 40) + " " + (pieceLocation.getBlockZ() + 8) 
                + " air");
    }
}
