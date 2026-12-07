package com.github.asyncis.fireballs.bedwars;

import com.github.asyncis.fireballs.FireballsPlugin;
import com.github.asyncis.fireballs.PluginConfig;
import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerCustomKnockbackEvent;
import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.List;

public class BedwarsIntegration implements Listener {

    private final List<Player> cooldownPlayers = new ArrayList<>();

    @EventHandler
    public void onCustomKnockback(PlayerCustomKnockbackEvent event) {
        if (event.getDamager() instanceof Fireball) {
            event.setVanillaKnockback();
        }
    }

    @EventHandler
    public void onSpecialItemUse(PlayerUseSpecialItemEvent event) {
        if (!event.getSpecialItem().getId().equalsIgnoreCase("Fireball")) return;

        Player player = event.getPlayer();
        if (PluginConfig.cooldownEnabled) {
            if (cooldownPlayers.contains(player)) {
                event.setCancelled(true);
                return;
            }

            cooldownPlayers.add(player);
            Bukkit.getScheduler().runTaskLater(FireballsPlugin.getInstance(),
                () -> cooldownPlayers.remove(player),
                PluginConfig.cooldownTime);
        }

        if (PluginConfig.throwEffectsEnabled) {
            for (PotionEffect effect : PluginConfig.throwEffects) {
                player.addPotionEffect(effect);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onFriendlyFire(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Fireball)
                || !(event.getEntity() instanceof Player)) return;

        Fireball fireball = (Fireball) event.getDamager();
        if (!(fireball.getShooter() instanceof Player)) return;

        Player shooter = (Player) fireball.getShooter();
        Player target = (Player) event.getEntity();
        if (shooter.equals(target)) return;

        Arena arena = BedwarsAPI.getGameAPI().getArenaByPlayer(shooter);
        if (arena == null) return;

        Team shooterTeam = arena.getPlayerTeam(shooter);
        Team targetTeam = arena.getPlayerTeam(target);
        if (shooterTeam != null && shooterTeam.equals(targetTeam)) {
            event.setCancelled(true);
        }
    }
}
