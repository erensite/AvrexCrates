package com.avrex.crates.command;

import com.avrex.crates.AvrexCrates;
import com.avrex.crates.gui.CrateGui;
import com.avrex.crates.model.Crate;
import com.avrex.crates.model.Reward;
import com.avrex.crates.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Map;

/**
 * /kasa, /kasamenu, /anahtar, /kasadm komutlari.
 */
public class KasaCommandHandler implements CommandExecutor {

    private final AvrexCrates plugin;

    public KasaCommandHandler(AvrexCrates plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        String cmd = command.getName().toLowerCase(Locale.ROOT);
        return switch (cmd) {
            case "kasa" -> handleKasa(sender, args);
            case "kasamenu" -> handleKasaMenu(sender);
            case "anahtar" -> handleAnahtar(sender, args);
            case "kasadm" -> handleAdmin(sender, args);
            default -> false;
        };
    }

    // ------------------------------------------------------------
    private boolean handleKasa(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            MessageUtil.send(sender, prefix() + msg("only-players"));
            return true;
        }
        if (!player.hasPermission("avrexcrates.use")) {
            MessageUtil.send(player, prefix() + msg("no-permission"));
            return true;
        }
        if (args.length == 0) {
            openList(player);
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "menu", "list", "liste" -> openList(player);
            case "ac", "open" -> {
                if (args.length < 2) {
                    MessageUtil.send(player, prefix() + "&cKullanim: &f/kasa ac <kasa>");
                    return true;
                }
                Crate crate = plugin.getCrateManager().getCrate(args[1]);
                if (crate == null) {
                    MessageUtil.send(player, prefix() + msg("crate-not-found").replace("%crate%", args[1]));
                    return true;
                }
                plugin.getService().startOpen(player, crate, null);
            }
            case "onizleme", "preview", "oduller" -> {
                if (args.length < 2) {
                    MessageUtil.send(player, prefix() + "&cKullanim: &f/kasa onizleme <kasa>");
                    return true;
                }
                Crate crate = plugin.getCrateManager().getCrate(args[1]);
                if (crate == null) {
                    MessageUtil.send(player, prefix() + msg("crate-not-found").replace("%crate%", args[1]));
                    return true;
                }
                CrateGui gui = new CrateGui(plugin);
                gui.setCrateId(crate.getId());
                gui.open(player, CrateGui.Screen.PREVIEW);
            }
            case "info", "yardim", "help" -> sendHelp(player);
            default -> {
                // /kasa <kasaId> direkt onizleme
                Crate crate = plugin.getCrateManager().getCrate(sub);
                if (crate != null) {
                    CrateGui gui = new CrateGui(plugin);
                    gui.setCrateId(crate.getId());
                    gui.open(player, CrateGui.Screen.PREVIEW);
                } else {
                    sendHelp(player);
                }
            }
        }
        return true;
    }

    private boolean handleKasaMenu(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            MessageUtil.send(sender, prefix() + msg("only-players"));
            return true;
        }
        if (!player.hasPermission("avrexcrates.use")) {
            MessageUtil.send(player, prefix() + msg("no-permission"));
            return true;
        }
        openList(player);
        return true;
    }

    private void openList(Player player) {
        CrateGui gui = new CrateGui(plugin);
        gui.open(player, CrateGui.Screen.LIST);
    }

    private void sendHelp(Player player) {
        MessageUtil.send(player, prefix() + "&a&lAvrexCrates Yardim");
        MessageUtil.send(player, " &f/kasa &7- Kasa menusunu acar");
        MessageUtil.send(player, " &f/kasa <kasa> &7- Kasa onizlemesini acar");
        MessageUtil.send(player, " &f/kasa ac <kasa> &7- Kasayi acar");
        MessageUtil.send(player, " &f/kasa onizleme <kasa> &7- Odulleri gosterir");
        MessageUtil.send(player, " &f/anahtar bak &7- Anahtarlarini gosterir");
        MessageUtil.send(player, " &f/kasadm &7- Yonetim menusu (yetkili)");
    }

    // ------------------------------------------------------------
    private boolean handleAnahtar(CommandSender sender, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player) {
                sendKeyInfo(sender, player);
            } else {
                MessageUtil.send(sender, prefix() + "&cKullanim: /anahtar bak <oyuncu>");
            }
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "bak", "check", "bilgi" -> {
                OfflinePlayer target;
                if (args.length >= 2) {
                    target = Bukkit.getOfflinePlayer(args[1]);
                    if (!sender.hasPermission("avrexcrates.admin")) {
                        // baskasinin anahtarina bakmak icin admin gerekir, yine de izin verelim ama sinirli
                        if (!(sender instanceof Player p) || !p.getUniqueId().equals(target.getUniqueId())) {
                            // yine de goster (zararsiz bilgi)
                        }
                    }
                } else if (sender instanceof Player player) {
                    target = player;
                } else {
                    MessageUtil.send(sender, prefix() + "&cKullanim: /anahtar bak <oyuncu>");
                    return true;
                }
                sendKeyInfo(sender, target);
            }
            case "ver", "give" -> {
                if (!require(sender, "avrexcrates.key.give")) return true;
                // /anahtar ver <oyuncu> <kasa> [miktar]
                if (args.length < 3) { usage(sender, "/anahtar ver <oyuncu> <kasa> [miktar]"); return true; }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                Crate crate = plugin.getCrateManager().getCrate(args[2]);
                if (crate == null) { crateNotFound(sender, args[2]); return true; }
                int amount = parseAmount(args, 3, 1);
                plugin.getKeyManager().give(target, crate, amount);
                MessageUtil.send(sender, prefix() + msg("key-given")
                        .replace("%player%", target.getName() != null ? target.getName() : args[1])
                        .replace("%amount%", String.valueOf(amount))
                        .replace("%key%", MessageUtil.plain(crate.getKey() != null ? crate.getKey().getDisplayName() : crate.getId())));
                if (target.getPlayer() != null) {
                    MessageUtil.send(target.getPlayer(), prefix() + "&a" + amount + " adet &f"
                            + MessageUtil.plain(crate.getKey() != null ? crate.getKey().getDisplayName() : crate.getId()) + " &7kazandin!");
                }
            }
            case "al", "take" -> {
                if (!require(sender, "avrexcrates.key.take")) return true;
                if (args.length < 3) { usage(sender, "/anahtar al <oyuncu> <kasa> [miktar]"); return true; }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                Crate crate = plugin.getCrateManager().getCrate(args[2]);
                if (crate == null) { crateNotFound(sender, args[2]); return true; }
                int amount = parseAmount(args, 3, 1);
                Player online = target.getPlayer();
                boolean ok;
                if (online != null) ok = plugin.getKeyManager().take(online, crate, amount);
                else ok = false;
                MessageUtil.send(sender, prefix() + (ok ? msg("key-taken").replace("%player%", args[1])
                        .replace("%amount%", String.valueOf(amount))
                        .replace("%key%", MessageUtil.plain(crate.getKey() != null ? crate.getKey().getDisplayName() : crate.getId()))
                        : "&cYetersiz anahtar veya oyuncu cevrimdisi (fiziksel anahtar)."));
            }
            case "ayarla", "set" -> {
                if (!require(sender, "avrexcrates.key.give")) return true;
                if (args.length < 4) { usage(sender, "/anahtar ayarla <oyuncu> <kasa> <miktar>"); return true; }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                Crate crate = plugin.getCrateManager().getCrate(args[2]);
                if (crate == null) { crateNotFound(sender, args[2]); return true; }
                int amount = parseIntSafe(args[3], 0);
                Player online = target.getPlayer();
                if (online != null) plugin.getKeyManager().set(online, crate, amount);
                else if (crate.getKey() != null && crate.getKey().isVirtual()) {
                    plugin.getKeyManager().setVirtual(target.getUniqueId(), crate.getId(), amount);
                }
                MessageUtil.send(sender, prefix() + msg("key-set")
                        .replace("%player%", args[1]).replace("%amount%", String.valueOf(amount)));
            }
            case "tumunever", "giveall" -> {
                if (!require(sender, "avrexcrates.key.give")) return true;
                if (args.length < 3) { usage(sender, "/anahtar tumunever <kasa> [miktar]"); return true; }
                Crate crate = plugin.getCrateManager().getCrate(args[1]);
                if (crate == null) { crateNotFound(sender, args[1]); return true; }
                int amount = parseAmount(args, 2, 1);
                for (Player p : Bukkit.getOnlinePlayers()) {
                    plugin.getKeyManager().give(p, crate, amount);
                }
                MessageUtil.send(sender, prefix() + msg("key-all-given")
                        .replace("%amount%", String.valueOf(amount))
                        .replace("%key%", MessageUtil.plain(crate.getKey() != null ? crate.getKey().getDisplayName() : crate.getId())));
            }
            case "sifirla", "reset" -> {
                if (!require(sender, "avrexcrates.key.reset")) return true;
                if (args.length < 2) { usage(sender, "/anahtar sifirla <oyuncu>"); return true; }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                plugin.getKeyManager().resetAll(target.getUniqueId());
                MessageUtil.send(sender, prefix() + msg("keys-reset").replace("%player%", args[1]));
            }
            default -> usage(sender, "/anahtar [bak|ver|al|ayarla|tumunever|sifirla] ...");
        }
        return true;
    }

    private void sendKeyInfo(CommandSender sender, OfflinePlayer target) {
        StringBuilder sb = new StringBuilder();
        for (Crate crate : plugin.getCrateManager().getCrates()) {
            int keys = plugin.getKeyManager().getKeys(target, crate);
            if (sb.length() > 0) sb.append(", ");
            sb.append(MessageUtil.plain(crate.getDisplayName())).append(": ").append(keys);
        }
        MessageUtil.send(sender, prefix() + msg("key-info")
                .replace("%player%", target.getName() != null ? target.getName() : "?")
                .replace("%keys%", sb.isEmpty() ? "yok" : sb.toString()));
    }

    // ------------------------------------------------------------
    private boolean handleAdmin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("avrexcrates.admin")) {
            MessageUtil.send(sender, prefix() + msg("no-permission"));
            return true;
        }
        if (args.length == 0) {
            if (sender instanceof Player player) {
                CrateGui gui = new CrateGui(plugin);
                gui.open(player, CrateGui.Screen.ADMIN_LIST);
            } else {
                sendAdminHelp(sender);
            }
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        var cm = plugin.getCrateManager();
        var editor = plugin.getAdminEditor();

        switch (sub) {
            case "menu" -> {
                if (sender instanceof Player player) {
                    CrateGui gui = new CrateGui(plugin);
                    gui.open(player, CrateGui.Screen.ADMIN_LIST);
                } else MessageUtil.send(sender, prefix() + "&cSadece oyuncular menu acabilir.");
            }
            case "reload" -> {
                plugin.reloadAll();
                MessageUtil.send(sender, prefix() + msg("reloaded").replace("%count%", String.valueOf(cm.size())));
            }
            case "list", "liste" -> {
                MessageUtil.send(sender, prefix() + "&aKasalar (" + cm.size() + "):");
                for (Crate c : cm.getCrates()) {
                    MessageUtil.send(sender, " &f" + c.getId() + " &7- " + MessageUtil.plain(c.getDisplayName())
                            + " &7(" + c.getRewards().size() + " odul, " + (c.isEnabled() ? "&aAcik" : "&cKapali") + "&7)");
                }
            }
            case "olustur", "create" -> {
                if (args.length < 2) { usage(sender, "/kasadm olustur <id> [gorunen-ad] [blok] [fiziksel|sanal]"); return true; }
                String id = args[1];
                String display = args.length >= 3 ? join(args, 2, args.length - (hasBlockArg(args) ? 2 : 0)) : id;
                String block = "CHEST";
                String keyType = "fiziksel";
                // Son argumanlar blok / tip olabilir
                for (int i = 2; i < args.length; i++) {
                    if (Material.matchMaterial(args[i]) != null) block = args[i].toUpperCase(Locale.ROOT);
                    if (args[i].equalsIgnoreCase("sanal") || args[i].equalsIgnoreCase("virtual")) keyType = "sanal";
                    if (args[i].equalsIgnoreCase("fiziksel") || args[i].equalsIgnoreCase("physical")) keyType = "fiziksel";
                }
                if (display.isBlank()) display = id;
                boolean ok = cm.createCrateFile(id, display, block, keyType);
                MessageUtil.send(sender, prefix() + (ok ? msg("crate-created").replace("%crate%", id)
                        : "&cKasa olusturulamadi (ayni ID zaten var olabilir)."));
            }
            case "sil", "delete" -> {
                if (args.length < 2) { usage(sender, "/kasadm sil <kasa>"); return true; }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) { crateNotFound(sender, args[1]); return true; }
                boolean ok = cm.deleteCrate(crate.getId());
                plugin.getPlacedManager().getLocationsOf(crate.getId()).forEach(loc -> {
                    plugin.getPlacedManager().remove(loc);
                    plugin.getHologramManager().removeFor(loc);
                });
                MessageUtil.send(sender, prefix() + (ok ? msg("crate-deleted").replace("%crate%", crate.getId()) : "&cSilinemedi."));
            }
            case "yerlestir", "place", "setblock" -> {
                if (!(sender instanceof Player player)) { MessageUtil.send(sender, prefix() + msg("only-players")); return true; }
                if (args.length < 2) { usage(sender, "/kasadm yerlestir <kasa> (baktigin bloga yerlestirir)"); return true; }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) { crateNotFound(sender, args[1]); return true; }
                var targetBlock = player.getTargetBlockExact(6);
                if (targetBlock == null) {
                    MessageUtil.send(player, prefix() + "&cBir bloga bakiyor olmalisin!");
                    return true;
                }
                Material mat = Material.matchMaterial(crate.getBlockMaterial());
                if (mat == null) mat = Material.CHEST;
                targetBlock.setType(mat);
                plugin.getPlacedManager().place(targetBlock.getLocation(), crate.getId());
                plugin.getHologramManager().spawnFor(targetBlock.getLocation(), crate);
                MessageUtil.send(player, prefix() + msg("crate-placed").replace("%crate%", crate.getId()));
            }
            case "kaldir", "remove" -> {
                if (!(sender instanceof Player player)) { MessageUtil.send(sender, prefix() + msg("only-players")); return true; }
                var targetBlock = player.getTargetBlockExact(6);
                if (targetBlock == null) {
                    MessageUtil.send(player, prefix() + "&cBir bloga bakiyor olmalisin!");
                    return true;
                }
                if (!plugin.getPlacedManager().isCrateBlock(targetBlock.getLocation())) {
                    MessageUtil.send(player, prefix() + "&cBu blok bir kasa degil.");
                    return true;
                }
                plugin.getPlacedManager().remove(targetBlock.getLocation());
                plugin.getHologramManager().removeFor(targetBlock.getLocation());
                MessageUtil.send(player, prefix() + msg("crate-removed").replace("%crate%", ""));
            }
            case "setname" -> {
                if (args.length < 3) { usage(sender, "/kasadm setname <kasa> <yeni ad>"); return true; }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) { crateNotFound(sender, args[1]); return true; }
                editor.setDisplayName(crate, join(args, 2, args.length));
                MessageUtil.send(sender, prefix() + "&aGorunen ad guncellendi: &f" + args[1]);
            }
            case "setblockmaterial" -> {
                if (args.length < 3) { usage(sender, "/kasadm setblockmaterial <kasa> <material>"); return true; }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) { crateNotFound(sender, args[1]); return true; }
                editor.setBlockMaterial(crate, args[2]);
                MessageUtil.send(sender, prefix() + "&aBlok turu guncellendi: &f" + args[2].toUpperCase(Locale.ROOT));
            }
            case "setanim", "setanimation" -> {
                if (args.length < 3) { usage(sender, "/kasadm setanim <kasa> <secilebilir|hizli-donme|yavas-donme|tek-atama>"); return true; }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) { crateNotFound(sender, args[1]); return true; }
                editor.setAnimation(crate, args[2]);
                MessageUtil.send(sender, prefix() + "&aAnimasyon guncellendi: &f" + args[2]);
            }
            case "setcost" -> {
                if (args.length < 4) { usage(sender, "/kasadm setcost <kasa> <para> <bekleme-sn>"); return true; }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) { crateNotFound(sender, args[1]); return true; }
                editor.setCost(crate, parseDoubleSafe(args[2], 0), parseIntSafe(args[3], 0));
                MessageUtil.send(sender, prefix() + "&aUcret/bekleme guncellendi.");
            }
            case "setkeys" -> {
                if (args.length < 3) { usage(sender, "/kasadm setkeys <kasa> <adet>"); return true; }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) { crateNotFound(sender, args[1]); return true; }
                editor.setRequiredKeys(crate, parseIntSafe(args[2], 1));
                MessageUtil.send(sender, prefix() + "&aGerekli anahtar guncellendi.");
            }
            case "setholo" -> {
                if (args.length < 3) { usage(sender, "/kasadm setholo <kasa> on|off"); return true; }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) { crateNotFound(sender, args[1]); return true; }
                boolean on = args[2].equalsIgnoreCase("on") || args[2].equalsIgnoreCase("true") || args[2].equals("1");
                editor.setHologram(crate, on);
                MessageUtil.send(sender, prefix() + "&aHologram: " + (on ? "&aAcik" : "&cKapali"));
            }
            case "setenabled", "ac", "kapat" -> {
                if (args.length < 2) { usage(sender, "/kasadm setenabled <kasa> on|off"); return true; }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) { crateNotFound(sender, args[1]); return true; }
                boolean on = sub.equals("ac") || (args.length >= 3 && (args[2].equalsIgnoreCase("on") || args[2].equalsIgnoreCase("true")));
                if (sub.equals("kapat")) on = false;
                editor.setEnabled(crate, on);
                MessageUtil.send(sender, prefix() + "&aKasa " + (on ? "acildi" : "kapatildi") + ": &f" + crate.getId());
            }
            case "setkey" -> {
                // /kasadm setkey <kasa> <fiziksel|sanal> <material> [itemsadder:...] [nexo:...] [oraxen:...]
                if (args.length < 4) { usage(sender, "/kasadm setkey <kasa> <fiziksel|sanal> <material> [itemsadder:id] [nexo:id] [oraxen:id]"); return true; }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) { crateNotFound(sender, args[1]); return true; }
                String ia = "", nx = "", ox = "";
                for (int i = 4; i < args.length; i++) {
                    String a = args[i];
                    if (a.toLowerCase(Locale.ROOT).startsWith("itemsadder:")) ia = a.substring("itemsadder:".length());
                    else if (a.toLowerCase(Locale.ROOT).startsWith("nexo:")) nx = a.substring("nexo:".length());
                    else if (a.toLowerCase(Locale.ROOT).startsWith("oraxen:")) ox = a.substring("oraxen:".length());
                }
                editor.setKey(crate, args[2], null, args[3], ia, nx, ox);
                MessageUtil.send(sender, prefix() + "&aAnahtar guncellendi: &f" + crate.getId());
            }
            case "odul-ekle", "reward-add" -> {
                // /kasadm odul-ekle <kasa> <id> <sans> <material> [miktar]
                if (args.length < 5) { usage(sender, "/kasadm odul-ekle <kasa> <id> <sans> <material> [miktar]"); return true; }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) { crateNotFound(sender, args[1]); return true; }
                editor.addReward(crate, args[2], parseDoubleSafe(args[3], 1.0), args[4],
                        args.length >= 6 ? parseIntSafe(args[5], 1) : 1);
                MessageUtil.send(sender, prefix() + "&aOdul eklendi: &f" + args[2]);
            }
            case "odul-set", "reward-set" -> {
                // /kasadm odul-set <kasa> <id> <alan> <deger...>
                if (args.length < 5) { usage(sender, "/kasadm odul-set <kasa> <id> <ad|sans|miktar|material|itemsadder|nexo|oraxen> <deger>"); return true; }
                Crate crate = cm.getCrate(args[1]);
                if (crate == null) { crateNotFound(sender, args[1]); return true; }
                String value = join(args, 4, args.length);
                boolean ok = editor.setRewardField(crate, args[2], args[3], value);
                MessageUtil.send(sender, prefix() + (ok ? "&aOdul guncellendi." : "&cGuncellenemedi (alan/deger hatali)."));
            }
            case "odul-sil", "reward-delete" -> {
                if (args.length < 3) { usage(sender, "/kasadm odul-sil <kasa> <id>"); return true; }
                boolean ok = editor.deleteReward(args[1], args[2]);
                MessageUtil.send(sender, prefix() + (ok ? "&aOdul silindi." : "&cOdul bulunamadi."));
            }
            case "odulver", "giverandom", "randomreward" -> {
                // /kasadm odulver <oyuncu> <kasa> [odulId]
                if (args.length < 3) { usage(sender, "/kasadm odulver <oyuncu> <kasa> [odulId]"); return true; }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) { MessageUtil.send(sender, prefix() + "&cOyuncu cevrimdisi: &f" + args[1]); return true; }
                Crate crate = cm.getCrate(args[2]);
                if (crate == null) { crateNotFound(sender, args[2]); return true; }
                Reward reward;
                if (args.length >= 4) {
                    reward = crate.getReward(args[3]);
                    if (reward == null) { MessageUtil.send(sender, prefix() + "&cOdul bulunamadi: &f" + args[3]); return true; }
                } else {
                    reward = crate.pickRandom(new java.util.Random());
                }
                plugin.getService().giveReward(sender, target, crate, reward);
                MessageUtil.send(sender, prefix() + "&aOdul verildi: &f" + reward.getDisplayName());
            }
            case "yardim", "help" -> sendAdminHelp(sender);
            default -> {
                MessageUtil.send(sender, prefix() + "&cBilinmeyen alt komut: &f" + sub);
                sendAdminHelp(sender);
            }
        }
        return true;
    }

    private void sendAdminHelp(CommandSender sender) {
        MessageUtil.send(sender, prefix() + "&a&lAvrexCrates Yonetim");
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

    // ------------------------------------------------------------
    private boolean require(CommandSender sender, String permission) {
        if (sender.hasPermission(permission)) return true;
        MessageUtil.send(sender, prefix() + msg("no-permission"));
        return false;
    }

    private void usage(CommandSender sender, String usage) {
        MessageUtil.send(sender, prefix() + "&cKullanim: &f" + usage);
    }

    private void crateNotFound(CommandSender sender, String id) {
        MessageUtil.send(sender, prefix() + msg("crate-not-found").replace("%crate%", id));
    }

    private String prefix() {
        return plugin.getConfig().getString("plugin-prefix", "");
    }

    private String msg(String key) {
        return plugin.getConfig().getString("messages." + key, key);
    }

    private int parseAmount(String[] args, int index, int def) {
        if (args.length <= index) return def;
        return parseIntSafe(args[index], def);
    }

    private int parseIntSafe(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }

    private double parseDoubleSafe(String s, double def) {
        try { return Double.parseDouble(s); } catch (Exception e) { return def; }
    }

    private String join(String[] args, int from, int to) {
        StringBuilder sb = new StringBuilder();
        for (int i = from; i < Math.min(to, args.length); i++) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(args[i]);
        }
        return sb.toString().trim();
    }

    private boolean hasBlockArg(String[] args) {
        for (int i = 2; i < args.length; i++) {
            if (Material.matchMaterial(args[i]) != null) return true;
        }
        return false;
    }
}
