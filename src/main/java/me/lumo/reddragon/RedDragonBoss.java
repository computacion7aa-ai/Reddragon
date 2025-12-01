package me.lumo.reddragon;

import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class RedDragonBoss extends JavaPlugin {

    @Override
    public void onEnable() {
        Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "[RedDragonBoss] Plugin activado correctamente!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!command.getName().equalsIgnoreCase("dragon"))
            return false;

        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Solo jugadores pueden usar este comando.");
            return true;
        }

        Player player = (Player) sender;
        Location spawnLoc = player.getLocation();

        // Spawn del dragón
        EnderDragon dragon = (EnderDragon) spawnLoc.getWorld().spawnEntity(spawnLoc, EntityType.ENDER_DRAGON);

        // Vida
        dragon.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(10000);
        dragon.setHealth(10000);

        // Nombre
        dragon.setCustomName(ChatColor.DARK_RED + "⚡ Red Dragon Boss ⚡");
        dragon.setCustomNameVisible(true);

        player.sendMessage(ChatColor.RED + "¡El Dragón Boss ha sido invocado!");

        // AI simple: alterna entre volar y bajar
        Bukkit.getScheduler().runTaskTimer(this, task -> {

            if (dragon.isDead()) {
                task.cancel();
                return;
            }

            // 50% de las veces flota más arriba
            if (Math.random() < 0.5) {
                Location up = dragon.getLocation().clone();
                up.setY(up.getY() + 6);
                dragon.teleport(up);
                spawnLoc.getWorld().spawnParticle(Particle.FLAME, up, 40, 2, 1, 2, 0.1);
            } else {
                // 50% baja a modo terrestre
                Location down = dragon.getLocation().clone();
                down.setY(down.getY() - 6);
                dragon.teleport(down);
                spawnLoc.getWorld().spawnParticle(Particle.SMOKE_LARGE, down, 30, 2, 1, 2, 0.1);
            }

            // Rugido cada ciclo
            dragon.getWorld().playSound(dragon.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 10f, 0.6f);

        }, 40, 40); // cada 2 segundos

        return true;
    }
}
