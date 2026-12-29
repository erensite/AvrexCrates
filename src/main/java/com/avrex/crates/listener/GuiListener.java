/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.HumanEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryCloseEvent
 *  org.bukkit.event.inventory.InventoryDragEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryHolder
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.plugin.Plugin
 */
package com.avrex.crates.listener;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.gui.CrateGui;
import com.avrex.crates.model.Crate;
import com.avrex.crates.model.Reward;
import com.avrex.crates.util.MessageUtil;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public class GuiListener
implements Listener {
    private final AvrexCrates plugin;

    public GuiListener(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory inv = event.getClickedInventory();
        if (inv == null) {
            return;
        }
        InventoryHolder inventoryHolder = inv.getHolder();
        if (!(inventoryHolder instanceof CrateGui)) {
            return;
        }
        CrateGui gui = (CrateGui)inventoryHolder;
        event.setCancelled(true);
        HumanEntity humanEntity = event.getWhoClicked();
        if (!(humanEntity instanceof Player)) {
            return;
        }
        Player player = (Player)humanEntity;
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) {
            return;
        }
        int slot = event.getSlot();
        switch (gui.getScreen()) {
            case LIST: {
                this.handleList(player, gui, slot, clicked);
                break;
            }
            case PREVIEW: {
                this.handlePreview(player, gui, slot);
                break;
            }
            case OPENING: {
                this.handleOpening(player, gui, slot);
                break;
            }
            case ADMIN_LIST: {
                this.handleAdminList(player, gui, slot);
                break;
            }
            case ADMIN_EDIT: {
                this.handleAdminEdit(player, gui, slot);
                break;
            }
            case ADMIN_REWARD_LIST: {
                this.handleAdminRewardList(player, gui, slot, clicked);
                break;
            }
            case ADMIN_REWARD_EDIT: {
                this.handleAdminRewardEdit(player, gui, slot);
                break;
            }
            case CONFIRM_DELETE: {
                this.handleConfirmDelete(player, gui, slot);
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof CrateGui) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        HumanEntity humanEntity;
        CrateGui gui;
        InventoryHolder inventoryHolder = event.getInventory().getHolder();
        if (inventoryHolder instanceof CrateGui && (gui = (CrateGui)inventoryHolder).getScreen() == CrateGui.Screen.OPENING && (humanEntity = event.getPlayer()) instanceof Player) {
            Crate crate;
            Player player = (Player)humanEntity;
            if (this.plugin.getService().isOpening(player.getUniqueId()) && (crate = this.plugin.getCrateManager().getCrate(gui.getCrateId())) != null && "secilebilir".equalsIgnoreCase(crate.getAnimation())) {
                try {
                    Field field = AvrexCrates.class.getDeclaredField("service");
                }
                catch (Exception exception) {
                    // empty catch block
                }
            }
        }
    }

    private void handleList(Player player, CrateGui gui, int slot, ItemStack clicked) {
        if (slot == 49) {
            player.closeInventory();
            return;
        }
        List<Crate> crates = this.plugin.getCrateManager().getEnabledCrates();
        int currentSlot = 10;
        for (Crate crate : crates) {
            if (currentSlot > 43) break;
            if (slot == currentSlot) {
                gui.setCrateId(crate.getId());
                gui.open(player, CrateGui.Screen.PREVIEW);
                return;
            }
            if (++currentSlot == 17) {
                currentSlot = 19;
            }
            if (currentSlot == 26) {
                currentSlot = 28;
            }
            if (currentSlot != 35) continue;
            currentSlot = 37;
        }
    }

    private void handlePreview(Player player, CrateGui gui, int slot) {
        Crate crate = this.plugin.getCrateManager().getCrate(gui.getCrateId());
        int size = crate != null ? crate.getPreviewSize() : 45;
        int bottom = size - 9;
        if (slot == bottom + 6) {
            gui.open(player, CrateGui.Screen.LIST);
            return;
        }
        if (slot == bottom + 2) {
            if (crate == null) {
                return;
            }
            player.closeInventory();
            Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> this.plugin.getService().startOpen(player, crate, null));
        }
    }

    private void handleOpening(Player player, CrateGui gui, int slot) {
        int[] slots = new int[]{11, 13, 15};
        Crate crate = this.plugin.getCrateManager().getCrate(gui.getCrateId());
        if (crate == null) {
            player.closeInventory();
            return;
        }
        for (int i = 0; i < slots.length && i < gui.getOffer().size(); ++i) {
            if (slot != slots[i]) continue;
            Reward chosen = gui.getOffer().get(i);
            gui.setChosen(chosen);
            player.closeInventory();
            this.plugin.getService().finishSelective(player, crate, chosen);
            return;
        }
    }

    private void handleAdminList(Player player, CrateGui gui, int slot) {
        if (slot == 53) {
            player.closeInventory();
            return;
        }
        if (slot == 49) {
            gui.open(player, CrateGui.Screen.ADMIN_LIST);
            return;
        }
        if (slot == 45) {
            MessageUtil.send((CommandSender)player, "&eYeni kasa: &f/kasadm olustur <id> [gorunen ad] [blok] [fiziksel|sanal]");
            return;
        }
        if (slot == 46) {
            gui.setPage(Math.max(0, gui.getPage() - 1));
            gui.open(player, CrateGui.Screen.ADMIN_LIST);
            return;
        }
        if (slot == 52) {
            gui.setPage(gui.getPage() + 1);
            gui.open(player, CrateGui.Screen.ADMIN_LIST);
            return;
        }
        if (slot < 45) {
            ArrayList<Crate> crates = new ArrayList<Crate>(this.plugin.getCrateManager().getCrates());
            crates.sort(Comparator.comparing(Crate::getId));
            int index = gui.getPage() * 45 + slot;
            if (index >= 0 && index < crates.size()) {
                gui.setCrateId(((Crate)crates.get(index)).getId());
                gui.open(player, CrateGui.Screen.ADMIN_EDIT);
            }
        }
    }

    private void handleAdminEdit(Player player, CrateGui gui, int slot) {
        Crate crate = this.plugin.getCrateManager().getCrate(gui.getCrateId());
        if (crate == null) {
            gui.open(player, CrateGui.Screen.ADMIN_LIST);
            return;
        }
        switch (slot) {
            case 11: {
                boolean newState;
                boolean bl = newState = !crate.isEnabled();
                if (this.plugin.getAdminEditor().setEnabled(crate, newState)) {
                    MessageUtil.send((CommandSender)player, "&aKasa durumu: &f" + crate.getId() + " -> " + (newState ? "Acik" : "Kapali"));
                }
                gui.open(player, CrateGui.Screen.ADMIN_EDIT);
                break;
            }
            case 19: {
                gui.open(player, CrateGui.Screen.ADMIN_REWARD_LIST);
                break;
            }
            case 24: {
                gui.open(player, CrateGui.Screen.CONFIRM_DELETE);
                break;
            }
            case 45: {
                gui.open(player, CrateGui.Screen.ADMIN_LIST);
                break;
            }
            case 49: {
                gui.open(player, CrateGui.Screen.ADMIN_EDIT);
                break;
            }
            case 53: {
                player.closeInventory();
                break;
            }
            case 10: 
            case 12: 
            case 13: 
            case 14: 
            case 15: 
            case 16: 
            case 20: {
                MessageUtil.send((CommandSender)player, "&eBu ayari komutla degistir (lore'daki komuta bak).");
                break;
            }
        }
    }

    private void handleAdminRewardList(Player player, CrateGui gui, int slot, ItemStack clicked) {
        Crate crate = this.plugin.getCrateManager().getCrate(gui.getCrateId());
        if (slot == 45) {
            gui.open(player, CrateGui.Screen.ADMIN_EDIT);
            return;
        }
        if (slot == 53) {
            player.closeInventory();
            return;
        }
        if (slot == 49) {
            MessageUtil.send((CommandSender)player, "&eYeni odul: &f/kasadm odul-ekle <kasa> <id> <sans> <material> [miktar]");
            return;
        }
        if (crate == null) {
            return;
        }
        if (slot < 45) {
            int index = 0;
            for (Reward reward : crate.getRewards().values()) {
                if (index == slot) {
                    gui.setRewardId(reward.getId());
                    gui.open(player, CrateGui.Screen.ADMIN_REWARD_EDIT);
                    return;
                }
                ++index;
            }
        }
    }

    private void handleAdminRewardEdit(Player player, CrateGui gui, int slot) {
        if (slot == 22) {
            gui.open(player, CrateGui.Screen.ADMIN_REWARD_LIST);
            return;
        }
        if (slot == 15) {
            boolean ok = this.plugin.getAdminEditor().deleteReward(gui.getCrateId(), gui.getRewardId());
            MessageUtil.send((CommandSender)player, ok ? "&aOdul silindi." : "&cOdul silinemedi.");
            gui.open(player, CrateGui.Screen.ADMIN_REWARD_LIST);
        }
    }

    private void handleConfirmDelete(Player player, CrateGui gui, int slot) {
        if (slot == 11) {
            boolean ok = this.plugin.getCrateManager().deleteCrate(gui.getCrateId());
            this.plugin.getPlacedManager().getLocationsOf(gui.getCrateId()).forEach(loc -> {
                this.plugin.getPlacedManager().remove((Location)loc);
                this.plugin.getHologramManager().removeFor((Location)loc);
            });
            MessageUtil.send((CommandSender)player, (String)(ok ? "&aKasa silindi: &f" + gui.getCrateId() : "&cKasa silinemedi."));
            CrateGui list = new CrateGui(this.plugin);
            list.open(player, CrateGui.Screen.ADMIN_LIST);
        } else if (slot == 15 || slot == 26) {
            gui.open(player, CrateGui.Screen.ADMIN_EDIT);
        }
    }
}

