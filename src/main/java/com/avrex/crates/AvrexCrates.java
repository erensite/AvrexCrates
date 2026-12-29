/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package com.avrex.crates;

import com.avrex.crates.CrateService;
import com.avrex.crates.VaultHook;
import com.avrex.crates.command.KasaCommandHandler;
import com.avrex.crates.command.KasaTabCompleter;
import com.avrex.crates.listener.CrateListener;
import com.avrex.crates.listener.GuiListener;
import com.avrex.crates.manager.AdminEditor;
import com.avrex.crates.manager.CrateManager;
import com.avrex.crates.manager.HologramManager;
import com.avrex.crates.manager.KeyManager;
import com.avrex.crates.manager.PlacedCrateManager;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public class AvrexCrates
extends JavaPlugin {
    private CrateManager crateManager;
    private KeyManager keyManager;
    private PlacedCrateManager placedManager;
    private HologramManager hologramManager;
    private AdminEditor adminEditor;
    private CrateService service;

    public void onEnable() {
        this.saveDefaultConfig();
        this.crateManager = new CrateManager(this);
        this.keyManager = new KeyManager(this);
        this.placedManager = new PlacedCrateManager(this);
        this.hologramManager = new HologramManager(this);
        this.adminEditor = new AdminEditor(this);
        this.service = new CrateService(this);
        this.crateManager.loadAll();
        this.keyManager.load();
        this.placedManager.load();
        KasaCommandHandler handler = new KasaCommandHandler(this);
        KasaTabCompleter completer = new KasaTabCompleter(this);
        for (String cmd : new String[]{"kasa", "kasamenu", "anahtar", "kasadm"}) {
            PluginCommand c = this.getCommand(cmd);
            if (c == null) continue;
            c.setExecutor((CommandExecutor)handler);
            c.setTabCompleter((TabCompleter)completer);
        }
        this.getServer().getPluginManager().registerEvents((Listener)new GuiListener(this), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new CrateListener(this), (Plugin)this);
        this.getServer().getScheduler().runTaskLater((Plugin)this, () -> this.hologramManager.spawnAll(), 20L);
        this.getLogger().info("AvrexCrates v" + this.getDescription().getVersion() + " aktif! (" + this.crateManager.size() + " kasa)");
        if (!VaultHook.hasEconomy()) {
            this.getLogger().info("Vault bulunamadi: para ucreti olan kasalar ucretsiz acilir (Vault kurarsan aktiflesir).");
        }
    }

    public void onDisable() {
        if (this.keyManager != null) {
            this.keyManager.save();
        }
        if (this.placedManager != null) {
            this.placedManager.save();
        }
        if (this.hologramManager != null) {
            this.hologramManager.removeAll();
        }
        this.getLogger().info("AvrexCrates kapatildi, veriler kaydedildi.");
    }

    public void reloadAll() {
        this.reloadConfig();
        this.crateManager.loadAll();
        this.keyManager.load();
        this.placedManager.load();
        this.hologramManager.removeAll();
        this.hologramManager.spawnAll();
    }

    public CrateManager getCrateManager() {
        return this.crateManager;
    }

    public KeyManager getKeyManager() {
        return this.keyManager;
    }

    public PlacedCrateManager getPlacedManager() {
        return this.placedManager;
    }

    public HologramManager getHologramManager() {
        return this.hologramManager;
    }

    public AdminEditor getAdminEditor() {
        return this.adminEditor;
    }

    public CrateService getService() {
        return this.service;
    }
}

