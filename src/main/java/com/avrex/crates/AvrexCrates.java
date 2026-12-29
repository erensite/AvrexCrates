package com.avrex.crates;

import com.avrex.crates.command.KasaCommandHandler;
import com.avrex.crates.command.KasaTabCompleter;
import com.avrex.crates.listener.CrateListener;
import com.avrex.crates.listener.GuiListener;
import com.avrex.crates.manager.AdminEditor;
import com.avrex.crates.manager.CrateManager;
import com.avrex.crates.manager.HologramManager;
import com.avrex.crates.manager.KeyManager;
import com.avrex.crates.manager.PlacedCrateManager;
import org.bukkit.plugin.java.JavaPlugin;

public class AvrexCrates extends JavaPlugin {

    private CrateManager crateManager;
    private KeyManager keyManager;
    private PlacedCrateManager placedManager;
    private HologramManager hologramManager;
    private AdminEditor adminEditor;
    private CrateService service;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.crateManager = new CrateManager(this);
        this.keyManager = new KeyManager(this);
        this.placedManager = new PlacedCrateManager(this);
        this.hologramManager = new HologramManager(this);
        this.adminEditor = new AdminEditor(this);
        this.service = new CrateService(this);

        crateManager.loadAll();
        keyManager.load();
        placedManager.load();

        KasaCommandHandler handler = new KasaCommandHandler(this);
        KasaTabCompleter completer = new KasaTabCompleter(this);
        for (String cmd : new String[]{"kasa", "kasamenu", "anahtar", "kasadm"}) {
            var c = getCommand(cmd);
            if (c != null) {
                c.setExecutor(handler);
                c.setTabCompleter(completer);
            }
        }

        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getServer().getPluginManager().registerEvents(new CrateListener(this), this);

        // Hologramlari spawn et (dunya yuklenince de)
        getServer().getScheduler().runTaskLater(this, () -> hologramManager.spawnAll(), 20L);

        getLogger().info("AvrexCrates v" + getDescription().getVersion() + " aktif! (" + crateManager.size() + " kasa)");
        if (!VaultHook.hasEconomy()) {
            getLogger().info("Vault bulunamadi: para ucreti olan kasalar ucretsiz acilir (Vault kurarsan aktiflesir).");
        }
    }

    @Override
    public void onDisable() {
        if (keyManager != null) keyManager.save();
        if (placedManager != null) placedManager.save();
        if (hologramManager != null) hologramManager.removeAll();
        getLogger().info("AvrexCrates kapatildi, veriler kaydedildi.");
    }

    public void reloadAll() {
        reloadConfig();
        crateManager.loadAll();
        keyManager.load();
        placedManager.load();
        hologramManager.removeAll();
        hologramManager.spawnAll();
    }

    public CrateManager getCrateManager() { return crateManager; }
    public KeyManager getKeyManager() { return keyManager; }
    public PlacedCrateManager getPlacedManager() { return placedManager; }
    public HologramManager getHologramManager() { return hologramManager; }
    public AdminEditor getAdminEditor() { return adminEditor; }
    public CrateService getService() { return service; }
}
