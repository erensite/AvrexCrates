package com.avrex.crates.gui;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.model.Crate;
import com.avrex.crates.model.Reward;
import com.avrex.crates.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.*;

/**
 * Tum kasa GUI ekranlari: liste, onizleme, acma (secilebilir), admin editor.
 */
public class CrateGui implements InventoryHolder {

    public enum Screen { LIST, PREVIEW, OPENING, ADMIN_LIST, ADMIN_EDIT, ADMIN_REWARD_LIST, ADMIN_REWARD_EDIT, CONFIRM_DELETE }

    private final AvrexCrates plugin;
    private Screen screen = Screen.LIST;
    private String crateId;
    private String rewardId;
    private int page = 0;
    private Inventory inventory;
    private final List<Reward> offer = new ArrayList<>();
    private Reward chosen;

    public CrateGui(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    @Override
    public Inventory getInventory() { return inventory; }

    public void open(Player player, Screen screen) {
        this.screen = screen;
        Inventory inv = build(screen, player);
        this.inventory = inv;
        player.openInventory(inv);
    }

    public void open(Player player, Screen screen, String crateId) {
        this.crateId = crateId;
        open(player, screen);
    }

    private Inventory build(Screen screen, Player viewer) {
        return switch (screen) {
            case LIST -> buildList(viewer);
            case PREVIEW -> buildPreview();
            case OPENING -> buildOpening();
            case ADMIN_LIST -> buildAdminList();
            case ADMIN_EDIT -> buildAdminEdit();
            case ADMIN_REWARD_LIST -> buildAdminRewardList();
            case ADMIN_REWARD_EDIT -> buildAdminRewardEdit();
            case CONFIRM_DELETE -> buildConfirmDelete();
        };
    }

    // ------------------------------------------------------------
    private Inventory buildList(Player viewer) {
        String title = "§8§lKasalar";
        Inventory inv = Bukkit.createInventory(this, 54, title);
        for (int i = 0; i < 54; i++) inv.setItem(i, GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE));

        List<Crate> crates = plugin.getCrateManager().getEnabledCrates();
        int slot = 10;
        for (Crate crate : crates) {
            if (slot > 43) break;
            int keys = plugin.getKeyManager().getKeys(viewer, crate);
            Material mat = Material.matchMaterial(crate.getBlockMaterial());
            if (mat == null) mat = Material.CHEST;
            inv.setItem(slot, GuiUtil.item(mat, crate.getDisplayName(),
                    "&7Oduller: &f" + crate.getRewards().size(),
                    "&7Anahtarin: &e" + keys,
                    "&7Gerekli anahtar: &f" + crate.getRequiredKeys(),
                    crate.getMoneyCost() > 0 ? "&7Ucret: &e" + formatMoney(crate.getMoneyCost()) : "&7Ucret: &aUcretsiz",
                    "",
                    "&aTikla: onizleme + ac"));
            slot++;
            if (slot == 17) slot = 19;
            if (slot == 26) slot = 28;
            if (slot == 35) slot = 37;
        }
        inv.setItem(4, GuiUtil.item(Material.BEACON, "&a&lAvrexCrates",
                "&7Bir kasa sec ve odulleri gor."));
        inv.setItem(49, GuiUtil.closeButton());
        return inv;
    }

    private Inventory buildPreview() {
        Crate crate = plugin.getCrateManager().getCrate(crateId);
        if (crate == null) crate = plugin.getCrateManager().getEnabledCrates().stream().findFirst().orElse(null);
        String title = "§8" + strip(crate != null ? crate.getPreviewTitle() : "Kasalar");
        int size = crate != null ? crate.getPreviewSize() : 45;
        Inventory inv = Bukkit.createInventory(this, size, title);
        Material filler = crate != null ? Material.matchMaterial(crate.getPreviewFiller()) : Material.GRAY_STAINED_GLASS_PANE;
        if (filler == null) filler = Material.GRAY_STAINED_GLASS_PANE;
        for (int i = 0; i < size; i++) inv.setItem(i, GuiUtil.filler(filler));

        if (crate == null) {
            inv.setItem(size / 2, GuiUtil.item(Material.BARRIER, "&cKasa bulunamadi"));
            return inv;
        }
        double total = crate.totalChance();
        int slot = 0;
        for (Reward reward : crate.getRewards().values()) {
            if (slot >= size - 9) break;
            while (slot < size && inv.getItem(slot) != null && !isFiller(inv.getItem(slot), filler)) slot++;
            if (slot >= size - 9) break;
            inv.setItem(slot, reward.toPreviewItem(total));
            slot++;
        }
        // Alt bar
        int bottom = size - 9;
        inv.setItem(bottom + 2, GuiUtil.item(Material.ENDER_CHEST, "&a&lKASAYI AC",
                "&7Gerekli anahtar: &e" + crate.getRequiredKeys(),
                crate.getMoneyCost() > 0 ? "&7Ucret: &e" + formatMoney(crate.getMoneyCost()) : "&7Ucret: &aUcretsiz",
                "",
                "&aTikla ve sansini dene!"));
        inv.setItem(bottom + 4, GuiUtil.item(Material.CHEST, crate.getDisplayName(),
                "&7Odul sayisi: &f" + crate.getRewards().size()));
        inv.setItem(bottom + 6, GuiUtil.backButton());
        return inv;
    }

    private boolean isFiller(ItemStack item, Material filler) {
        return item != null && item.getType() == filler;
    }

    private Inventory buildOpening() {
        Crate crate = plugin.getCrateManager().getCrate(crateId);
        String title = "§8" + strip(crate != null ? crate.getDisplayName() : "Kasa") + " §7| §aSec";
        Inventory inv = Bukkit.createInventory(this, 27, title);
        for (int i = 0; i < 27; i++) inv.setItem(i, GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE));

        int[] slots = {11, 13, 15};
        for (int i = 0; i < Math.min(offer.size(), 3); i++) {
            inv.setItem(slots[i], offer.get(i).toItemStack());
        }
        inv.setItem(22, GuiUtil.item(Material.PAPER, "&eBir odul sec!",
                "&7Secimin kalici, dikkatli ol."));
        return inv;
    }

    // ------------------------------------------------------------
    private Inventory buildAdminList() {
        String title = "§8§lKasa Yonetimi";
        Inventory inv = Bukkit.createInventory(this, 54, title);
        for (int i = 0; i < 54; i++) inv.setItem(i, GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE));

        List<Crate> crates = new ArrayList<>(plugin.getCrateManager().getCrates());
        crates.sort(Comparator.comparing(Crate::getId));
        int perPage = 45;
        int start = page * perPage;
        int end = Math.min(start + perPage, crates.size());
        int slot = 0;
        for (int i = start; i < end; i++) {
            Crate crate = crates.get(i);
            Material mat = Material.matchMaterial(crate.getBlockMaterial());
            if (mat == null) mat = Material.CHEST;
            inv.setItem(slot++, GuiUtil.item(mat, crate.getDisplayName(),
                    "&7ID: &f" + crate.getId(),
                    "&7Durum: " + (crate.isEnabled() ? "&aAcik" : "&cKapali"),
                    "&7Blok: &f" + crate.getBlockMaterial(),
                    "&7Oduller: &f" + crate.getRewards().size(),
                    "&7Animasyon: &f" + crate.getAnimation(),
                    "",
                    "&eTikla: duzenle"));
        }
        inv.setItem(45, GuiUtil.item(Material.GREEN_CONCRETE, "&a&lYENI KASA",
                "&7Komutla: /kasadm olustur <id>"));
        inv.setItem(49, GuiUtil.item(Material.ARROW, "&eYenile", "&7Sayfayi " + (page + 1) + ". sayfa"));
        inv.setItem(53, GuiUtil.closeButton());
        if (page > 0) inv.setItem(46, GuiUtil.item(Material.ARROW, "&eOnceki Sayfa"));
        int totalPages = Math.max(1, (int) Math.ceil(crates.size() / (double) perPage));
        if (page < totalPages - 1) inv.setItem(52, GuiUtil.item(Material.ARROW, "&aSonraki Sayfa"));
        return inv;
    }

    private Inventory buildAdminEdit() {
        Crate crate = plugin.getCrateManager().getCrate(crateId);
        String title = "§8§lDuzenle §7| §f" + (crate != null ? crate.getId() : "?");
        Inventory inv = Bukkit.createInventory(this, 54, title);
        for (int i = 0; i < 54; i++) inv.setItem(i, GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE));
        if (crate == null) {
            inv.setItem(22, GuiUtil.item(Material.BARRIER, "&cKasa bulunamadi"));
            inv.setItem(45, GuiUtil.backButton());
            return inv;
        }

        inv.setItem(4, GuiUtil.item(Material.matchMaterial(crate.getBlockMaterial()) != null
                        ? Material.matchMaterial(crate.getBlockMaterial()) : Material.CHEST,
                crate.getDisplayName(),
                "&7ID: &f" + crate.getId(),
                "&7Dosya: &fcrates/" + crate.getId() + ".yml"));

        inv.setItem(10, GuiUtil.item(Material.NAME_TAG, "&eGorunen Ad",
                "&7Sohbete yazarak degistir.",
                "&7Komut: &f/kasadm setname <kasa> <yeni ad>"));
        inv.setItem(11, GuiUtil.item(crate.isEnabled() ? Material.LIME_DYE : Material.GRAY_DYE,
                "&eDurum: " + (crate.isEnabled() ? "&aAcik" : "&cKapali"),
                "&7Tikla: ac/kapat"));
        inv.setItem(12, GuiUtil.item(Material.CHEST, "&eBlok Turu",
                "&7Su an: &f" + crate.getBlockMaterial(),
                "&7Komut: &f/kasadm setblock <kasa> <material>"));
        inv.setItem(13, GuiUtil.item(Material.FIREWORK_ROCKET, "&eAnimasyon",
                "&7Su an: &f" + crate.getAnimation(),
                "&7secilebilir | hizli-donme",
                "&7yavas-donme | tek-atama",
                "&7Komut: &f/kasadm setanim <kasa> <tur>"));
        inv.setItem(14, GuiUtil.item(Material.TRIPWIRE_HOOK, "&eAnahtar",
                "&7Tur: &f" + (crate.getKey() != null ? crate.getKey().getType() : "-"),
                "&7Ad: &f" + (crate.getKey() != null ? strip(crate.getKey().getDisplayName()) : "-"),
                "&7Komutlar: &f/kasadm setkey ..."));
        inv.setItem(15, GuiUtil.item(Material.GOLD_INGOT, "&eUcret / Bekleme",
                "&7Para: &e" + formatMoney(crate.getMoneyCost()),
                "&7Bekleme: &f" + crate.getCooldownSeconds() + "sn",
                "&7Komut: &f/kasadm setcost <kasa> <para> <sn>"));
        inv.setItem(16, GuiUtil.item(Material.ENDER_EYE, "&eHologram",
                "&7Durum: " + (crate.isHologramEnabled() ? "&aAcik" : "&cKapali"),
                "&7Komut: &f/kasadm setholo <kasa> on|off"));

        inv.setItem(19, GuiUtil.item(Material.BOOK, "&a&lOdulleri Duzenle",
                "&7Odul sayisi: &f" + crate.getRewards().size(),
                "&7Tikla: odul listesi"));
        inv.setItem(20, GuiUtil.item(Material.PAPER, "&eOnizleme Menusu",
                "&7Baslik: &f" + strip(crate.getPreviewTitle()),
                "&7Boyut: &f" + crate.getPreviewSize()));
        inv.setItem(24, GuiUtil.item(Material.RED_CONCRETE, "&c&lKASAYI SIL",
                "&7Kalici olarak silinir!"));

        inv.setItem(45, GuiUtil.backButton());
        inv.setItem(49, GuiUtil.item(Material.ARROW, "&eYenile"));
        inv.setItem(53, GuiUtil.closeButton());
        return inv;
    }

    private Inventory buildAdminRewardList() {
        Crate crate = plugin.getCrateManager().getCrate(crateId);
        String title = "§8§lOduller §7| §f" + (crate != null ? crate.getId() : "?");
        Inventory inv = Bukkit.createInventory(this, 54, title);
        for (int i = 0; i < 54; i++) inv.setItem(i, GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE));
        if (crate == null) {
            inv.setItem(22, GuiUtil.item(Material.BARRIER, "&cKasa bulunamadi"));
            inv.setItem(45, GuiUtil.backButton());
            return inv;
        }
        double total = crate.totalChance();
        int slot = 0;
        for (Reward reward : crate.getRewards().values()) {
            if (slot >= 45) break;
            double percent = total > 0 ? reward.getChance() / total * 100 : 0;
            inv.setItem(slot++, reward.toPreviewItem(total));
            // lore'a id ekle (alt bilgi)
        }
        inv.setItem(45, GuiUtil.backButton());
        inv.setItem(49, GuiUtil.item(Material.GREEN_CONCRETE, "&a&lYENI ODUL",
                "&7Komut: &f/kasadm odul-ekle <kasa> <id> <sans> <material>"));
        inv.setItem(53, GuiUtil.closeButton());
        return inv;
    }

    private Inventory buildAdminRewardEdit() {
        Crate crate = plugin.getCrateManager().getCrate(crateId);
        Reward reward = crate != null ? crate.getReward(rewardId) : null;
        String title = "§8§lOdul §7| §f" + (rewardId != null ? rewardId : "?");
        Inventory inv = Bukkit.createInventory(this, 27, title);
        for (int i = 0; i < 27; i++) inv.setItem(i, GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE));
        if (reward == null) {
            inv.setItem(13, GuiUtil.item(Material.BARRIER, "&cOdul bulunamadi"));
            inv.setItem(22, GuiUtil.backButton());
            return inv;
        }
        double total = crate.totalChance();
        inv.setItem(4, reward.toPreviewItem(total));
        inv.setItem(11, GuiUtil.item(Material.NAME_TAG, "&eAd / Sans / Miktar",
                "&7Komutlarla degistir:",
                "&f/kasadm odul-set <kasa> <id> ad <yeni>",
                "&f/kasadm odul-set <kasa> <id> sans <0-100>",
                "&f/kasadm odul-set <kasa> <id> miktar <1-64>",
                "&f/kasadm odul-set <kasa> <id> material <MAT>"));
        inv.setItem(15, GuiUtil.item(Material.RED_CONCRETE, "&c&lODULU SIL",
                "&7Bu odul kalici silinir."));
        inv.setItem(22, GuiUtil.backButton());
        return inv;
    }

    private Inventory buildConfirmDelete() {
        String title = "§8§lOnayla §7| §f" + crateId;
        Inventory inv = Bukkit.createInventory(this, 27, title);
        for (int i = 0; i < 27; i++) inv.setItem(i, GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE));
        inv.setItem(13, GuiUtil.item(Material.PAPER, "&f&lEmin misin?",
                "&7Kasa: &e" + crateId,
                "&7Bu islem geri alinamaz!"));
        inv.setItem(11, GuiUtil.item(Material.GREEN_CONCRETE, "&a&lEVET, SIL"));
        inv.setItem(15, GuiUtil.item(Material.RED_CONCRETE, "&c&lHAYIR, VAZGEC"));
        inv.setItem(26, GuiUtil.backButton());
        return inv;
    }

    public static String strip(String text) {
        if (text == null) return "";
        return org.bukkit.ChatColor.stripColor(text.replace('&', '§'));
    }

    private String formatMoney(double amount) {
        if (amount == Math.floor(amount)) return String.format("%,d", (long) amount);
        return String.format("%,.2f", amount);
    }

    // state
    public Screen getScreen() { return screen; }
    public String getCrateId() { return crateId; }
    public void setCrateId(String crateId) { this.crateId = crateId; }
    public String getRewardId() { return rewardId; }
    public void setRewardId(String rewardId) { this.rewardId = rewardId; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public List<Reward> getOffer() { return offer; }
    public Reward getChosen() { return chosen; }
    public void setChosen(Reward chosen) { this.chosen = chosen; }
}
