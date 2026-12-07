package com.github.asyncis.fireballs.event;

import com.github.asyncis.fireballs.FireballsPlugin;
import com.github.asyncis.fireballs.PluginConfig;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockSpreadEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.plugin.PluginManager;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.*;

public class FireballListener implements Listener {

    private static final Set<Material> BREAKABLE_BLOCKS = EnumSet.of(
        Material.WOOL, Material.STAINED_CLAY, Material.HARD_CLAY,
        Material.WOOD, Material.WOOD_STEP, Material.GLASS,
        Material.LOG, Material.LOG_2, Material.LADDER
    );
    
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFireballHit(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Fireball)) return;
        if (!(e.getEntity() instanceof Player)) return;
        if (!PluginConfig.knockbackEnabled) return;

        final Fireball fireball = (Fireball) e.getDamager();
        final Player   target   = (Player)   e.getEntity();
        final Player   shooter  = (fireball.getShooter() instanceof Player)
                                      ? (Player) fireball.getShooter()
                                      : null;

        final boolean isSelf = target.equals(shooter);

        // Save this before the fireball is removed.
        final Location explosionLoc = fireball.getLocation().clone();

        // Keep the force strength tied to the impact; only its direction changes during the delay.
        final double hitDistance = target.getEyeLocation().toVector()
                                         .subtract(explosionLoc.toVector()).length();
        final Vector lookDirection = target.getEyeLocation().getDirection().normalize();
        final Vector backVector = lookDirection.clone().multiply(-1.0);
        final double backHorizontalLength = Math.sqrt(
            backVector.getX() * backVector.getX() + backVector.getZ() * backVector.getZ());
        final double backDownwardAngle = Math.toDegrees(
            Math.atan2(-backVector.getY(), backHorizontalLength));
        final boolean backwardDownwardOrientation = backHorizontalLength > 0.5
                                                 && backDownwardAngle >= 10.0
                                                 && backDownwardAngle <= 60.0;
        if (hitDistance >= PluginConfig.knockbackRadius) {
            e.setCancelled(true);
            return;
        }

        final double normalized = hitDistance / PluginConfig.knockbackRadius;
        final double rawImpact  = (1.0 - normalized * normalized);
        final double impact     = rawImpact * rawImpact;

        final double clampedImpact = Math.max(impact, 0.6);

        e.setCancelled(true);
        target.setFireTicks(0);

        final double damage = isSelf ? PluginConfig.selfDamage : PluginConfig.otherDamage;
        if (damage > 0) {
            target.damage(damage);
        }

        final double strength       = isSelf ? PluginConfig.selfStrength             : PluginConfig.otherStrength;
        final double horizontalMult = isSelf ? PluginConfig.selfHorizontalMultiplier : PluginConfig.otherHorizontalMultiplier;
        final double verticalMult   = isSelf ? PluginConfig.selfVerticalMultiplier   : PluginConfig.otherVerticalMultiplier;

        Bukkit.getScheduler().runTaskLater(FireballsPlugin.getInstance(), () -> {
            if (!target.isOnline() || target.isDead()) return;
            applyDirectionalKnockback(target, explosionLoc, clampedImpact, strength,
                                      horizontalMult, verticalMult, lookDirection,
                                      backwardDownwardOrientation);
        }, Math.max(0L, PluginConfig.knockbackDelayTicks));
    }

    /** Applies the fireball impulse using the player's position after the hit delay. */
    private void applyDirectionalKnockback(Player target, Location explosionLoc, double impact,
                                           double strength, double horizontalMult, double verticalMult,
                                           Vector lookDirection, boolean backwardDownwardOrientation) {
        final Vector diff = target.getEyeLocation().toVector()
                                  .subtract(explosionLoc.toVector());

        final double distance = diff.length();

        final Vector direction = (distance < 1.0E-4)
                                     ? new Vector(0, 1, 0)
                                     : diff.multiply(1.0 / distance);

        final Vector force = direction.multiply(impact * strength);

        force.setX(force.getX() * horizontalMult);
        force.setZ(force.getZ() * horizontalMult);
        final Vector horizontalLook = new Vector(lookDirection.getX(), 0, lookDirection.getZ());
        final Vector newFacingDirection = horizontalLook.clone().multiply(-1.0);
        final Vector horizontalForce = new Vector(force.getX(), 0, force.getZ());
        final boolean hasHorizontalTurnDirection = newFacingDirection.lengthSquared() > 1.0E-4
                                                 && horizontalForce.lengthSquared() > 1.0E-4;
        if (hasHorizontalTurnDirection) {
            newFacingDirection.normalize();
            final Vector horizontalKnockback = horizontalForce.clone().normalize();
            final double turnAroundAlignment = horizontalKnockback.dot(newFacingDirection);
            if (turnAroundAlignment >= 0.9) {
                final double alignedComponent = horizontalForce.dot(newFacingDirection);
                final Vector perpendicularComponent = horizontalForce.clone()
                    .subtract(newFacingDirection.clone().multiply(alignedComponent));
                final Vector reducedAlignedComponent = newFacingDirection.multiply(
                    alignedComponent * PluginConfig.backwardDownwardHorizontalMultiplier);
                final Vector adjustedHorizontalForce = perpendicularComponent.add(reducedAlignedComponent);
                force.setX(adjustedHorizontalForce.getX());
                force.setZ(adjustedHorizontalForce.getZ());
            }
        }
        if (backwardDownwardOrientation) {
            final Vector horizontalBack = new Vector(-lookDirection.getX(), 0, -lookDirection.getZ());
            if (horizontalBack.lengthSquared() > 1.0E-4) {
                horizontalBack.normalize();
                final Vector backwardHorizontalForce = new Vector(force.getX(), 0, force.getZ());
                final double backComponent = backwardHorizontalForce.dot(horizontalBack);
                final Vector perpendicularComponent = backwardHorizontalForce.clone()
                    .subtract(horizontalBack.clone().multiply(backComponent));
                final Vector reducedBackComponent = horizontalBack.multiply(
                    backComponent * PluginConfig.backwardDownwardHorizontalMultiplier);
                final Vector adjustedHorizontalForce = perpendicularComponent.add(reducedBackComponent);
                force.setX(adjustedHorizontalForce.getX());
                force.setZ(adjustedHorizontalForce.getZ());
            }
        }
        force.setY(force.getY() * verticalMult);

        target.setVelocity(force);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onExplode(EntityExplodeEvent e) {
        if (e.getEntityType() != EntityType.FIREBALL) return;

        e.blockList().removeIf(block -> !BREAKABLE_BLOCKS.contains(block.getType()));

        Fireball fireball     = (Fireball) e.getEntity();
        Location explosionLoc = e.getLocation();
        Player shooter        = fireball.getShooter() instanceof Player
                    ? (Player) fireball.getShooter() : null;
        int      radius       = PluginConfig.fireRadius;
        Random   random       = new Random();

        Bukkit.getScheduler().runTaskLater(FireballsPlugin.getInstance(), () -> {
            PluginManager pm = Bukkit.getPluginManager();
            for (int x = -radius; x <= radius; x++) {
                for (int y = -1; y <= 2; y++) {
                    for (int z = -radius; z <= radius; z++) {
                        Location loc = explosionLoc.clone().add(x, y, z);
                        if (Math.sqrt(x * x + z * z) > radius) continue;

                        Block block = loc.getBlock();
                        if (!block.getType().isSolid()) continue;

                        Block above = block.getRelative(BlockFace.UP);
                        if (above.getType() != Material.AIR) continue;
                        if (random.nextDouble() >= PluginConfig.fireChance) continue;
                        if (isFirePlacementBlocked(above, shooter)) continue;

                        BlockIgniteEvent igniteEvent = new BlockIgniteEvent(
                            above, BlockIgniteEvent.IgniteCause.EXPLOSION, fireball);
                        pm.callEvent(igniteEvent);

                        if (!igniteEvent.isCancelled() && above.getType() == Material.AIR
                            && !isFirePlacementBlocked(above, shooter)) {
                            above.setType(Material.FIRE);
                            Bukkit.getScheduler().runTaskLater(FireballsPlugin.getInstance(), () -> {
                                if (above.getType() == Material.FIRE) above.setType(Material.AIR);
                            }, PluginConfig.fireDurationTicks);
                        }
                    }
                }
            }
        }, 5L);
    }

    private boolean isFirePlacementBlocked(Block block, Player shooter) {
        if (isPlayerStandingOn(block)) return true;
        if (shooter == null || !shooter.isOnline()) return false;

        Location blockCenter = block.getLocation().add(0.5, 0.0, 0.5);
        Location playerFeet = shooter.getLocation();
        double horizontalDistanceSquared = Math.pow(blockCenter.getX() - playerFeet.getX(), 2)
                                          + Math.pow(blockCenter.getZ() - playerFeet.getZ(), 2);
        return horizontalDistanceSquared <= 1.0
               && Math.abs(blockCenter.getY() - playerFeet.getY()) <= 2.0;
    }

    private boolean isPlayerStandingOn(Block block) {
        Location center = block.getLocation().add(0.5, 0.5, 0.5);
        for (Entity entity : block.getWorld().getNearbyEntities(center, 0.45, 1.0, 0.45)) {
            if (!(entity instanceof Player)) continue;

            Location feet = entity.getLocation();
            if (feet.getBlockX() == block.getX() && feet.getBlockZ() == block.getZ()
                    && feet.getY() >= block.getY() - 0.1
                    && feet.getY() <= block.getY() + 1.1) {
                return true;
            }
        }
        return false;
    }

    @EventHandler
    public void onFireSpread(BlockSpreadEvent e) {
        if (e.getSource().getType() == Material.FIRE) {
            e.setCancelled(true);
        }
    }
}
