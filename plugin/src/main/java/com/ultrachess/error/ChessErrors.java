package com.ultrachess.error;

import org.bukkit.Sound;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public enum ChessErrors {
    WRONG_TURN("There is no piece on this square!"),
    GAME_NOT_STARTED("Game has not started yet!"),
    GAME_FINISHED("Game is already finished!"),
    NOT_PLAYING("You aren't participating in any game right now!"),
    EMPTY_SQUARE("This is an empty square!"),
    ILLEGAL_MOVE("Bro, do you know how pieces move?"),
    NOT_YOUR_PIECE("Bruh did you just try to select an enemy piece?"),
    NO_MOVES("No legal moves for this piece"),


    GAME_IS_FULL("You can't join this game because it already has two players!"),
    GAME_DOESNT_EXIST("Game does not exist!"),
    ALREADY_PLAYING("You want to join another game? Finish your current game first!"),


    NULL_PROMOTION_MOVE("Cheating is bad! Try being good at chess bro)"),

    INTERSECTING("You are to close to another board!");



    private final String message;
    private final NamedTextColor color = NamedTextColor.RED;
    private final Sound sound = Sound.ENTITY_VILLAGER_NO;
    
    ChessErrors(String message) {
        this.message = message;
    }
    
    public void sendTo(Player player) {
        Component component = Component.text(message).color(color);
        player.sendMessage(component);
        player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
    }
}
