package com.ultrachess.store;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.structure.Structure;

import com.ultrachess.game.ChessGame;


public class Store {
    private Map<UUID, ChessGame> games;
    private Map<Player, UUID> playerGames;
    private Map <String, Structure> loadedStructures;

    public Store() {
        this.games = new HashMap<>();
        this.playerGames = new HashMap<>();
        this.loadedStructures = new HashMap<>();
    }

    public Map<UUID, ChessGame> getGames() {
        return games;
    }

    public ChessGame getGame(UUID gameId) {
        return games.get(gameId);
    }

    public ChessGame getPlayerGame(Player player) {
        UUID gameId = playerGames.get(player);
        return games.get(gameId);
    }

    public Structure getStructure(String name) {
        return loadedStructures.get(name);
    }

    public void addGame(ChessGame game) {
        games.put(game.getGameId(), game);
    }

    public void addPlayerGame(Player player, ChessGame game) {
        playerGames.put(player, game.getGameId());
    }

    public void addStructure(String name, Structure structure) {
        loadedStructures.put(name, structure);
    }

    public void removeGame(ChessGame game) {
        Player whitePlayer = game.getWhitePlayer();
        Player blackPlayer = game.getBlackPlayer();
        games.remove(game.getGameId());
        playerGames.remove(whitePlayer);
        playerGames.remove(blackPlayer);
    }
}
