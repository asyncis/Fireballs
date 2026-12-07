package com.github.asyncis.fireballs;

import com.github.asyncis.fireballs.command.FireballsCommand;
import com.github.asyncis.fireballs.command.FireballsTabCompleter;
import com.github.asyncis.fireballs.event.FireballListener;
import org.bukkit.event.Listener;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.logging.Level;

public class FireballsPlugin extends JavaPlugin {

    private static FireballsPlugin instance;

    @Override
    public void onEnable() {
        instance = this;

        getLogger().info("Enabling Fireballs " + getDescription().getVersion());
        loadConfig();
        registerEvents();
        registerCommands();
    }

    private void registerEvents() {
        PluginManager manager = getServer().getPluginManager();
        manager.registerEvents(new FireballListener(), this);

        if (manager.isPluginEnabled("MBedwars")) {
            registerBedwarsIntegration(manager);
            getLogger().info("MBedwars integration enabled.");
        } else {
            getLogger().info("Running without MBedwars integration.");
        }
    }

    private void registerBedwarsIntegration(PluginManager manager) {
        try {
            Class<?> integrationClass = Class.forName(
                "com.github.asyncis.fireballs.bedwars.BedwarsIntegration",
                true,
                getClass().getClassLoader()
            );
            Listener integration = (Listener) integrationClass.getDeclaredConstructor().newInstance();
            manager.registerEvents(integration, this);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not load the MBedwars integration.", e);
        }
    }

    private void registerCommands() {
        getCommand("fireballs").setExecutor(new FireballsCommand());
        getCommand("fireballs").setTabCompleter(new FireballsTabCompleter());
    }

    public static FireballsPlugin getInstance() {
        return instance;
    }

    public void loadConfig() {
        saveDefaultConfig();
        File configFile = new File(getDataFolder(), "config.yml");

        try {
            ConfigUpdater.update(this, "config.yml", configFile, Collections.emptyList());
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not update config.yml", e);
        }

        reloadConfig();
        PluginConfig.load(getConfig());
    }
}