/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryHolder
 *  org.bukkit.inventory.ItemStack
 */
package com.avrex.crates.gui;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.gui.GuiUtil;
import com.avrex.crates.model.Crate;
import com.avrex.crates.model.Reward;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class CrateGui
implements InventoryHolder {
    private final AvrexCrates plugin;
    private Screen screen = Screen.LIST;
    private String crateId;
    private String rewardId;
    private int page = 0;
    private Inventory inventory;
    private final List<Reward> offer = new ArrayList<Reward>();
    private Reward chosen;

    public CrateGui(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    public Inventory getInventory() {
        return this.inventory;
    }

    public void open(Player player, Screen screen) {
        Inventory inv;
        this.screen = screen;
        this.inventory = inv = this.build(screen, player);
        player.openInventory(inv);
    }

    public void open(Player player, Screen screen, String crateId) {
        this.crateId = crateId;
        this.open(player, screen);
    }

    private Inventory build(Screen screen, Player viewer) {
        return switch (screen.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> this.buildList(viewer);
            case 1 -> this.buildPreview();
            case 2 -> this.buildOpening();
            case 3 -> this.buildAdminList();
            case 4 -> this.buildAdminEdit();
            case 5 -> this.buildAdminRewardList();
            case 6 -> this.buildAdminRewardEdit();
            case 7 -> this.buildConfirmDelete();
        };
    }

    private Inventory buildList(Player viewer) {
        String title = "\u00a78\u00a7lKasalar";
        Inventory inv = Bukkit.createInventory((InventoryHolder)this, (int)54, (String)title);
        for (int i = 0; i < 54; ++i) {
            inv.setItem(i, GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE));
        }
        List<Crate> crates = this.plugin.getCrateManager().getEnabledCrates();
        int slot = 10;
        for (Crate crate : crates) {
            if (slot > 43) break;
            int keys = this.plugin.getKeyManager().getKeys(viewer, crate);
            Material mat = Material.matchMaterial((String)crate.getBlockMaterial());
            if (mat == null) {
                mat = Material.CHEST;
            }
            inv.setItem(slot, GuiUtil.item(mat, crate.getDisplayName(), new String[]{"&7Oduller: &f" + crate.getRewards().size(), "&7Anahtarin: &e" + keys, "&7Gerekli anahtar: &f" + crate.getRequiredKeys(), crate.getMoneyCost() > 0.0 ? "&7Ucret: &e" + this.formatMoney(crate.getMoneyCost()) : "&7Ucret: &aUcretsiz", "", "&aTikla: onizleme + ac"}));
            if (++slot == 17) {
                slot = 19;
            }
            if (slot == 26) {
                slot = 28;
            }
            if (slot != 35) continue;
            slot = 37;
        }
        inv.setItem(4, GuiUtil.item(Material.BEACON, "&a&lAvrexCrates", "&7Bir kasa sec ve odulleri gor."));
        inv.setItem(49, GuiUtil.closeButton());
        return inv;
    }

    private Inventory buildPreview() {
        Material filler;
        Crate crate = this.plugin.getCrateManager().getCrate(this.crateId);
        if (crate == null) {
            crate = this.plugin.getCrateManager().getEnabledCrates().stream().findFirst().orElse(null);
        }
        String title = "\u00a78" + CrateGui.strip(crate != null ? crate.getPreviewTitle() : "Kasalar");
        int size = crate != null ? crate.getPreviewSize() : 45;
        Inventory inv = Bukkit.createInventory((InventoryHolder)this, (int)size, (String)title);
        Material material = filler = crate != null ? Material.matchMaterial((String)crate.getPreviewFiller()) : Material.GRAY_STAINED_GLASS_PANE;
        if (filler == null) {
            filler = Material.GRAY_STAINED_GLASS_PANE;
        }
        for (int i = 0; i < size; ++i) {
            inv.setItem(i, GuiUtil.filler(filler));
        }
        if (crate == null) {
            inv.setItem(size / 2, GuiUtil.item(Material.BARRIER, "&cKasa bulunamadi", new String[0]));
            return inv;
        }
        double total = crate.totalChance();
        int slot = 0;
        for (Reward reward : crate.getRewards().values()) {
            if (slot >= size - 9) break;
            while (slot < size && inv.getItem(slot) != null && !this.isFiller(inv.getItem(slot), filler)) {
                ++slot;
            }
            if (slot >= size - 9) break;
            inv.setItem(slot, reward.toPreviewItem(total));
            ++slot;
        }
        int bottom = size - 9;
        inv.setItem(bottom + 2, GuiUtil.item(Material.ENDER_CHEST, "&a&lKASAYI AC", new String[]{"&7Gerekli anahtar: &e" + crate.getRequiredKeys(), crate.getMoneyCost() > 0.0 ? "&7Ucret: &e" + this.formatMoney(crate.getMoneyCost()) : "&7Ucret: &aUcretsiz", "", "&aTikla ve sansini dene!"}));
        inv.setItem(bottom + 4, GuiUtil.item(Material.CHEST, crate.getDisplayName(), "&7Odul sayisi: &f" + crate.getRewards().size()));
        inv.setItem(bottom + 6, GuiUtil.backButton());
        return inv;
    }

    private boolean isFiller(ItemStack item, Material filler) {
        return item != null && item.getType() == filler;
    }

    private Inventory buildOpening() {
        Crate crate = this.plugin.getCrateManager().getCrate(this.crateId);
        String title = "\u00a78" + CrateGui.strip(crate != null ? crate.getDisplayName() : "Kasa") + " \u00a77| \u00a7aSec";
        Inventory inv = Bukkit.createInventory((InventoryHolder)this, (int)27, (String)title);
        for (int i = 0; i < 27; ++i) {
            inv.setItem(i, GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE));
        }
        int[] slots = new int[]{11, 13, 15};
        for (int i = 0; i < Math.min(this.offer.size(), 3); ++i) {
            inv.setItem(slots[i], this.offer.get(i).toItemStack());
        }
        inv.setItem(22, GuiUtil.item(Material.PAPER, "&eBir odul sec!", "&7Secimin kalici, dikkatli ol."));
        return inv;
    }

    private Inventory buildAdminList() {
        int totalPages;
        String title = "\u00a78\u00a7lKasa Yonetimi";
        Inventory inv = Bukkit.createInventory((InventoryHolder)this, (int)54, (String)title);
        for (int i = 0; i < 54; ++i) {
            inv.setItem(i, GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE));
        }
        ArrayList<Crate> crates = new ArrayList<Crate>(this.plugin.getCrateManager().getCrates());
        crates.sort(Comparator.comparing(Crate::getId));
        int perPage = 45;
        int start = this.page * perPage;
        int end = Math.min(start + perPage, crates.size());
        int slot = 0;
        for (int i = start; i < end; ++i) {
            Crate crate = (Crate)crates.get(i);
            Material mat = Material.matchMaterial((String)crate.getBlockMaterial());
            if (mat == null) {
                mat = Material.CHEST;
            }
            inv.setItem(slot++, GuiUtil.item(mat, crate.getDisplayName(), "&7ID: &f" + crate.getId(), "&7Durum: " + (crate.isEnabled() ? "&aAcik" : "&cKapali"), "&7Blok: &f" + crate.getBlockMaterial(), "&7Oduller: &f" + crate.getRewards().size(), "&7Animasyon: &f" + crate.getAnimation(), "", "&eTikla: duzenle"));
        }
        inv.setItem(45, GuiUtil.item(Material.GREEN_CONCRETE, "&a&lYENI KASA", "&7Komutla: /kasadm olustur <id>"));
        inv.setItem(49, GuiUtil.item(Material.ARROW, "&eYenile", "&7Sayfayi " + (this.page + 1) + ". sayfa"));
        inv.setItem(53, GuiUtil.closeButton());
        if (this.page > 0) {
            inv.setItem(46, GuiUtil.item(Material.ARROW, "&eOnceki Sayfa", new String[0]));
        }
        if (this.page < (totalPages = Math.max(1, (int)Math.ceil((double)crates.size() / (double)perPage))) - 1) {
            inv.setItem(52, GuiUtil.item(Material.ARROW, "&aSonraki Sayfa", new String[0]));
        }
        return inv;
    }

    private Inventory buildAdminEdit() {
        Crate crate = this.plugin.getCrateManager().getCrate(this.crateId);
        String title = "\u00a78\u00a7lDuzenle \u00a77| \u00a7f" + (crate != null ? crate.getId() : "?");
        Inventory inv = Bukkit.createInventory((InventoryHolder)this, (int)54, (String)title);
        for (int i = 0; i < 54; ++i) {
            inv.setItem(i, GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE));
        }
        if (crate == null) {
            inv.setItem(22, GuiUtil.item(Material.BARRIER, "&cKasa bulunamadi", new String[0]));
            inv.setItem(45, GuiUtil.backButton());
            return inv;
        }
        inv.setItem(4, GuiUtil.item(Material.matchMaterial((String)crate.getBlockMaterial()) != null ? Material.matchMaterial((String)crate.getBlockMaterial()) : Material.CHEST, crate.getDisplayName(), "&7ID: &f" + crate.getId(), "&7Dosya: &fcrates/" + crate.getId() + ".yml"));
        inv.setItem(10, GuiUtil.item(Material.NAME_TAG, "&eGorunen Ad", "&7Sohbete yazarak degistir.", "&7Komut: &f/kasadm setname <kasa> <yeni ad>"));
        inv.setItem(11, GuiUtil.item(crate.isEnabled() ? Material.LIME_DYE : Material.GRAY_DYE, "&eDurum: " + (crate.isEnabled() ? "&aAcik" : "&cKapali"), "&7Tikla: ac/kapat"));
        inv.setItem(12, GuiUtil.item(Material.CHEST, "&eBlok Turu", "&7Su an: &f" + crate.getBlockMaterial(), "&7Komut: &f/kasadm setblock <kasa> <material>"));
        inv.setItem(13, GuiUtil.item(Material.FIREWORK_ROCKET, "&eAnimasyon", "&7Su an: &f" + crate.getAnimation(), "&7secilebilir | hizli-donme", "&7yavas-donme | tek-atama", "&7Komut: &f/kasadm setanim <kasa> <tur>"));
        inv.setItem(14, GuiUtil.item(Material.TRIPWIRE_HOOK, "&eAnahtar", "&7Tur: &f" + (crate.getKey() != null ? crate.getKey().getType() : "-"), "&7Ad: &f" + (crate.getKey() != null ? CrateGui.strip(crate.getKey().getDisplayName()) : "-"), "&7Komutlar: &f/kasadm setkey ..."));
        inv.setItem(15, GuiUtil.item(Material.GOLD_INGOT, "&eUcret / Bekleme", "&7Para: &e" + this.formatMoney(crate.getMoneyCost()), "&7Bekleme: &f" + crate.getCooldownSeconds() + "sn", "&7Komut: &f/kasadm setcost <kasa> <para> <sn>"));
        inv.setItem(16, GuiUtil.item(Material.ENDER_EYE, "&eHologram", "&7Durum: " + (crate.isHologramEnabled() ? "&aAcik" : "&cKapali"), "&7Komut: &f/kasadm setholo <kasa> on|off"));
        inv.setItem(19, GuiUtil.item(Material.BOOK, "&a&lOdulleri Duzenle", "&7Odul sayisi: &f" + crate.getRewards().size(), "&7Tikla: odul listesi"));
        inv.setItem(20, GuiUtil.item(Material.PAPER, "&eOnizleme Menusu", "&7Baslik: &f" + CrateGui.strip(crate.getPreviewTitle()), "&7Boyut: &f" + crate.getPreviewSize()));
        inv.setItem(24, GuiUtil.item(Material.RED_CONCRETE, "&c&lKASAYI SIL", "&7Kalici olarak silinir!"));
        inv.setItem(45, GuiUtil.backButton());
        inv.setItem(49, GuiUtil.item(Material.ARROW, "&eYenile", new String[0]));
        inv.setItem(53, GuiUtil.closeButton());
        return inv;
    }

    private Inventory buildAdminRewardList() {
        Crate crate = this.plugin.getCrateManager().getCrate(this.crateId);
        String title = "\u00a78\u00a7lOduller \u00a77| \u00a7f" + (crate != null ? crate.getId() : "?");
        Inventory inv = Bukkit.createInventory((InventoryHolder)this, (int)54, (String)title);
        for (int i = 0; i < 54; ++i) {
            inv.setItem(i, GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE));
        }
        if (crate == null) {
            inv.setItem(22, GuiUtil.item(Material.BARRIER, "&cKasa bulunamadi", new String[0]));
            inv.setItem(45, GuiUtil.backButton());
            return inv;
        }
        double total = crate.totalChance();
        int slot = 0;
        for (Reward reward : crate.getRewards().values()) {
            if (slot >= 45) break;
            double percent = total > 0.0 ? reward.getChance() / total * 100.0 : 0.0;
            inv.setItem(slot++, reward.toPreviewItem(total));
        }
        inv.setItem(45, GuiUtil.backButton());
        inv.setItem(49, GuiUtil.item(Material.GREEN_CONCRETE, "&a&lYENI ODUL", "&7Komut: &f/kasadm odul-ekle <kasa> <id> <sans> <material>"));
        inv.setItem(53, GuiUtil.closeButton());
        return inv;
    }

    private Inventory buildAdminRewardEdit() {
        Crate crate = this.plugin.getCrateManager().getCrate(this.crateId);
        Reward reward = crate != null ? crate.getReward(this.rewardId) : null;
        String title = "\u00a78\u00a7lOdul \u00a77| \u00a7f" + (this.rewardId != null ? this.rewardId : "?");
        Inventory inv = Bukkit.createInventory((InventoryHolder)this, (int)27, (String)title);
        for (int i = 0; i < 27; ++i) {
            inv.setItem(i, GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE));
        }
        if (reward == null) {
            inv.setItem(13, GuiUtil.item(Material.BARRIER, "&cOdul bulunamadi", new String[0]));
            inv.setItem(22, GuiUtil.backButton());
            return inv;
        }
        double total = crate.totalChance();
        inv.setItem(4, reward.toPreviewItem(total));
        inv.setItem(11, GuiUtil.item(Material.NAME_TAG, "&eAd / Sans / Miktar", "&7Komutlarla degistir:", "&f/kasadm odul-set <kasa> <id> ad <yeni>", "&f/kasadm odul-set <kasa> <id> sans <0-100>", "&f/kasadm odul-set <kasa> <id> miktar <1-64>", "&f/kasadm odul-set <kasa> <id> material <MAT>"));
        inv.setItem(15, GuiUtil.item(Material.RED_CONCRETE, "&c&lODULU SIL", "&7Bu odul kalici silinir."));
        inv.setItem(22, GuiUtil.backButton());
        return inv;
    }

    private Inventory buildConfirmDelete() {
        String title = "\u00a78\u00a7lOnayla \u00a77| \u00a7f" + this.crateId;
        Inventory inv = Bukkit.createInventory((InventoryHolder)this, (int)27, (String)title);
        for (int i = 0; i < 27; ++i) {
            inv.setItem(i, GuiUtil.filler(Material.GRAY_STAINED_GLASS_PANE));
        }
        inv.setItem(13, GuiUtil.item(Material.PAPER, "&f&lEmin misin?", "&7Kasa: &e" + this.crateId, "&7Bu islem geri alinamaz!"));
        inv.setItem(11, GuiUtil.item(Material.GREEN_CONCRETE, "&a&lEVET, SIL", new String[0]));
        inv.setItem(15, GuiUtil.item(Material.RED_CONCRETE, "&c&lHAYIR, VAZGEC", new String[0]));
        inv.setItem(26, GuiUtil.backButton());
        return inv;
    }

    public static String strip(String text) {
        if (text == null) {
            return "";
        }
        return ChatColor.stripColor((String)text.replace('&', '\u00a7'));
    }

    private String formatMoney(double amount) {
        if (amount == Math.floor(amount)) {
            return String.format("%,d", (long)amount);
        }
        return String.format("%,.2f", amount);
    }

    public Screen getScreen() {
        return this.screen;
    }

    public String getCrateId() {
        return this.crateId;
    }

    public void setCrateId(String crateId) {
        this.crateId = crateId;
    }

    public String getRewardId() {
        return this.rewardId;
    }

    public void setRewardId(String rewardId) {
        this.rewardId = rewardId;
    }

    public int getPage() {
        return this.page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public List<Reward> getOffer() {
        return this.offer;
    }

    public Reward getChosen() {
        return this.chosen;
    }

    public void setChosen(Reward chosen) {
        this.chosen = chosen;
    }

    public static enum Screen {
        LIST,
        PREVIEW,
        OPENING,
        ADMIN_LIST,
        ADMIN_EDIT,
        ADMIN_REWARD_LIST,
        ADMIN_REWARD_EDIT,
        CONFIRM_DELETE;

    }
}

