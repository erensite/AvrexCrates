/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.block.Block
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.jetbrains.annotations.NotNull
 */
package com.avrex.crates.command;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.gui.CrateGui;
import com.avrex.crates.manager.AdminEditor;
import com.avrex.crates.manager.CrateManager;
import com.avrex.crates.model.Crate;
import com.avrex.crates.model.Reward;
import com.avrex.crates.util.MessageUtil;
import java.util.Locale;
import java.util.Random;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class KasaCommandHandler
implements CommandExecutor {
    private final AvrexCrates plugin;

    public KasaCommandHandler(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        String cmd;
        return switch (cmd = command.getName().toLowerCase(Locale.ROOT)) {
            case "kasa" -> this.handleKasa(sender, args);
            case "kasamenu" -> this.handleKasaMenu(sender);
            case "anahtar" -> this.handleAnahtar(sender, args);
            case "kasadm" -> this.handleAdmin(sender, args);
            default -> false;
        };
    }

    private boolean handleKasa(CommandSender sender, String[] args) {
        String sub;
        if (!(sender instanceof Player)) {
            MessageUtil.send(sender, this.prefix() + this.msg("only-players"));
            return true;
        }
        Player player = (Player)sender;
        if (!player.hasPermission("avrexcrates.use")) {
            MessageUtil.send((CommandSender)player, this.prefix() + this.msg("no-permission"));
            return true;
        }
        if (args.length == 0) {
            this.openList(player);
            return true;
        }
        switch (sub = args[0].toLowerCase(Locale.ROOT)) {
            case "menu": 
            case "list": 
            case "liste": {
                this.openList(player);
                break;
            }
            case "ac": 
            case "open": {
                if (args.length < 2) {
                    MessageUtil.send((CommandSender)player, this.prefix() + "&cKullanim: &f/kasa ac <kasa>");
                    return true;
                }
                Crate crate = this.plugin.getCrateManager().getCrate(args[1]);
                if (crate == null) {
                    MessageUtil.send((CommandSender)player, this.prefix() + this.msg("crate-not-found").replace("%crate%", args[1]));
                    return true;
                }
                this.plugin.getService().startOpen(player, crate, null);
                break;
            }
            case "onizleme": 
            case "preview": 
            case "oduller": {
                if (args.length < 2) {
                    MessageUtil.send((CommandSender)player, this.prefix() + "&cKullanim: &f/kasa onizleme <kasa>");
                    return true;
                }
                Crate crate = this.plugin.getCrateManager().getCrate(args[1]);
                if (crate == null) {
                    MessageUtil.send((CommandSender)player, this.prefix() + this.msg("crate-not-found").replace("%crate%", args[1]));
                    return true;
                }
                CrateGui gui = new CrateGui(this.plugin);
                gui.setCrateId(crate.getId());
                gui.open(player, CrateGui.Screen.PREVIEW);
                break;
            }
            case "info": 
            case "yardim": 
            case "help": {
                this.sendHelp(player);
                break;
            }
            default: {
                Crate crate = this.plugin.getCrateManager().getCrate(sub);
                if (crate != null) {
                    CrateGui gui = new CrateGui(this.plugin);
                    gui.setCrateId(crate.getId());
                    gui.open(player, CrateGui.Screen.PREVIEW);
                    break;
                }
                this.sendHelp(player);
            }
        }
        return true;
    }

    private boolean handleKasaMenu(CommandSender sender) {
        if (!(sender instanceof Player)) {
            MessageUtil.send(sender, this.prefix() + this.msg("only-players"));
            return true;
        }
        Player player = (Player)sender;
        if (!player.hasPermission("avrexcrates.use")) {
            MessageUtil.send((CommandSender)player, this.prefix() + this.msg("no-permission"));
            return true;
        }
        this.openList(player);
        return true;
    }

    private void openList(Player player) {
        CrateGui gui = new CrateGui(this.plugin);
        gui.open(player, CrateGui.Screen.LIST);
    }

    private void sendHelp(Player player) {
        MessageUtil.send((CommandSender)player, this.prefix() + "&a&lAvrexCrates Yardim");
        MessageUtil.send((CommandSender)player, " &f/kasa &7- Kasa menusunu acar");
        MessageUtil.send((CommandSender)player, " &f/kasa <kasa> &7- Kasa onizlemesini acar");
        MessageUtil.send((CommandSender)player, " &f/kasa ac <kasa> &7- Kasayi acar");
        MessageUtil.send((CommandSender)player, " &f/kasa onizleme <kasa> &7- Odulleri gosterir");
        MessageUtil.send((CommandSender)player, " &f/anahtar bak &7- Anahtarlarini gosterir");
        MessageUtil.send((CommandSender)player, " &f/kasadm &7- Yonetim menusu (yetkili)");
    }

    /*
     * Enabled aggressive block sorting
     */
    private boolean handleAnahtar(CommandSender sender, String[] args) {
        String sub;
        if (args.length == 0) {
            if (sender instanceof Player) {
                Player player = (Player)sender;
                this.sendKeyInfo(sender, (OfflinePlayer)player);
                return true;
            }
            MessageUtil.send(sender, this.prefix() + "&cKullanim: /anahtar bak <oyuncu>");
            return true;
        }
        switch (sub = args[0].toLowerCase(Locale.ROOT)) {
            case "bak": 
            case "check": 
            case "bilgi": {
                OfflinePlayer target;
                if (args.length >= 2) {
                    Player p;
                    target = Bukkit.getOfflinePlayer((String)args[1]);
                    if (!sender.hasPermission("avrexcrates.admin") && sender instanceof Player && (p = (Player)sender).getUniqueId().equals(target.getUniqueId())) {
                        // empty if block
                    }
                } else {
                    if (!(sender instanceof Player)) {
                        MessageUtil.send(sender, this.prefix() + "&cKullanim: /anahtar bak <oyuncu>");
                        return true;
                    }
                    Player player = (Player)sender;
                    target = player;
                }
                this.sendKeyInfo(sender, target);
                return true;
            }
            case "ver": 
            case "give": {
                if (!this.require(sender, "avrexcrates.key.give")) {
                    return true;
                }
                if (args.length < 3) {
                    this.usage(sender, "/anahtar ver <oyuncu> <kasa> [miktar]");
                    return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer((String)args[1]);
                Crate crate = this.plugin.getCrateManager().getCrate(args[2]);
                if (crate == null) {
                    this.crateNotFound(sender, args[2]);
                    return true;
                }
                int amount = this.parseAmount(args, 3, 1);
                this.plugin.getKeyManager().give(target, crate, amount);
                MessageUtil.send(sender, this.prefix() + this.msg("key-given").replace("%player%", target.getName() != null ? target.getName() : args[1]).replace("%amount%", String.valueOf(amount)).replace("%key%", MessageUtil.plain(crate.getKey() != null ? crate.getKey().getDisplayName() : crate.getId())));
                if (target.getPlayer() == null) return true;
                MessageUtil.send((CommandSender)target.getPlayer(), this.prefix() + "&a" + amount + " adet &f" + MessageUtil.plain(crate.getKey() != null ? crate.getKey().getDisplayName() : crate.getId()) + " &7kazandin!");
                return true;
            }
            case "al": 
            case "take": {
                if (!this.require(sender, "avrexcrates.key.take")) {
                    return true;
                }
                if (args.length < 3) {
                    this.usage(sender, "/anahtar al <oyuncu> <kasa> [miktar]");
                    return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer((String)args[1]);
                Crate crate = this.plugin.getCrateManager().getCrate(args[2]);
                if (crate == null) {
                    this.crateNotFound(sender, args[2]);
                    return true;
                }
                int amount = this.parseAmount(args, 3, 1);
                Player online = target.getPlayer();
                boolean ok = online != null ? this.plugin.getKeyManager().take(online, crate, amount) : false;
                MessageUtil.send(sender, this.prefix() + (ok ? this.msg("key-taken").replace("%player%", args[1]).replace("%amount%", String.valueOf(amount)).replace("%key%", MessageUtil.plain(crate.getKey() != null ? crate.getKey().getDisplayName() : crate.getId())) : "&cYetersiz anahtar veya oyuncu cevrimdisi (fiziksel anahtar)."));
                return true;
            }
            case "ayarla": 
            case "set": {
                if (!this.require(sender, "avrexcrates.key.give")) {
                    return true;
                }
                if (args.length < 4) {
                    this.usage(sender, "/anahtar ayarla <oyuncu> <kasa> <miktar>");
                    return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer((String)args[1]);
                Crate crate = this.plugin.getCrateManager().getCrate(args[2]);
                if (crate == null) {
                    this.crateNotFound(sender, args[2]);
                    return true;
                }
                int amount = this.parseIntSafe(args[3], 0);
                Player online = target.getPlayer();
                if (online != null) {
                    this.plugin.getKeyManager().set(online, crate, amount);
                } else if (crate.getKey() != null && crate.getKey().isVirtual()) {
                    this.plugin.getKeyManager().setVirtual(target.getUniqueId(), crate.getId(), amount);
                }
                MessageUtil.send(sender, this.prefix() + this.msg("key-set").replace("%player%", args[1]).replace("%amount%", String.valueOf(amount)));
                return true;
            }
            case "tumunever": 
            case "giveall": {
                if (!this.require(sender, "avrexcrates.key.give")) {
                    return true;
                }
                if (args.length < 3) {
                    this.usage(sender, "/anahtar tumunever <kasa> [miktar]");
                    return true;
                }
                Crate crate = this.plugin.getCrateManager().getCrate(args[1]);
                if (crate == null) {
                    this.crateNotFound(sender, args[1]);
                    return true;
                }
                int amount = this.parseAmount(args, 2, 1);
                for (Player p : Bukkit.getOnlinePlayers()) {
                    this.plugin.getKeyManager().give(p, crate, amount);
                }
                MessageUtil.send(sender, this.prefix() + this.msg("key-all-given").replace("%amount%", String.valueOf(amount)).replace("%key%", MessageUtil.plain(crate.getKey() != null ? crate.getKey().getDisplayName() : crate.getId())));
                return true;
            }
            case "sifirla": 
            case "reset": {
                if (!this.require(sender, "avrexcrates.key.reset")) {
                    return true;
                }
                if (args.length < 2) {
                    this.usage(sender, "/anahtar sifirla <oyuncu>");
                    return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer((String)args[1]);
                this.plugin.getKeyManager().resetAll(target.getUniqueId());
                MessageUtil.send(sender, this.prefix() + this.msg("keys-reset").replace("%player%", args[1]));
                return true;
            }
        }
        this.usage(sender, "/anahtar [bak|ver|al|ayarla|tumunever|sifirla] ...");
        return true;
    }

    private void sendKeyInfo(CommandSender sender, OfflinePlayer target) {
        StringBuilder sb = new StringBuilder();
        for (Crate crate : this.plugin.getCrateManager().getCrates()) {
            int keys = this.plugin.getKeyManager().getKeys(target, crate);
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(MessageUtil.plain(crate.getDisplayName())).append(": ").append(keys);
        }
        MessageUtil.send(sender, this.prefix() + this.msg("key-info").replace("%player%", target.getName() != null ? target.getName() : "?").replace("%keys%", sb.isEmpty() ? "yok" : sb.toString()));
    }

    private boolean handleAdmin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("avrexcrates.admin")) {
            MessageUtil.send(sender, this.prefix() + this.msg("no-permission"));
            return true;
        }
        if (args.length == 0) {
            if (sender instanceof Player) {
                Player player = (Player)sender;
                CrateGui gui = new CrateGui(this.plugin);
                gui.open(player, CrateGui.Screen.ADMIN_LIST);
            } else {
                this.sendAdminHelp(sender);
            }
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        CrateManager cm = this.plugin.getCrateManager();
        AdminEditor editor = this.plugin.getAdminEditor();
        switch (sub) {
            case "menu": {
                if (sender instanceof Player) {
                    Player player = (Player)sender;
                    CrateGui gui = new CrateGui(this.plugin);
                    gui.open(player, CrateGui.Screen.ADMIN_LIST);
                    break;
                }
                MessageUtil.send(sender, this.prefix() + "&cSadece oyuncular menu acabilir.");
                break;
            }
            case "reload": {
                this.plugin.reloadAll();
                MessageUtil.send(sender, this.prefix() + this.msg("reloaded").replace("%count%", String.valueOf(cm.size())));
                break;
            }
            case "list": 
            case "liste": {
                MessageUtil.send(sender, this.prefix() + "&aKasalar (" + cm.size() + "):");
                for (Crate c : cm.getCrates()) {
                    MessageUtil.send(sender, " &f" + c.getId() + " &7- " + MessageUtil.plain(c.getDisplayName()) + " &7(" + c.getRewards().size() + " odul, " + (c.isEnabled() ? "&aAcik" : "&cKapali") + "&7)");
                }
                break;
            }
            case "olustur": 
            case "create": {
                if (args.length < 2) {
                    this.usage(sender, "/kasadm olustur <id> [gorunen-ad] [blok] [fiziksel|sanal]");
                    return true;
                }
                String id = args[1];
                String display = args.length >= 3 ? this.join(args, 2, args.length - (this.hasBlockArg(args) ? 2 : 0)) : id;
                String block = "CHEST";
                String keyType = "fiziksel";
                for (int i = 2; i < args.length; ++i) {
                    if (Material.matchMaterial((String)args[i]) != null) {
                        block = args[i].toUpperCase(Locale.ROOT);
                    }
                    if (args[i].equalsIgnoreCase("sanal") || args[i].equalsIgnoreCase("virtual")) {
                        keyType = "sanal";
                    }
                    if (!args[i].equalsIgnoreCase("fiziksel") && !args[i].equalsIgnoreCase("physical")) continue;
                    keyType = "fiziksel";
                }
                if (display.isBlank()) {
                    display = id;
                }
                boolean ok = cm.createCrateFile(id, display, block, keyType);
                MessageUtil.send(sender, this.prefix() + (ok ? this.msg("crate-created").replace("%crate%", id) : "&cKasa olusturulamadi (ayni ID zaten var olabilir)."));
                break;
            }
            case "sil": 
            case "delete": {
                if (args.length < 2) {
                    this.usage(sender, "/kasadm sil <kasa>");
                    return true;
                }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) {
                    this.crateNotFound(sender, args[1]);
                    return true;
                }
                boolean ok = cm.deleteCrate(crate.getId());
                this.plugin.getPlacedManager().getLocationsOf(crate.getId()).forEach(loc -> {
                    this.plugin.getPlacedManager().remove((Location)loc);
                    this.plugin.getHologramManager().removeFor((Location)loc);
                });
                MessageUtil.send(sender, this.prefix() + (ok ? this.msg("crate-deleted").replace("%crate%", crate.getId()) : "&cSilinemedi."));
                break;
            }
            case "yerlestir": 
            case "place": 
            case "setblock": {
                if (!(sender instanceof Player)) {
                    MessageUtil.send(sender, this.prefix() + this.msg("only-players"));
                    return true;
                }
                Player player = (Player)sender;
                if (args.length < 2) {
                    this.usage(sender, "/kasadm yerlestir <kasa> (baktigin bloga yerlestirir)");
                    return true;
                }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) {
                    this.crateNotFound(sender, args[1]);
                    return true;
                }
                Block targetBlock = player.getTargetBlockExact(6);
                if (targetBlock == null) {
                    MessageUtil.send((CommandSender)player, this.prefix() + "&cBir bloga bakiyor olmalisin!");
                    return true;
                }
                Material mat = Material.matchMaterial((String)crate.getBlockMaterial());
                if (mat == null) {
                    mat = Material.CHEST;
                }
                targetBlock.setType(mat);
                this.plugin.getPlacedManager().place(targetBlock.getLocation(), crate.getId());
                this.plugin.getHologramManager().spawnFor(targetBlock.getLocation(), crate);
                MessageUtil.send((CommandSender)player, this.prefix() + this.msg("crate-placed").replace("%crate%", crate.getId()));
                break;
            }
            case "kaldir": 
            case "remove": {
                if (!(sender instanceof Player)) {
                    MessageUtil.send(sender, this.prefix() + this.msg("only-players"));
                    return true;
                }
                Player player = (Player)sender;
                Block targetBlock = player.getTargetBlockExact(6);
                if (targetBlock == null) {
                    MessageUtil.send((CommandSender)player, this.prefix() + "&cBir bloga bakiyor olmalisin!");
                    return true;
                }
                if (!this.plugin.getPlacedManager().isCrateBlock(targetBlock.getLocation())) {
                    MessageUtil.send((CommandSender)player, this.prefix() + "&cBu blok bir kasa degil.");
                    return true;
                }
                this.plugin.getPlacedManager().remove(targetBlock.getLocation());
                this.plugin.getHologramManager().removeFor(targetBlock.getLocation());
                MessageUtil.send((CommandSender)player, this.prefix() + this.msg("crate-removed").replace("%crate%", ""));
                break;
            }
            case "setname": {
                if (args.length < 3) {
                    this.usage(sender, "/kasadm setname <kasa> <yeni ad>");
                    return true;
                }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) {
                    this.crateNotFound(sender, args[1]);
                    return true;
                }
                editor.setDisplayName(crate, this.join(args, 2, args.length));
                MessageUtil.send(sender, this.prefix() + "&aGorunen ad guncellendi: &f" + args[1]);
                break;
            }
            case "setblockmaterial": {
                if (args.length < 3) {
                    this.usage(sender, "/kasadm setblockmaterial <kasa> <material>");
                    return true;
                }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) {
                    this.crateNotFound(sender, args[1]);
                    return true;
                }
                editor.setBlockMaterial(crate, args[2]);
                MessageUtil.send(sender, this.prefix() + "&aBlok turu guncellendi: &f" + args[2].toUpperCase(Locale.ROOT));
                break;
            }
            case "setanim": 
            case "setanimation": {
                if (args.length < 3) {
                    this.usage(sender, "/kasadm setanim <kasa> <secilebilir|hizli-donme|yavas-donme|tek-atama>");
                    return true;
                }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) {
                    this.crateNotFound(sender, args[1]);
                    return true;
                }
                editor.setAnimation(crate, args[2]);
                MessageUtil.send(sender, this.prefix() + "&aAnimasyon guncellendi: &f" + args[2]);
                break;
            }
            case "setcost": {
                if (args.length < 4) {
                    this.usage(sender, "/kasadm setcost <kasa> <para> <bekleme-sn>");
                    return true;
                }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) {
                    this.crateNotFound(sender, args[1]);
                    return true;
                }
                editor.setCost(crate, this.parseDoubleSafe(args[2], 0.0), this.parseIntSafe(args[3], 0));
                MessageUtil.send(sender, this.prefix() + "&aUcret/bekleme guncellendi.");
                break;
            }
            case "setkeys": {
                if (args.length < 3) {
                    this.usage(sender, "/kasadm setkeys <kasa> <adet>");
                    return true;
                }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) {
                    this.crateNotFound(sender, args[1]);
                    return true;
                }
                editor.setRequiredKeys(crate, this.parseIntSafe(args[2], 1));
                MessageUtil.send(sender, this.prefix() + "&aGerekli anahtar guncellendi.");
                break;
            }
            case "setholo": {
                if (args.length < 3) {
                    this.usage(sender, "/kasadm setholo <kasa> on|off");
                    return true;
                }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) {
                    this.crateNotFound(sender, args[1]);
                    return true;
                }
                boolean on = args[2].equalsIgnoreCase("on") || args[2].equalsIgnoreCase("true") || args[2].equals("1");
                editor.setHologram(crate, on);
                MessageUtil.send(sender, this.prefix() + "&aHologram: " + (on ? "&aAcik" : "&cKapali"));
                break;
            }
            case "setenabled": 
            case "ac": 
            case "kapat": {
                boolean on;
                if (args.length < 2) {
                    this.usage(sender, "/kasadm setenabled <kasa> on|off");
                    return true;
                }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) {
                    this.crateNotFound(sender, args[1]);
                    return true;
                }
                boolean bl = on = sub.equals("ac") || args.length >= 3 && (args[2].equalsIgnoreCase("on") || args[2].equalsIgnoreCase("true"));
                if (sub.equals("kapat")) {
                    on = false;
                }
                editor.setEnabled(crate, on);
                MessageUtil.send(sender, this.prefix() + "&aKasa " + (on ? "acildi" : "kapatildi") + ": &f" + crate.getId());
                break;
            }
            case "setkey": {
                if (args.length < 4) {
                    this.usage(sender, "/kasadm setkey <kasa> <fiziksel|sanal> <material> [itemsadder:id] [nexo:id] [oraxen:id]");
                    return true;
                }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) {
                    this.crateNotFound(sender, args[1]);
                    return true;
                }
                String ia = "";
                String nx = "";
                String ox = "";
                for (int i = 4; i < args.length; ++i) {
                    String a = args[i];
                    if (a.toLowerCase(Locale.ROOT).startsWith("itemsadder:")) {
                        ia = a.substring("itemsadder:".length());
                        continue;
                    }
                    if (a.toLowerCase(Locale.ROOT).startsWith("nexo:")) {
                        nx = a.substring("nexo:".length());
                        continue;
                    }
                    if (!a.toLowerCase(Locale.ROOT).startsWith("oraxen:")) continue;
                    ox = a.substring("oraxen:".length());
                }
                editor.setKey(crate, args[2], null, args[3], ia, nx, ox);
                MessageUtil.send(sender, this.prefix() + "&aAnahtar guncellendi: &f" + crate.getId());
                break;
            }
            case "odul-ekle": 
            case "reward-add": {
                if (args.length < 5) {
                    this.usage(sender, "/kasadm odul-ekle <kasa> <id> <sans> <material> [miktar]");
                    return true;
                }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) {
                    this.crateNotFound(sender, args[1]);
                    return true;
                }
                editor.addReward(crate, args[2], this.parseDoubleSafe(args[3], 1.0), args[4], args.length >= 6 ? this.parseIntSafe(args[5], 1) : 1);
                MessageUtil.send(sender, this.prefix() + "&aOdul eklendi: &f" + args[2]);
                break;
            }
            case "odul-set": 
            case "reward-set": {
                if (args.length < 5) {
                    this.usage(sender, "/kasadm odul-set <kasa> <id> <ad|sans|miktar|material|itemsadder|nexo|oraxen> <deger>");
                    return true;
                }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) {
                    this.crateNotFound(sender, args[1]);
                    return true;
                }
                String value = this.join(args, 4, args.length);
                boolean ok = editor.setRewardField(crate, args[2], args[3], value);
                MessageUtil.send(sender, this.prefix() + (ok ? "&aOdul guncellendi." : "&cGuncellenemedi (alan/deger hatali)."));
                break;
            }
            case "odul-sil": 
            case "reward-delete": {
                if (args.length < 3) {
                    this.usage(sender, "/kasadm odul-sil <kasa> <id>");
                    return true;
                }
                boolean ok = editor.deleteReward(args[1], args[2]);
                MessageUtil.send(sender, this.prefix() + (ok ? "&aOdul silindi." : "&cOdul bulunamadi."));
                break;
            }
            case "odulver": 
            case "giverandom": 
            case "randomreward": {
                Reward reward;
                if (args.length < 3) {
                    this.usage(sender, "/kasadm odulver <oyuncu> <kasa> [odulId]");
                    return true;
                }
                Player target = Bukkit.getPlayerExact((String)args[1]);
                if (target == null) {
                    MessageUtil.send(sender, this.prefix() + "&cOyuncu cevrimdisi: &f" + args[1]);
                    return true;
                }
                Crate crate = cm.getCrate(args[2]);
                if (crate == null) {
                    this.crateNotFound(sender, args[2]);
                    return true;
                }
                if (args.length >= 4) {
                    reward = crate.getReward(args[3]);
                    if (reward == null) {
                        MessageUtil.send(sender, this.prefix() + "&cOdul bulunamadi: &f" + args[3]);
                        return true;
                    }
                } else {
                    reward = crate.pickRandom(new Random());
                }
                this.plugin.getService().giveReward(sender, target, crate, reward);
                MessageUtil.send(sender, this.prefix() + "&aOdul verildi: &f" + reward.getDisplayName());
                break;
            }
            case "yardim": 
            case "help": {
                this.sendAdminHelp(sender);
                break;
            }
            default: {
                MessageUtil.send(sender, this.prefix() + "&cBilinmeyen alt komut: &f" + sub);
                this.sendAdminHelp(sender);
            }
        }
        return true;
    }

    private void sendAdminHelp(CommandSender sender) {
        MessageUtil.send(sender, this.prefix() + "&a&lAvrexCrates Yonetim");
        MessageUtil.send(sender, " &f/kasadm &7- Yonetim menusu");
        MessageUtil.send(sender, " &f/kasadm reload &7- Yeniden yukle");
        MessageUtil.send(sender, " &f/kasadm liste &7- Kasalari listele");
        MessageUtil.send(sender, " &f/kasadm olustur <id> [ad] [blok] [fiziksel|sanal]");
        MessageUtil.send(sender, " &f/kasadm sil <kasa>");
        MessageUtil.send(sender, " &f/kasadm yerlestir <kasa> &7- Baktigin bloga kasa koy");
        MessageUtil.send(sender, " &f/kasadm kaldir &7- Baktigin kasayi kaldir");
        MessageUtil.send(sender, " &f/kasadm setname/setblockmaterial/setanim/setcost/setkeys/setholo/setenabled <kasa> ...");
        MessageUtil.send(sender, " &f/kasadm setkey <kasa> <fiziksel|sanal> <material> [itemsadder:id]");
        MessageUtil.send(sender, " &f/kasadm odul-ekle <kasa> <id> <sans> <material> [miktar]");
        MessageUtil.send(sender, " &f/kasadm odul-set <kasa> <id> <alan> <deger>");
        MessageUtil.send(sender, " &f/kasadm odul-sil <kasa> <id>");
        MessageUtil.send(sender, " &f/kasadm odulver <oyuncu> <kasa> [odulId]");
        MessageUtil.send(sender, " &f/anahtar ver/al/ayarla/tumunever/bak/sifirla ...");
    }

    private boolean require(CommandSender sender, String permission) {
        if (sender.hasPermission(permission)) {
            return true;
        }
        MessageUtil.send(sender, this.prefix() + this.msg("no-permission"));
        return false;
    }

    private void usage(CommandSender sender, String usage) {
        MessageUtil.send(sender, this.prefix() + "&cKullanim: &f" + usage);
    }

    private void crateNotFound(CommandSender sender, String id) {
        MessageUtil.send(sender, this.prefix() + this.msg("crate-not-found").replace("%crate%", id));
    }

    private String prefix() {
        return this.plugin.getConfig().getString("plugin-prefix", "");
    }

    private String msg(String key) {
        return this.plugin.getConfig().getString("messages." + key, key);
    }

    private int parseAmount(String[] args, int index, int def) {
        if (args.length <= index) {
            return def;
        }
        return this.parseIntSafe(args[index], def);
    }

    private int parseIntSafe(String s, int def) {
        try {
            return Integer.parseInt(s);
        }
        catch (Exception e) {
            return def;
        }
    }

    private double parseDoubleSafe(String s, double def) {
        try {
            return Double.parseDouble(s);
        }
        catch (Exception e) {
            return def;
        }
    }

    private String join(String[] args, int from, int to) {
        StringBuilder sb = new StringBuilder();
        for (int i = from; i < Math.min(to, args.length); ++i) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(args[i]);
        }
        return sb.toString().trim();
    }

    private boolean hasBlockArg(String[] args) {
        for (int i = 2; i < args.length; ++i) {
            if (Material.matchMaterial((String)args[i]) == null) continue;
            return true;
        }
        return false;
    }
}

