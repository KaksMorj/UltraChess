package com.ultrachess.resourcepack;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class ResourcePackListener implements Listener {
    private final ResourcePackManager resourcePackManager;

    public ResourcePackListener(ResourcePackManager resourcePackManager) {
        this.resourcePackManager = resourcePackManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        resourcePackManager.sendTo(event.getPlayer());
    }
}
