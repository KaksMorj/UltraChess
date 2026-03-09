package com.ultrachess.structure;

import org.bukkit.Location;

import com.github.bhlangonijr.chesslib.Square;

public class LocationHelper {
    public static Square convertLocationToChessNotation(Location chessBoardLocation, Location location) {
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

    public static Location convertChessNotationToLocation(Location chessBoardLocation, String notation) {
        char file = notation.charAt(0);
        file = Character.toLowerCase(file);
        int rank = Character.getNumericValue(notation.charAt(1));

        int x = (file - 'a') * 8; 
        int z = (rank - 1) * 8; 

        return chessBoardLocation.clone().add(56 - x, 1, z);
    }
}
