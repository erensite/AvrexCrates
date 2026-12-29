package com.avrex.crates.listener;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.gui.CrateGui;
import com.avrex.crates.gui.GuiUtil;
import com.avrex.crates.model.Crate;
import com.avrex.crates.model.Reward;
import com.avrex.crates.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Kasa GUI tiklamalarini yonlendirir. Holder CrateGui ise hepsi iptal edilir.
 */
public class GuiListener implements Listener {

    private final AvrexCrates plugin;

    public GuiListener(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        var inv = event.getClickedInventory();
        if (inv == null) return;
        if (!(inv.getHolder() instanceof CrateGui gui)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) return;
        int slot = event.getSlot();

        switch (gui.getScreen()) {
            case LIST -> handleList(player, gui, slot, clicked);
            case PREVIEW -> handlePreview(player, gui, slot);
            case OPENING -> handleOpening(player, gui, slot);
            case ADMIN_LIST -> handleAdminList(player, gui, slot);
            case ADMIN_EDIT -> handleAdminEdit(player, gui, slot);
            case ADMIN_REWARD_LIST -> handleAdminRewardList(player, gui, slot, clicked);
            case ADMIN_REWARD_EDIT -> handleAdminRewardEdit(player, gui, slot);
            case CONFIRM_DELETE -> handleConfirmDelete(player, gui, slot);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof CrateGui) event.setCancelled(true);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof CrateGui gui) {
            if (gui.getScreen() == CrateGui.Screen.OPENING && event.getPlayer() instanceof Player player) {
                // Secilebilir modda menuyu kapatmak = vazgecme. Anahtar iade edilmez
                // (oyuncu odul secmeden kapatirsa kasa yanmis sayilir - Phoenix davranisi)
                if (plugin.getService().isOpening(player.getUniqueId())) {
                    // Sadece secilebilir modda kapatma olursa opening temizle
                    Crate crate = plugin.getCrateManager().getCrate(gui.getCrateId());
                    if (crate != null && "secilebilir".equalsIgnoreCase(crate.getAnimation())) {
                        // Odul verilmedi, opening'i kaldir (anahtar zaten tuketildi)
                        try {
                            var f = AvrexCrates.class.getDeclaredField("service");
                        } catch (Exception ignored) {}
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------
    private void handleList(Player player, CrateGui gui, int slot, ItemStack clicked) {
        if (slot == 49) { player.closeInventory(); return; }
        // Slot -> kasa eslemesi buildList ile ayni
        List<Crate> crates = plugin.getCrateManager().getEnabledCrates();
        int currentSlot = 10;
        for (Crate crate : crates) {
            if (currentSlot > 43) break;
            if (slot == currentSlot) {
                gui.setCrateId(crate.getId());
                gui.open(player, CrateGui.Screen.PREVIEW);
                return;
            }
            currentSlot++;
            if (currentSlot == 17) currentSlot = 19;
            if (currentSlot == 26) currentSlot = 28;
            if (currentSlot == 35) currentSlot = 37;
        }
    }

    private void handlePreview(Player player, CrateGui gui, int slot) {
        Crate crate = plugin.getCrateManager().getCrate(gui.getCrateId());
        int size = crate != null ? crate.getPreviewSize() : 45;
        int bottom = size - 9;
        if (slot == bottom + 6) { gui.open(player, CrateGui.Screen.LIST); return; }
        if (slot == bottom + 2) {
            if (crate == null) return;
            player.closeInventory();
            Bukkit.getScheduler().runTask(plugin, () -> plugin.getService().startOpen(player, crate, null));
        }
    }

    private void handleOpening(Player player, CrateGui gui, int slot) {
        int[] slots = {11, 13, 15};
        Crate crate = plugin.getCrateManager().getCrate(gui.getCrateId());
        if (crate == null) { player.closeInventory(); return; }
        for (int i = 0; i < slots.length && i < gui.getOffer().size(); i++) {
            if (slot == slots[i]) {
                Reward chosen = gui.getOffer().get(i);
                gui.setChosen(chosen);
                player.closeInventory();
                plugin.getService().finishSelective(player, crate, chosen);
                return;
            }
        }
    }

    private void handleAdminList(Player player, CrateGui gui, int slot) {
        if (slot == 53) { player.closeInventory(); return; }
        if (slot == 49) { gui.open(player, CrateGui.Screen.ADMIN_LIST); return; }
        if (slot == 45) {
            MessageUtil.send(player, "&eYeni kasa: &f/kasadm olustur <id> [gorunen ad] [blok] [fiziksel|sanal]");
            return;
        }
        if (slot == 46) { gui.setPage(Math.max(0, gui.getPage() - 1)); gui.open(player, CrateGui.Screen.ADMIN_LIST); return; }
        if (slot == 52) { gui.setPage(gui.getPage() + 1); gui.open(player, CrateGui.Screen.ADMIN_LIST); return; }
        if (slot < 45) {
            java.util.List<Crate> crates = new java.util.ArrayList<>(plugin.getCrateManager().getCrates());
            crates.sort(java.util.Comparator.comparing(Crate::getId));
            int index = gui.getPage() * 45 + slot;
            if (index >= 0 && index < crates.size()) {
                gui.setCrateId(crates.get(index).getId());
                gui.open(player, CrateGui.Screen.ADMIN_EDIT);
            }
        }
    }

    private void handleAdminEdit(Player player, CrateGui gui, int slot) {
        Crate crate = plugin.getCrateManager().getCrate(gui.getCrateId());
        if (crate == null) { gui.open(player, CrateGui.Screen.ADMIN_LIST); return; }
        switch (slot) {
            case 11 -> {
                // Ac/kapat: dosyayi guncelle
                boolean newState = !crate.isEnabled();
                if (plugin.getAdminEditor().setEnabled(crate, newState)) {
                    MessageUtil.send(player, "&aKasa durumu: &f" + crate.getId() + " -> " + (newState ? "Acik" : "Kapali"));
                }
                gui.open(player, CrateGui.Screen.ADMIN_EDIT);
            }
            case 19 -> gui.open(player, CrateGui.Screen.ADMIN_REWARD_LIST);
            case 24 -> gui.open(player, CrateGui.Screen.CONFIRM_DELETE);
            case 45 -> gui.open(player, CrateGui.Screen.ADMIN_LIST);
            case 49 -> gui.open(player, CrateGui.Screen.ADMIN_EDIT);
            case 53 -> player.closeInventory();
            case 10, 12, 13, 14, 15, 16, 20 -> {
                MessageUtil.send(player, "&eBu ayari komutla degistir (lore'daki komuta bak).");
            }
            default -> {}
        }
    }

    private void handleAdminRewardList(Player player, CrateGui gui, int slot, ItemStack clicked) {
        Crate crate = plugin.getCrateManager().getCrate(gui.getCrateId());
        if (slot == 45) { gui.open(player, CrateGui.Screen.ADMIN_EDIT); return; }
        if (slot == 53) { player.closeInventory(); return; }
        if (slot == 49) {
            MessageUtil.send(player, "&eYeni odul: &f/kasadm odul-ekle <kasa> <id> <sans> <material> [miktar]");
            return;
        }
        if (crate == null) return;
        if (slot < 45) {
            int index = 0;
            for (Reward reward : crate.getRewards().values()) {
                if (index == slot) {
                    gui.setRewardId(reward.getId());
                    gui.open(player, CrateGui.Screen.ADMIN_REWARD_EDIT);
                    return;
                }
                index++;
            }
        }
    }

    private void handleAdminRewardEdit(Player player, CrateGui gui, int slot) {
        if (slot == 22) { gui.open(player, CrateGui.Screen.ADMIN_REWARD_LIST); return; }
        if (slot == 15) {
            boolean ok = plugin.getAdminEditor().deleteReward(gui.getCrateId(), gui.getRewardId());
            MessageUtil.send(player, ok ? "&aOdul silindi." : "&cOdul silinemedi.");
            gui.open(player, CrateGui.Screen.ADMIN_REWARD_LIST);
        }
    }

    private void handleConfirmDelete(Player player, CrateGui gui, int slot) {
        if (slot == 11) {
            boolean ok = plugin.getCrateManager().deleteCrate(gui.getCrateId());
            // Yerlestirilmis bloklari da temizle
            plugin.getPlacedManager().getLocationsOf(gui.getCrateId()).forEach(loc -> {
                plugin.getPlacedManager().remove(loc);
                plugin.getHologramManager().removeFor(loc);
            });
            MessageUtil.send(player, ok ? "&aKasa silindi: &f" + gui.getCrateId() : "&cKasa silinemedi.");
            CrateGui list = new CrateGui(plugin);
            list.open(player, CrateGui.Screen.ADMIN_LIST);
        } else if (slot == 15 || slot == 26) {
            gui.open(player, CrateGui.Screen.ADMIN_EDIT);
        }
    }
}
