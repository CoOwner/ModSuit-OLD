package net.mineaus.modsuite;

import net.mineaus.lunar.LunarClientAPI;
import net.mineaus.lunar.util.type.Notification;
import net.mineaus.lunar.util.type.StaffModule;
import net.mineaus.modsuite.event.impl.ModSuiteDisableEvent;
import net.mineaus.modsuite.event.impl.ModSuiteEnableEvent;
import net.mineaus.modsuite.util.InventoryUtil;
import net.mineaus.modsuite.util.ItemUtil;
import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.PacketPlayOutBlockAction;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ModSuiteListener implements Listener {
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event){
        final Player player = event.getPlayer();
        final ModSuiteManager modSuiteManager = ModSuite.getInstance().getModSuiteManager();

        player.setMetadata("staffMode", new FixedMetadataValue(ModSuite.getInstance(), false));
        player.setMetadata("adminMode", new FixedMetadataValue(ModSuite.getInstance(), false));
        player.setMetadata("vanish", new FixedMetadataValue(ModSuite.getInstance(), false));

        if (!player.hasPermission("modsuite.staff")) {
            for (Player staff : Bukkit.getOnlinePlayers()) {
                if (staff.hasPermission("modsuite.staff") && modSuiteManager.isVanished(staff)) {
                    player.hidePlayer(staff);
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerQuit(PlayerQuitEvent event){
        final Player player = event.getPlayer();
        final ModSuiteManager modSuiteManager = ModSuite.getInstance().getModSuiteManager();
        modSuiteManager.disable(player);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerKick(PlayerKickEvent event){
        final Player player = event.getPlayer();
        final ModSuiteManager modSuiteManager = ModSuite.getInstance().getModSuiteManager();
        modSuiteManager.disable(player);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onModSuiteEnable(ModSuiteEnableEvent event){
        final Player player = event.getPlayer();

        for (Player target : Bukkit.getOnlinePlayers()){
            if (target.hasPermission("modsuite.staff")){
                try {
                    LunarClientAPI.getInstance().updateNameTag(target, player, ChatColor.GRAY + "[Mod Mode]", player.getName());
                } catch (IOException e) {
                    //ignore
                }
            }
        }

        try {
            LunarClientAPI.getInstance().toggleStaffModule(player, StaffModule.XRAY, true);
            LunarClientAPI.getInstance().toggleStaffModule(player, StaffModule.NAME_TAGS, true);
            LunarClientAPI.getInstance().toggleStaffModule(player, StaffModule.BUNNY_HOP, true);
            LunarClientAPI.getInstance().sendNotification(player, "Your staff modules have been enabled.", Notification.INFO, 5);
        } catch (IOException e) {
            //ignore
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onModeSuiteDisable(ModSuiteDisableEvent event){
        final Player player = event.getPlayer();

        for (Player target : Bukkit.getOnlinePlayers()){
            if (target.hasPermission("modsuite.staff")){
                try {
                    LunarClientAPI.getInstance().updateNameTag(target, player, player.getName());
                } catch (IOException e) {
                    //ignore
                }
            }
        }

        try {
            LunarClientAPI.getInstance().toggleStaffModule(player, StaffModule.XRAY, false);
            LunarClientAPI.getInstance().toggleStaffModule(player, StaffModule.NAME_TAGS, false);
            LunarClientAPI.getInstance().toggleStaffModule(player, StaffModule.BUNNY_HOP, false);
            LunarClientAPI.getInstance().sendNotification(player, "Your staff modules have been disabled.", Notification.INFO, 5);
        } catch (IOException e) {
            //ignore
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerDamage(EntityDamageEvent event){
        if (event.getEntity() instanceof Player){
            final Player player = (Player) event.getEntity();
            final ModSuiteManager modSuiteManager = ModSuite.getInstance().getModSuiteManager();
            if (modSuiteManager.getModState(player) != ModSuiteManager.State.DEFAULT){
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerPickupItem(PlayerPickupItemEvent event){
        final Player player = event.getPlayer();
        final ModSuiteManager modSuiteManager = ModSuite.getInstance().getModSuiteManager();
        if (modSuiteManager.getModState(player) == ModSuiteManager.State.ADMIN_MODE){
            if (modSuiteManager.isVanished(player)){
                event.setCancelled(true);
            }
        } else if (modSuiteManager.getModState(player) == ModSuiteManager.State.STAFF_MODE){
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onEntityTarget(EntityTargetEvent event){
        if (event.getTarget() instanceof Player) {
            final Player player = (Player) event.getTarget();
            final ModSuiteManager modSuiteManager = ModSuite.getInstance().getModSuiteManager();
            if (modSuiteManager.getModState(player) != ModSuiteManager.State.DEFAULT) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        final Player player = event.getPlayer();
        final ItemStack itemStack = event.getItemInHand();
        final ModSuiteManager modSuiteManager = ModSuite.getInstance().getModSuiteManager();
        if (modSuiteManager.getModState(player) != ModSuiteManager.State.DEFAULT) {
            if (modSuiteManager.getModState(player) == ModSuiteManager.State.ADMIN_MODE){
                if (itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && ItemUtil.isStaffModeItem(itemStack)){
                    event.setCancelled(true);
                }
            } else if (modSuiteManager.getModState(player) == ModSuiteManager.State.STAFF_MODE){
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onBlockBreak(BlockBreakEvent event){
        final Player player = event.getPlayer();
        final ModSuiteManager modSuiteManager = ModSuite.getInstance().getModSuiteManager();
        if (modSuiteManager.getModState(player) != ModSuiteManager.State.DEFAULT){
            if (modSuiteManager.getModState(player) == ModSuiteManager.State.STAFF_MODE){
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onEntityInteract(PlayerInteractEntityEvent event){
        final Player player = event.getPlayer();
        final Entity entity = event.getRightClicked();
        final ItemStack itemStack = player.getItemInHand();
        final ModSuiteManager modSuiteManager = ModSuite.getInstance().getModSuiteManager();
        if (modSuiteManager.getModState(player) != ModSuiteManager.State.DEFAULT) {
            if (itemStack.getType() == Material.BOOK && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && ItemUtil.isStaffModeItem(itemStack)) {
                if (entity instanceof Player) {
                    final Player target = (Player) entity;
                    player.openInventory(target.getInventory());
                } else {
                    if (entity.hasMetadata("clickToRemove")){
                        entity.remove();
                        player.sendMessage(ChatColor.GREEN + "You have successfully removed that " + entity.getName() + ".");
                    } else {
                        entity.setMetadata("clickToRemove", new FixedMetadataValue(ModSuite.getInstance(), true));
                        player.sendMessage(ChatColor.RED + "You must right click the entity with the book again to successfully remove it.");
                    }
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onInventoryClick(InventoryClickEvent event){
        if (event.getWhoClicked() instanceof Player){
            final Player player = (Player) event.getWhoClicked();
            final ModSuiteManager modSuiteManager = ModSuite.getInstance().getModSuiteManager();
            if (event.getInventory().getTitle().equalsIgnoreCase(ChatColor.GRAY + "Online Staff Members")){
                event.setCancelled(true);
                return;
            }
            if (modSuiteManager.getModState(player) == ModSuiteManager.State.STAFF_MODE){
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerDropItem(PlayerDropItemEvent event){
        final Player player = event.getPlayer();
        final Item item = event.getItemDrop();
        final ModSuiteManager modSuiteManager = ModSuite.getInstance().getModSuiteManager();

        if (!ItemUtil.isStaffModeItem(item.getItemStack())) {
            if (modSuiteManager.getModState(player) == ModSuiteManager.State.ADMIN_MODE) {
                if (modSuiteManager.isVanished(player)) {
                    item.remove();
                }
            } else if (modSuiteManager.getModState(player) == ModSuiteManager.State.STAFF_MODE) {
                event.setCancelled(true);
            }
        } else {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerInteract(PlayerInteractEvent event){
        final Player player = event.getPlayer();
        final ModSuiteManager modSuiteManager = ModSuite.getInstance().getModSuiteManager();

        if (modSuiteManager.getModState(player) != ModSuiteManager.State.DEFAULT){
            if (event.getAction() == Action.RIGHT_CLICK_BLOCK || event.getAction() == Action.RIGHT_CLICK_AIR) {
                if (event.getClickedBlock() != null && event.getClickedBlock().getState() instanceof InventoryHolder){
                    if (event.getClickedBlock().getState() instanceof Chest) {
                        final InventoryHolder inventoryHolder = (InventoryHolder) event.getClickedBlock().getState();
                        final Inventory oldInventory = inventoryHolder.getInventory();
                        final Inventory newInventory = Bukkit.createInventory(null, inventoryHolder.getInventory().getSize(), ChatColor.DARK_GRAY + "Inspecting Inventory");
                        newInventory.setContents(oldInventory.getContents());
                        player.openInventory(newInventory);
                        modSuiteManager.getInventoryHashMap().put(player.getUniqueId(), event.getClickedBlock());

                        player.playSound(player.getLocation(), Sound.CHEST_OPEN, 1f, 1f);

                        final BlockPosition position = new BlockPosition(event.getClickedBlock().getLocation().getBlockX(), event.getClickedBlock().getLocation().getBlockY(), event.getClickedBlock().getLocation().getBlockZ());
                        final PacketPlayOutBlockAction blockActionPacket = new PacketPlayOutBlockAction(position, net.minecraft.server.v1_8_R3.Block.getById(event.getClickedBlock().getLocation().getBlock().getTypeId()), (byte) 1, 1);
                        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(blockActionPacket);

                        player.sendMessage(ChatColor.RED + "Opening Chest Silently...");

                        event.setCancelled(true);
                    }
                } else if (event.getItem() != null && event.getItem().getType() == Material.INK_SACK && event.getItem().hasItemMeta() && event.getItem().getItemMeta().hasDisplayName() && ItemUtil.isStaffModeItem(event.getItem())){
                    final ItemStack itemStack = event.getItem();
                    if (itemStack.getDurability() == 8){
                        itemStack.setDurability((short) 10);
                        final ItemMeta itemMeta = itemStack.getItemMeta();
                        itemMeta.setDisplayName(ChatColor.AQUA + "Disappear");
                        itemStack.setItemMeta(itemMeta);
                        for (Player target : Bukkit.getOnlinePlayers()){
                            target.showPlayer(player);
                        }
                        player.setMetadata("vanish", new FixedMetadataValue(ModSuite.getInstance(), false));
                    } else if (itemStack.getDurability() == 10){
                        itemStack.setDurability((short) 8);
                        final ItemMeta itemMeta = itemStack.getItemMeta();
                        itemMeta.setDisplayName(ChatColor.AQUA + "Appear");
                        itemStack.setItemMeta(itemMeta);
                        for (Player target : Bukkit.getOnlinePlayers()){
                            if (!target.hasPermission("modsuite.staff")){
                                target.hidePlayer(player);
                            }
                        }
                        player.setMetadata("vanish", new FixedMetadataValue(ModSuite.getInstance(), true));
                    }
                } else if (event.getItem() != null && event.getItem().getType() == Material.SKULL_ITEM && event.getItem().hasItemMeta() && event.getItem().getItemMeta().hasDisplayName() && ItemUtil.isStaffModeItem(event.getItem())){
                    List<UUID> staffMembers = new ArrayList<>();

                    for (Player target : Bukkit.getOnlinePlayers()){
                        if (target.hasPermission("modsuite.staff")){
                            staffMembers.add(target.getUniqueId());
                        }
                    }

                    final Inventory inventory = Bukkit.createInventory(null, InventoryUtil.getSafestInventorySize(staffMembers.size()), ChatColor.GRAY + "Online Staff Members");

                    int i = 0;
                    for (UUID uuid : staffMembers){
                        final Player target = Bukkit.getPlayer(uuid);
                        if (target != null){
                            inventory.setItem(i, ItemUtil.createSkull(target, target.getName()));
                            i++;
                        }
                    }

                    player.openInventory(inventory);
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onInventoryClose(InventoryCloseEvent event){
        if (event.getPlayer() instanceof Player) {
            final Player player = (Player) event.getPlayer();
            final Inventory inventory = event.getInventory();
            final ModSuiteManager modSuiteManager = ModSuite.getInstance().getModSuiteManager();
            if (modSuiteManager.getModState(player) == ModSuiteManager.State.ADMIN_MODE){
                if (event.getInventory().getTitle().equals(ChatColor.DARK_GRAY + "Inspecting Inventory")) {
                    if (modSuiteManager.getInventoryHashMap().containsKey(player.getUniqueId())) {
                        final Block block = modSuiteManager.getInventoryHashMap().get(player.getUniqueId());
                        final InventoryHolder inventoryHolder = (InventoryHolder) block.getState();
                        inventoryHolder.getInventory().setContents(inventory.getContents());
                        modSuiteManager.getInventoryHashMap().remove(player.getUniqueId());

                        player.playSound(player.getLocation(), Sound.CHEST_CLOSE, 1f, 1f);

                        final BlockPosition position = new BlockPosition(block.getLocation().getBlockX(), block.getLocation().getBlockY(), block.getLocation().getBlockZ());
                        final PacketPlayOutBlockAction blockActionPacket = new PacketPlayOutBlockAction(position, net.minecraft.server.v1_8_R3.Block.getById(block.getLocation().getBlock().getTypeId()), (byte) 1, 0);
                        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(blockActionPacket);
                    }
                }
            }
        }
    }
}
