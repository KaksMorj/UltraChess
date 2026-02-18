package com.ultrachess;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;

public class GameManager {
    private final Map<UUID, ChessGame> games = new HashMap<>();
    private final Map<Player, UUID> playerGames = new HashMap<>();
    
    public ChessGame createGame(Player white, Player black) {
        ChessGame game = new ChessGame(white, black);
        games.put(game.getGameId(), game);
        playerGames.put(white, game.getGameId());
        playerGames.put(black, game.getGameId());
        return game;
    }
    
    public ChessGame getGame(Player player) {
        UUID gameId = playerGames.get(player);
        return games.get(gameId);
    }
}
