package com.ultrachess;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.structure.Structure;
import org.bukkit.structure.StructureManager;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Location;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.world.block.BlockTypes;

public class UltraChessPlugin extends JavaPlugin {

    Map <String, Structure> loadedStructures = new HashMap<>();
    StructureManager structureManager = getServer().getStructureManager();
    File structuresFolder = new File(getDataFolder(), "structures");
    Location chessBoardLocation;
    Board chessBoard = new Board();
    StructureBuilder structureBuilder;
    ChessController chessController;

    @Override
    public void onEnable() {
        if (!structuresFolder.exists()) {
            structuresFolder.mkdirs();
            getLogger().warning("structures folder was not found and has been created. Please add .nbt structure files and reload the plugin.");
        }
        
        for (File file : structuresFolder.listFiles((dir, name) -> name.endsWith(".nbt"))) {
            String name = file.getName().replace(".nbt", "");
            try {
                Structure structure = structureManager.loadStructure(file);
                loadedStructures.put(name, structure);
                getLogger().info("Structure loaded: " + name);
            } catch (IOException e) {
                getLogger().severe("Error while loading structure " + name + ": " + e.getMessage());
            }
        }

        structureBuilder = new StructureBuilder(this);
        chessController = new ChessController(this);
    }

    @Override
    public void onDisable() {
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (cmd.getName().equalsIgnoreCase("chessboard")) {
            createChessBoard(sender);
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("resetboard")) {
            deleteBoard(sender);
            chessBoard = new Board();
            sender.sendMessage("Chess board reset.");
            return true;
        }
        if (cmd.getName().equalsIgnoreCase("getcontrolleritems")) {
            if (sender instanceof Player) {
                chessController.giveControllerItems((Player) sender);
                return true;
            } else {
                sender.sendMessage("This command can only be used by a player.");
                return true;
            }
        }
        return false;
    }

    private void deleteBoard(CommandSender sender) {
        if (chessBoardLocation == null) {
            getLogger().warning("No board location found!");
            return;
        }
        
        try {
            com.sk89q.worldedit.world.World weWorld = BukkitAdapter.adapt(chessBoardLocation.getWorld());
            
            BlockVector3 pos1 = BlockVector3.at(
                chessBoardLocation.getBlockX() - 1,
                chessBoardLocation.getBlockY(),
                chessBoardLocation.getBlockZ() - 1
            );
            
            BlockVector3 pos2 = BlockVector3.at(
                chessBoardLocation.getBlockX() + 71,
                chessBoardLocation.getBlockY() + 31,
                chessBoardLocation.getBlockZ() + 71
            );
            
            CuboidRegion region = new CuboidRegion(weWorld, pos1, pos2);
            
            try (EditSession editSession = WorldEdit.getInstance().newEditSession(weWorld)) {
                editSession.setBlocks(region, BlockTypes.AIR.getDefaultState());
                
                getLogger().info("Board cleared successfully with WorldEdit!");
            }
            
        } catch (Exception e) {
            getLogger().severe("Error clearing board: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createChessBoard(CommandSender sender) {
        structureBuilder.buildChessBoard(sender);
        chessBoardLocation = structureBuilder.getChessBoardLocation();
    }

    void updateChessBoard(String from, String to, CommandSender sender) {
        PieceType type = chessBoard.getPiece(Square.valueOf(from.toUpperCase())).getPieceType();
        
        Move move = new Move(Square.valueOf(from.toUpperCase()), Square.valueOf(to.toUpperCase()));

        if (type == PieceType.PAWN && (to.endsWith("8") || to.endsWith("1"))) {
            getLogger().info("Pawn promotion detected for move: " + move.toString());
            Piece promotedPiece = chessBoard.getSideToMove() == Side.WHITE ? Piece.WHITE_QUEEN : Piece.BLACK_QUEEN;
            move = new Move(Square.valueOf(from.toUpperCase()), Square.valueOf(to.toUpperCase()), promotedPiece);
        }

        Square enPassantSquare = chessBoard.getEnPassant();
        getLogger().info("En passant square: " + enPassantSquare);
        if (Square.valueOf(to.toUpperCase()).equals(enPassantSquare) && type == PieceType.PAWN) {
            getLogger().info("En passant move detected for move: " + move.toString());
            structureBuilder.removePiece(chessBoard.getEnPassantTarget());
        }


        List<Move> legalMoves = chessBoard.legalMoves();
        getLogger().info("Attempting move from " + move.getFrom() + " to " + move.getTo());
        for (Move legalMove : legalMoves) {
            getLogger().info("Legal move: " + legalMove.getFrom() + " to " + legalMove.getTo());
        }
        getLogger().info("Is move legal? " + chessBoard.isMoveLegal(move, true));
        getLogger().info("Current board state:\n" + chessBoard.toString());
        if (legalMoves.contains(move)) {
            getLogger().info("Move is legal, executing move..." + move.toString());
            
            if (type == PieceType.PAWN && (to.endsWith("8") || to.endsWith("1"))) {
                Player player = sender.getServer().getPlayer(sender.getName());
                chessController.givePromotionOptions(player, from, to);
                structureBuilder.movePiece(sender, from, to, chessBoard.getSideToMove(), type);
                return;
            }
            structureBuilder.movePiece(sender, from, to, chessBoard.getSideToMove(), type);
            chessBoard.doMove(move);
        } else {
            getLogger().warning("Illegal move: " + from + " to " + to);
        }
        if (chessBoard.isMated()) {
            getLogger().info("Checkmate! " + (chessBoard.getSideToMove() == Side.WHITE ? "Black" : "White") + " wins!");
        } else if (chessBoard.isStaleMate()) {
            getLogger().info("Stalemate! It's a draw!");
        }
    }
}

