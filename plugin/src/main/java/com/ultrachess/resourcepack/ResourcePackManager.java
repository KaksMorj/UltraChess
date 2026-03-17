package com.ultrachess.resourcepack;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class ResourcePackManager {
    private final JavaPlugin plugin;
    private final String url;
    private final byte[] sha1Hash;
    private final String prompt;
    private final boolean force;

    public ResourcePackManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.url = plugin.getConfig().getString("resource-pack.url", "").trim();
        this.sha1Hash = parseSha1(plugin.getConfig().getString("resource-pack.sha1", ""));
        this.prompt = plugin.getConfig().getString("resource-pack.prompt", "UltraChess resource pack");
        this.force = plugin.getConfig().getBoolean("resource-pack.force", false);
    }

    public boolean isConfigured() {
        return !url.isBlank();
    }

    public void sendTo(Player player) {
        if (player == null || !isConfigured()) {
            return;
        }

        if (sha1Hash != null) {
            player.setResourcePack(url, sha1Hash, prompt, force);
        } else {
            player.setResourcePack(url, null, prompt, force);
        }
    }

    private byte[] parseSha1(String value) {
        if (value == null) {
            return null;
        }

        String hex = value.trim().toLowerCase();
        if (hex.length() != 40) {
            if (!hex.isBlank()) {
                plugin.getLogger().warning("Invalid resource-pack.sha1 length. Expected 40 hex chars.");
            }
            return null;
        }

        byte[] hash = new byte[20];
        for (int i = 0; i < 20; i++) {
            int pos = i * 2;
            try {
                hash[i] = (byte) Integer.parseInt(hex.substring(pos, pos + 2), 16);
            } catch (NumberFormatException ex) {
                plugin.getLogger().warning("Invalid resource-pack.sha1 hex content. Hash will be ignored.");
                return null;
            }
        }
        return hash;
    }
}
