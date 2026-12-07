package com.github.asyncis.fireballs;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

public class PluginConfig {
    
    // Knockback — shared
    public static boolean knockbackEnabled;
    public static double  knockbackRadius;
    public static long    knockbackDelayTicks;

    // Knockback — self
    public static double selfDamage;
    public static double selfStrength;
    public static double selfHorizontalMultiplier;
    public static double selfVerticalMultiplier;
    public static double backwardDownwardHorizontalMultiplier;

    // Knockback — other
    public static double otherDamage;
    public static double otherStrength;
    public static double otherHorizontalMultiplier;
    public static double otherVerticalMultiplier;
    
    // Cooldown
    public static boolean cooldownEnabled;
    public static long    cooldownTime;

    // Fire placement
    public static int      fireRadius;
    public static double   fireChance;
    public static long     fireDurationTicks;
    
    // Throw effects
    public static boolean            throwEffectsEnabled;
    public static List<PotionEffect> throwEffects = new ArrayList<>();
    
    public static void load(FileConfiguration cfg) {
        
        // Knockback — shared
        knockbackEnabled    = cfg.getBoolean("Knockback.enabled",         true);
        knockbackRadius     = cfg.getDouble ("Knockback.radius",          4.0);
        knockbackDelayTicks = cfg.getLong   ("Knockback.hit-delay-ticks", 5L);

        // Knockback — self
        selfDamage               = cfg.getDouble("Knockback.Self.damage",                0);
        selfStrength             = cfg.getDouble("Knockback.Self.strength",              1.2);
        selfHorizontalMultiplier = cfg.getDouble("Knockback.Self.horizontal-multiplier", 1.5);
        selfVerticalMultiplier   = cfg.getDouble("Knockback.Self.vertical-multiplier",   1.0);
        backwardDownwardHorizontalMultiplier = cfg.getDouble(
            "Knockback.backward-downward-horizontal-multiplier", 0.6);

        // Knockback — other
        otherDamage               = cfg.getDouble("Knockback.Other.damage",                1);
        otherStrength             = cfg.getDouble("Knockback.Other.strength",              1.2);
        otherHorizontalMultiplier = cfg.getDouble("Knockback.Other.horizontal-multiplier", 1.5);
        otherVerticalMultiplier   = cfg.getDouble("Knockback.Other.vertical-multiplier",   1.0);
        
        // Cooldown
        cooldownEnabled = cfg.getBoolean("Cooldown.enabled", true);
        cooldownTime    = cfg.getLong   ("Cooldown.time",    20L);

        // Fire placement
        fireRadius        = Math.max(1, cfg.getInt("Fire.radius", 2));
        fireChance        = Math.max(0.0, Math.min(1.0, cfg.getDouble("Fire.chance", 0.20)));
        fireDurationTicks = Math.max(1L, cfg.getLong("Fire.duration-ticks", 100L));
        
        // Throw effects
        throwEffectsEnabled = cfg.getBoolean("Throw-Effects.enabled", true);
        throwEffects.clear();
        
        List<String> rawEffects = cfg.getStringList("Throw-Effects.effects");
        if (rawEffects != null) {
            for (String entry : rawEffects) {
                String[] tokens = entry.split(":");
                if (tokens.length < 3) continue;
                
                PotionEffectType type = PotionEffectType.getByName(tokens[0].toUpperCase());
                if (type == null) continue;
                
                throwEffects.add(new PotionEffect(
                    type,
                    Integer.parseInt(tokens[1]),
                    Integer.parseInt(tokens[2]),
                    true, false
                ));
            }
        }
    }
}