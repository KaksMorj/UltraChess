package com.ultrachess.game;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class ChessController {
    private static final int QUEEN_MODEL_DATA = 1001;
    private static final int ROOK_MODEL_DATA = 1002;
    private static final int BISHOP_MODEL_DATA = 1003;
    private static final int KNIGHT_MODEL_DATA = 1004;

    public void givePromotionOptions(Player player) {
        player.getInventory().clear();

        ItemStack queen = new ItemStack(Material.QUARTZ_BLOCK);
        ItemMeta queenMeta = queen.getItemMeta();
        Component component = Component.text("Promote to Queen").color(NamedTextColor.GOLD);
        queenMeta.customName(component);
        queenMeta.setCustomModelData(QUEEN_MODEL_DATA);
        queen.setItemMeta(queenMeta);
        
        ItemStack rook = new ItemStack(Material.BRICKS);
        ItemMeta rookMeta = rook.getItemMeta();
        Component rookComponent = Component.text("Promote to Rook").color(NamedTextColor.GOLD);
        rookMeta.customName(rookComponent);
        rookMeta.setCustomModelData(ROOK_MODEL_DATA);
        rook.setItemMeta(rookMeta);
        
        ItemStack bishop = new ItemStack(Material.SMOOTH_STONE);
        ItemMeta bishopMeta = bishop.getItemMeta();
        Component bishopComponent = Component.text("Promote to Bishop").color(NamedTextColor.GOLD);
        bishopMeta.customName(bishopComponent);
        bishopMeta.setCustomModelData(BISHOP_MODEL_DATA);
        bishop.setItemMeta(bishopMeta);
        
        ItemStack knight = new ItemStack(Material.OAK_LOG);
        ItemMeta knightMeta = knight.getItemMeta();
        Component knightComponent = Component.text("Promote to Knight").color(NamedTextColor.GOLD);
        knightMeta.customName(knightComponent);
        knightMeta.setCustomModelData(KNIGHT_MODEL_DATA);
        knight.setItemMeta(knightMeta);
        
        player.getInventory().setItem(0, queen);
        player.getInventory().setItem(1, rook);
        player.getInventory().setItem(2, bishop);
        player.getInventory().setItem(3, knight);
        
        player.sendMessage("Select a piece to promote your pawn:");
    }
    
    public void giveControllerItems(Player player) {
        player.getInventory().clear();

        player.getInventory().setItem(0, createControllerItem(Material.NETHER_STAR, "SELECT"));
    }
    
    private ItemStack createControllerItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        Component component = Component.text(name).color(NamedTextColor.AQUA);
        ItemMeta meta = item.getItemMeta();
        meta.customName(component);
        item.setItemMeta(meta);
        return item;
    }
}
