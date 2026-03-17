package com.ultrachess;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import com.ultrachess.game.PieceSelector;

public class ItemEventHandler implements Listener {
    UltraChessPlugin plugin;
    PieceSelector pieceSelector;

    public ItemEventHandler(PieceSelector pieceSelector) {
        this.pieceSelector = pieceSelector;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && 
            event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
        }
        
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        
        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta() || item.getItemMeta().customName() == null) {
            return;
        }

        pieceSelector.handleAction(player, item);
    }
}
