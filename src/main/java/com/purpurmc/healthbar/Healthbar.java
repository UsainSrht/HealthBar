package com.purpurmc.healthbar;

import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import space.arim.morepaperlib.MorePaperLib;
import space.arim.morepaperlib.scheduling.GracefulScheduling;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class Healthbar extends JavaPlugin {

    public static Healthbar instance;
    public static NamespacedKey visible;
    public static String livingtitle;
    public static String deadtitle;
    public static BossBar.Overlay baroverlay;
    public static BossBar.Color barcolor;
    public static int bartime;
    public static Collection<EntityType> blacklist;

    private MorePaperLib morePaperLib;
    private GracefulScheduling scheduling;

    @Override
    public void onEnable() {
        instance = this;
        morePaperLib = new MorePaperLib(this);
        scheduling = morePaperLib.scheduling();

        visible = new NamespacedKey(instance, "visible");

        getServer().getPluginManager().registerEvents(new DamageEvent(), this);

        CommandHandler.register(new HealthBarCommand("healthbar",
                "command to toggle/reload healthbar",
                "/healthbar (toggle|reload)",
                new ArrayList<>()));
        try {
            initializeYAML();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        getLogger().info("Using Folia scheduling: " + scheduling.isUsingFolia());
    }

    @Override
    public void onDisable() {
        BossBarUtils.cancelAllHideTasks();
        if (scheduling != null) {
            scheduling.cancelGlobalTasks();
        }
    }

    public static Healthbar getInstance() {
        return instance;
    }

    /**
     * API: whether the given player currently sees mob health bars.
     * Enabled by default; players turn it off with /healthbar toggle.
     */
    public boolean isHealthBarEnabled(Player player) {
        return !player.getPersistentDataContainer().has(visible, PersistentDataType.LONG);
    }

    /**
     * API: enable or disable mob health bars for the given player.
     * Persisted on the player, same as /healthbar toggle.
     */
    public void setHealthBarEnabled(Player player, boolean enabled) {
        if (enabled) {
            player.getPersistentDataContainer().remove(visible);
        } else {
            player.getPersistentDataContainer().set(visible, PersistentDataType.LONG, 1L);
        }
    }

    public GracefulScheduling getScheduling() {
        return scheduling;
    }

    public Collection<EntityType> getBlacklistEntities() {
        return blacklist;
    }

    public BossBar.Overlay getBaroverlay() {
        return baroverlay;
    }

    public BossBar.Color getBarcolor() {
        return barcolor;
    }

    public String getLivingtitle() {
        return livingtitle;
    }

    public String getDeadtitle() {
        return deadtitle;
    }

    public void initializeYAML() throws IOException {
        saveDefaultConfig();
        getLogger().info("Loading config.yml");
        FileConfiguration configyml = getConfig();

        livingtitle = configyml.getString("bar.title.living", "<gray><health>/<max> <reset><name> -<damage><red>♥");

        deadtitle = configyml.getString("bar.title.dead", "<gray><health>/<max> <dark_gray>☠ <name> ☠ <reset>-<damage><red>♥");

        String overlay = configyml.getString("bar.overlay", "PROGRESS");
        baroverlay = BossBar.Overlay.valueOf(overlay);

        String color = configyml.getString("bar.color", "RED");
        barcolor = BossBar.Color.valueOf(color);

        List<String> Lblacklist = configyml.getStringList("blacklist");
        Collection<EntityType> blacklistentitytpye = new ArrayList<>();
        Lblacklist.forEach(str -> blacklistentitytpye.add(EntityType.valueOf(str))
        );

        blacklist = blacklistentitytpye;

        bartime = configyml.getInt("bar.time", 100);
    }
}
