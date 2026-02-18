package com.ultrachess;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.structure.Structure;
import org.bukkit.util.RayTraceResult;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.*;

public class ChessController implements Listener {
    
    private final UltraChessPlugin plugin;
    private final Map<UUID, ChessPlayerSession> playerSessions = new HashMap<>();
    private Square promotionSquare = null;
    private Square lastSelectedSquare = null;

    public ChessController(UltraChessPlugin plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }
    
    private static class ChessPlayerSession {
        Square cursorPosition = null;
        Square selectedPiece = null;
        List<Square> possibleMoves = new ArrayList<>();
        boolean selectingPiece = true;
        
        void reset() {
            selectedPiece = null;
            possibleMoves.clear();
            selectingPiece = true;
        }
    }

    public void givePromotionOptions(Player player, String from, String to) {
        player.getInventory().clear();

        ItemStack queen = new ItemStack(Material.QUARTZ_BLOCK);
        ItemMeta queenMeta = queen.getItemMeta();
        Component component = Component.text("Promote to Queen").color(NamedTextColor.GOLD);
        queenMeta.customName(component);
        queen.setItemMeta(queenMeta);
        
        ItemStack rook = new ItemStack(Material.BRICKS);
        ItemMeta rookMeta = rook.getItemMeta();
        Component rookComponent = Component.text("Promote to Rook").color(NamedTextColor.GOLD);
        rookMeta.customName(rookComponent);
        rook.setItemMeta(rookMeta);
        
        ItemStack bishop = new ItemStack(Material.SMOOTH_STONE);
        ItemMeta bishopMeta = bishop.getItemMeta();
        Component bishopComponent = Component.text("Promote to Bishop").color(NamedTextColor.GOLD);
        bishopMeta.customName(bishopComponent);
        bishop.setItemMeta(bishopMeta);
        
        ItemStack knight = new ItemStack(Material.OAK_LOG);
        ItemMeta knightMeta = knight.getItemMeta();
        Component knightComponent = Component.text("Promote to Knight").color(NamedTextColor.GOLD);
        knightMeta.customName(knightComponent);
        knight.setItemMeta(knightMeta);
        
        player.getInventory().setItem(0, queen);
        player.getInventory().setItem(1, rook);
        player.getInventory().setItem(2, bishop);
        player.getInventory().setItem(3, knight);

        promotionSquare = Square.valueOf(to.toUpperCase());
        lastSelectedSquare = Square.valueOf(from.toUpperCase());
        
        player.sendMessage("Select a piece to promote your pawn:");
    }
    
    public void giveControllerItems(Player player) {
        player.getInventory().clear();

        player.getInventory().setItem(0, createControllerItem(Material.NETHER_STAR, "SELECT", 0));
        
        ChessPlayerSession session = new ChessPlayerSession();

        playerSessions.put(player.getUniqueId(), session);
    }
    
    private ItemStack createControllerItem(Material material, String name, int slot) {
        ItemStack item = new ItemStack(material);
        Component component = Component.text(name).color(NamedTextColor.AQUA);
        ItemMeta meta = item.getItemMeta();
        meta.customName(component);
        item.setItemMeta(meta);
        return item;
    }
    
    private void highlightCursor(Player player, Square cursor) {
        Location loc = plugin.structureBuilder.convertChessNotationToLocation(cursor.toString());

        Structure selectedsquare = plugin.loadedStructures.get("selected_square");
        

        selectedsquare.place(loc.clone().add(0, -1, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));

        loc.add(4, 1, 4);
        
        player.spawnParticle(org.bukkit.Particle.HAPPY_VILLAGER, 
            loc, 100, 2, 0.2, 2, 0);
    }

    private void unhighlightCursor(Player player, Square cursor) {
        Location loc = plugin.structureBuilder.convertChessNotationToLocation(cursor.toString());
        Structure whitesquare = plugin.loadedStructures.get("white_square");
        Structure blacksquare = plugin.loadedStructures.get("black_square");
        if (((cursor.getFile().ordinal() + cursor.getRank().ordinal()) % 2) == 1) {
            whitesquare.place(loc.clone().add(0, -1, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        } else {
            blacksquare.place(loc.clone().add(0, -1, 0), false, StructureRotation.NONE, Mirror.NONE, 0, 1.0f, new Random(1));
        }
    }
    
    private void highlightPossibleMoves(Player player, List<Square> moves) {
        for (Square move : moves) {
            Location loc = plugin.structureBuilder.convertChessNotationToLocation(move.toString());
            loc.add(4, 1, 4); 
            
            player.spawnParticle(org.bukkit.Particle.END_ROD, 
                loc, 100, 1.5, 0.2, 1.5, 0);
        }
    }

    public static RayTraceResult getRayTraceResult(Player player) {
        return player.rayTraceBlocks(100);
    }
    
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && 
            event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
        }
        
        Player player = event.getPlayer();
        ChessPlayerSession session = playerSessions.get(player.getUniqueId());
        if (session == null) return;
        
        if (event.getHand() != EquipmentSlot.HAND) return;

        Vector lookDirection = getRayTraceResult(player).getHitPosition();
        Location selectedLocation = lookDirection.toLocation(player.getWorld());
        Square selectedSquare = plugin.structureBuilder.convertLocationToChessNotation(selectedLocation);
        session.cursorPosition = selectedSquare;
        
        ItemStack item = event.getItem();

        TextComponent nameComponent = (TextComponent) item.getItemMeta().customName();
        String name = nameComponent.content();
        plugin.getLogger().info("Player " + player.getName() + " clicked item with name: " + name);

        if (name.startsWith("Promote to ")) {
            String pieceTypeStr = name.substring("Promote to ".length()).toUpperCase();
            PieceType pieceType = PieceType.valueOf(pieceTypeStr);
            Side side = plugin.chessBoard.getSideToMove();
            Piece piece = Piece.make(side, pieceType);
            plugin.getLogger().info("Promoting pawn to: " + piece);
            plugin.chessBoard.doMove(new Move(lastSelectedSquare, promotionSquare, piece));
            plugin.structureBuilder.replacePiece(promotionSquare, pieceType);
            player.sendMessage("Pawn promoted to " + pieceTypeStr.toLowerCase() + "!");
            plugin.getLogger().info("Board state after promotion: " + plugin.chessBoard.toString());
            player.playSound(player.getLocation(), 
                org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
            player.getInventory().clear();
            //reset session and give controller items again
            session.reset();
            giveControllerItems(player);
            return;
        }
            
        handleAction(player);
        
    }
    
    private void handleAction(Player player) {
        ChessPlayerSession session = playerSessions.get(player.getUniqueId());
        if (session == null) return;
        
        if (session.selectingPiece) {
            Piece selectedPiece = plugin.chessBoard.getPiece(session.cursorPosition);
            
            if (selectedPiece == Piece.NONE) {
                player.sendMessage("There is no piece on this square!");
                player.playSound(player.getLocation(), 
                    org.bukkit.Sound.ENTITY_VILLAGER_NO, 1, 1);
                return;
            }
            
            if (selectedPiece.getPieceSide() != plugin.chessBoard.getSideToMove()) {
                player.sendMessage("Not your piece! It's " + plugin.chessBoard.getSideToMove() + "'s turn.");
                player.playSound(player.getLocation(), 
                    org.bukkit.Sound.ENTITY_VILLAGER_NO, 1, 1);
                return;
            }
            
            List<Move> allMoves = plugin.chessBoard.legalMoves();
            
            session.possibleMoves.clear();
            
            for (Move move : allMoves) {
                if (move.getFrom() == session.cursorPosition) {
                    session.possibleMoves.add(move.getTo());
                }
            }
            
            if (session.possibleMoves.isEmpty()) {
                player.sendMessage("No legal moves for this piece!");
                player.playSound(player.getLocation(), 
                    org.bukkit.Sound.ENTITY_VILLAGER_NO, 1, 1);
                return;
            }
            
            session.selectedPiece = session.cursorPosition;
            session.selectingPiece = false;
            
            player.sendMessage("Selected piece: " + session.selectedPiece.toString().toLowerCase());
            player.playSound(player.getLocation(), 
                org.bukkit.Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
            
            highlightPossibleMoves(player, session.possibleMoves);
            highlightCursor(player, session.selectedPiece);
        } else {
            if (session.selectedPiece == null) {
                session.selectingPiece = true;
                return;
            }

            String from = session.selectedPiece.toString();
            String to = session.cursorPosition.toString();

            if (from.equals(to)) {
                unhighlightCursor(player, session.selectedPiece);
                cancelSelection(player);
                return;
            }
            
            boolean isLegal = false;
            for (Square possibleTo : session.possibleMoves) {
                if (possibleTo == session.cursorPosition) {
                    isLegal = true;
                    break;
                }
            }
            
            if (!isLegal) {
                player.sendMessage("DO YOU NOT KNOW HOW TO CHESS? This move is not legal!");
                player.playSound(player.getLocation(), 
                    org.bukkit.Sound.ENTITY_VILLAGER_NO, 1, 1);
                return;
            }

            unhighlightCursor(player, session.selectedPiece);
            
            plugin.getLogger().info("Player " + player.getName() + " is moving from " + from + " to " + to);
            
            plugin.updateChessBoard(from, to, player);
            
            player.sendMessage("Move " + from.toLowerCase() + " → " + to.toLowerCase());
            player.playSound(player.getLocation(), 
                org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
            
            session.reset();
        }
        
        if (!session.selectingPiece && session.selectedPiece != null) {
            highlightPossibleMoves(player, session.possibleMoves);
        }
    }
    
    private void cancelSelection(Player player) {
        ChessPlayerSession session = playerSessions.get(player.getUniqueId());
        if (session != null) {
            session.reset();
            player.sendMessage("Selection cancelled.");
            player.playSound(player.getLocation(), 
                org.bukkit.Sound.ENTITY_ITEM_BREAK, 1, 1);
        }
    }
    
    public void removePlayer(Player player) {
        playerSessions.remove(player.getUniqueId());
    }
}