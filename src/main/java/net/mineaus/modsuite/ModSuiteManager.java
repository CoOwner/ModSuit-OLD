package net.mineaus.modsuite;

import lombok.Getter;
import net.mineaus.modsuite.event.impl.ModSuiteDisableEvent;
import net.mineaus.modsuite.event.impl.ModSuiteEnableEvent;
import net.mineaus.modsuite.snapshot.PlayerSnapshot;
import net.mineaus.modsuite.util.ItemBuilder;
import net.mineaus.modsuite.util.ItemUtil;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.HashMap;
import java.util.UUID;

@Getter
public class ModSuiteManager {
    /* snapshots of information */
    private HashMap<UUID, PlayerSnapshot> playerSnapshots;

    /* inventories getting inspected */
    private HashMap<UUID, Block> inventoryHashMap;

    public ModSuiteManager(){
        this.playerSnapshots = new HashMap<>();
        this.inventoryHashMap = new HashMap<>();
    }

    public void enable(Player player, boolean adminMode){
        if (this.getModState(player) != State.DEFAULT){
            return;
        }

        this.playerSnapshots.put(player.getUniqueId(), new PlayerSnapshot(player));

        if (adminMode){
            player.setGameMode(GameMode.CREATIVE);
        } else {
            player.setGameMode(GameMode.SURVIVAL);
        }

        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.setHealth(20);
        player.setFoodLevel(20);
        player.setSaturation(20);
        player.setFireTicks(0);
        player.setAllowFlight(true);
        player.setExp(0);
        player.setLevel(0);

        player.getInventory().setItem(0, ItemUtil.setStaffModeItem(new ItemBuilder(Material.COMPASS).amount(1).name(ChatColor.AQUA + "Teleport Compass").build()));
        player.getInventory().setItem(1, ItemUtil.setStaffModeItem(new ItemBuilder(Material.BOOK).amount(1).name(ChatColor.AQUA + "Inspect Inventory").build()));
        player.getInventory().setItem(2, ItemUtil.setStaffModeItem(new ItemBuilder(Material.CARPET).durability(DyeColor.LIGHT_BLUE.getData()).amount(1).name(" ").build()));
        player.getInventory().setItem(7, ItemUtil.setStaffModeItem(ItemUtil.createSkull(player, ChatColor.AQUA + "Staff")));
        player.getInventory().setItem(8, ItemUtil.setStaffModeItem(new ItemBuilder(Material.INK_SACK).durability(DyeColor.SILVER.getData()).amount(1).name(ChatColor.AQUA + "Appear").build()));

        player.setMetadata("staffMode", new FixedMetadataValue(ModSuite.getInstance(), true));
        player.setMetadata("adminMode", new FixedMetadataValue(ModSuite.getInstance(), adminMode));
        player.setMetadata("vanish", new FixedMetadataValue(ModSuite.getInstance(), true));

        for (Player target : Bukkit.getOnlinePlayers()){
            if (!target.hasPermission("modsuite.staff")){
                target.hidePlayer(player);
            }
        }

        new ModSuiteEnableEvent(player).call();
    }

    public void disable(Player player){
        if (this.getModState(player) == State.DEFAULT){
            return;
        }

        final PlayerSnapshot playerSnapshot = this.playerSnapshots.get(player.getUniqueId());

        playerSnapshot.getEffectSnapshot().returnSnapshot(player);
        playerSnapshot.getExpSnapshot().returnSnapshot(player);
        playerSnapshot.getGamemodeSnapshot().returnSnapshot(player);
        playerSnapshot.getHealthSnapshot().returnSnapshot(player);
        playerSnapshot.getHungerSnapshot().returnSnapshot(player);
        playerSnapshot.getInventorySnapshot().returnSnapshot(player);

        try {
            playerSnapshot.getFlightSnapshot().returnSnapshot(player);
        } catch (Exception e){
            //ignore
        }

        player.setMetadata("staffMode", new FixedMetadataValue(ModSuite.getInstance(), false));
        player.setMetadata("adminMode", new FixedMetadataValue(ModSuite.getInstance(), false));
        player.setMetadata("vanish", new FixedMetadataValue(ModSuite.getInstance(), false));

        for (Player target : Bukkit.getOnlinePlayers()){
            target.showPlayer(player);
        }

        new ModSuiteDisableEvent(player).call();
    }

    public State getModState(Player player){
        if (player.hasMetadata("staffMode") && player.hasMetadata("adminMode")){
            if (player.getMetadata("adminMode").get(0).asBoolean()){
                return State.ADMIN_MODE;
            }
            if (player.getMetadata("staffMode").get(0).asBoolean()){
                return State.STAFF_MODE;
            }
        }
        return State.DEFAULT;
    }

    public boolean isVanished(Player player){
        if (player.hasMetadata("vanish")){
            if (player.getMetadata("vanish").get(0).asBoolean()){
                return true;
            }
        }
        return false;
    }

    public enum State {
        ADMIN_MODE,
        STAFF_MODE,
        DEFAULT
    }
}
