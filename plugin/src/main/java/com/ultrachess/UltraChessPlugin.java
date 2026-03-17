package com.ultrachess;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.structure.Structure;
import org.bukkit.structure.StructureManager;

import com.ultrachess.game.ChessController;
import com.ultrachess.game.GameManager;
import com.ultrachess.game.PieceSelector;
import com.ultrachess.resourcepack.ResourcePackListener;
import com.ultrachess.resourcepack.ResourcePackManager;
import com.ultrachess.store.Store;
import com.ultrachess.structure.WorldBuilder;
import com.ultrachess.visualization.VisualizationManager;

import java.io.File;
import java.io.IOException;

public class UltraChessPlugin extends JavaPlugin {

    private GameManager gameManager;
    private ResourcePackManager resourcePackManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        Store store = new Store();
        ChessController chessController = new ChessController();
        WorldBuilder worldBuilder = new WorldBuilder(store);
        VisualizationManager visualizationManager = new VisualizationManager(store);
        gameManager = new GameManager(store, worldBuilder, chessController, visualizationManager);
        PieceSelector pieceSelector = new PieceSelector(store, gameManager, visualizationManager);
        ItemEventHandler itemEventHandler = new ItemEventHandler(pieceSelector);

        File structuresFolder = new File(getDataFolder(), "structures");
        StructureManager structureManager = getServer().getStructureManager();

        Bukkit.getPluginManager().registerEvents(itemEventHandler, this);
        resourcePackManager = new ResourcePackManager(this);
        Bukkit.getPluginManager().registerEvents(new ResourcePackListener(resourcePackManager), this);

        if (!resourcePackManager.isConfigured()) {
            getLogger().warning("Resource pack URL is not configured. Custom sounds and item textures will not load.");
        } else {
            for (org.bukkit.entity.Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                resourcePackManager.sendTo(onlinePlayer);
            }
        }

        for (World world : Bukkit.getWorlds()) {
            world.setFullTime(6000);
            world.setGameRule(org.bukkit.GameRules.ADVANCE_TIME, false);
        }

        if (!structuresFolder.exists()) {
            structuresFolder.mkdirs();
            getLogger().warning("structures folder was not found and has been created. Please add .nbt structure files and reload the plugin.");
        }
        
        for (File file : structuresFolder.listFiles((dir, name) -> name.endsWith(".nbt"))) {
            String name = file.getName().replace(".nbt", "");
            try {
                Structure structure = structureManager.loadStructure(file);
                store.addStructure(name, structure);
                getLogger().info("Structure loaded: " + name);
            } catch (IOException e) {
                getLogger().severe("Error while loading structure " + name + ": " + e.getMessage());
            }
        }
    }

    @Override
    public void onDisable() {
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (cmd.getName().equalsIgnoreCase("creategame")) {
            String invitedPlayerName = args.length > 0 ? args[0] : null;
            gameManager.createGame(sender, invitedPlayerName);
            return true;
        } else if (cmd.getName().equalsIgnoreCase("joingame")) {
            if (args.length == 0) {
                sender.sendMessage("Usage: /joingame <gameId|hostPlayer>");
                return true;
            }
            gameManager.joinGame(sender, args[0]);
            return true;
        } else if (cmd.getName().equalsIgnoreCase("resetboard")) {
            gameManager.resetBoard(sender);
            return true;
        } else if (cmd.getName().equalsIgnoreCase("finishgame")) {
            gameManager.finishGame(sender);
            return true;
        }
        return false;
    }

    public static void log(String message) {
        getPlugin(UltraChessPlugin.class).getLogger().info(message);
    }
}

