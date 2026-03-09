package com.ultrachess.visualization;

import java.time.Duration;
import java.util.Random;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.entity.Player;
import org.bukkit.structure.Structure;

import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import com.ultrachess.store.Store;
import com.ultrachess.structure.LocationHelper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;

public class VisualizationManager {

    Store store;

    public VisualizationManager(Store store) {
        this.store = store;
    }

    public void highlightSelectedSquare(Square square, Location chessBoardLocation) {

        Structure selectedSquare = store.getStructure("selected_square");

        Location loc = LocationHelper.convertChessNotationToLocation(chessBoardLocation, square.toString());

        selectedSquare.place(loc.clone().add(0, -1, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
    }

    public void highlightPossibleSquare(Square square, Location chessBoardLocation, boolean isOccupied) {

        Structure possibleWhiteEmptySquare = store.getStructure("possible_white_empty_square");
        Structure possibleBlackEmptySquare = store.getStructure("possible_black_empty_square");
        Structure possibleOccupiedSquare = store.getStructure("possible_occupied_square");

        Location loc = LocationHelper.convertChessNotationToLocation(chessBoardLocation, square.toString());

        if (isOccupied) {
            possibleOccupiedSquare.place(loc.clone().add(0, -1, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        } else {
            if (((square.getFile().ordinal() + square.getRank().ordinal()) % 2) == 1) {
                possibleWhiteEmptySquare.place(loc.clone().add(0, -1, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
            } else {
                possibleBlackEmptySquare.place(loc.clone().add(0, -1, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
            }
        }
    }

    public void highlightPreviousMove(Move move, Location chessBoardLocation) {

        Square previousFrom = move.getFrom();
        Square previousTo = move.getTo();

        Structure previousFromSquare = store.getStructure("previous_move_from");
        Structure previousToSquare = store.getStructure("previous_move_to");

        Location locFrom = LocationHelper.convertChessNotationToLocation(chessBoardLocation, previousFrom.toString());
        Location locTo = LocationHelper.convertChessNotationToLocation(chessBoardLocation, previousTo.toString());

        previousFromSquare.place(locFrom.clone().add(0, -1, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        previousToSquare.place(locTo.clone().add(0, -1, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
    }

    public void unHighlightSquare(Square square, Location chessBoardLocation) {

        Location loc = LocationHelper.convertChessNotationToLocation(chessBoardLocation, square.toString());

        Structure whiteSquare = store.getStructure("white_square");
        Structure blackSquare = store.getStructure("black_square");

        if (((square.getFile().ordinal() + square.getRank().ordinal()) % 2) == 1) {
            whiteSquare.place(loc.clone().add(0, -1, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        } else {
            blackSquare.place(loc.clone().add(0, -1, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        }
    }

    public void sendTitle(Player player, String mainTitle, String subTitle) {
        Component main = Component.text(mainTitle)
                .color(NamedTextColor.GOLD)
                .decorate(TextDecoration.BOLD);
        
        Component sub = Component.text(subTitle)
                .color(NamedTextColor.WHITE);
        
        player.showTitle(Title.title(main, sub));
    }

    public void sendTitle(Player player, 
                          String mainTitle, 
                          String subTitle,
                          TextColor mainColor,
                          TextColor subColor,
                          int fadeIn,
                          int stay,
                          int fadeOut) {
        
        Component main = Component.text(mainTitle)
                .color(mainColor)
                .decorate(TextDecoration.BOLD);
        
        Component sub = Component.text(subTitle)
                .color(subColor);
        
        Title.Times times = Title.Times.times(
            Duration.ofSeconds(fadeIn),
            Duration.ofSeconds(stay),
            Duration.ofSeconds(fadeOut)
        );
        
        Title title = Title.title(main, sub, times);
        player.showTitle(title);
    }

    public void sendGameTitle(Player player, TitleType type, Object... args) {
        switch (type) {
            case CHECK:
                sendTitle(player, 
                    "CHECK", 
                    String.format("Your king is in danger!"),
                    NamedTextColor.GOLD,
                    NamedTextColor.YELLOW,
                    1, 1, 1);
                break;
                
            case CHECKMATE:
                sendTitle(player, 
                    "CHECKMATE", 
                    String.format("%s wins!", args[0]),
                    NamedTextColor.DARK_RED,
                    NamedTextColor.GOLD,
                    1, 5, 1);
                break;
                
            case STALEMATE:
                sendTitle(player, 
                    "STALEMATE", 
                    "The game is a draw!",
                    NamedTextColor.YELLOW,
                    NamedTextColor.GRAY,
                    1, 4, 1);
                break;
                
            case YOUR_TURN:
                sendTitle(player, 
                    "YOUR TURN", 
                    String.format("It's your turn to move as §e%s", args[0]),
                    NamedTextColor.GREEN,
                    NamedTextColor.GRAY,
                    1, 2, 1);
                break;
                
            case PROMOTION:
                sendTitle(player, 
                    "PROMOTION", 
                    "Choose your piece!",
                    NamedTextColor.GOLD,
                    NamedTextColor.YELLOW,
                    1, 4, 1);
                break;
                
            case GAME_START:
                sendTitle(player, 
                    "FUCK 'EM UP", 
                    String.format("You are playing as %s", args[0]),
                    NamedTextColor.GREEN,
                    NamedTextColor.GRAY,
                    1, 3, 1);
                break;
                
            case GAME_END:
                sendTitle(player, 
                    "Game Finished", 
                    args.length > 0 ? args[0].toString() : "",
                    NamedTextColor.RED,
                    NamedTextColor.GRAY,
                    1, 3, 1);
                break;

            case REPETITION:
                sendTitle(player, 
                    "Draw due to repetition", 
                    args.length > 0 ? args[0].toString() : "",
                    NamedTextColor.RED,
                    NamedTextColor.GRAY,
                    1, 3, 1);
                break;

            case DRAW:
                sendTitle(player, 
                    "Draw due to 50 moves rule", 
                    args.length > 0 ? args[0].toString() : "",
                    NamedTextColor.RED,
                    NamedTextColor.GRAY,
                    1, 3, 1);
                break;

            case INSUFFICIENT:
                sendTitle(player, 
                    "Draw due to insufficient material", 
                    args.length > 0 ? args[0].toString() : "",
                    NamedTextColor.RED,
                    NamedTextColor.GRAY,
                    1, 3, 1);
                break;
        }
    }

    public enum TitleType {
        CHECK,
        CHECKMATE,
        STALEMATE,
        YOUR_TURN,
        PROMOTION,
        GAME_START,
        GAME_END,
        REPETITION,
        DRAW,
        INSUFFICIENT,
    }

    public void spawnParticles(Player player, Location location, Particle particle) {
        particle.builder()
            .location(location)
            .count(50)
            .offset(0.5, 0.2, 0.5)
            .extra(0)
            .receivers(player)        
            .spawn(); 
    }
}
