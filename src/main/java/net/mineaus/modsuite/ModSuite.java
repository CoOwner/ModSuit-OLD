package net.mineaus.modsuite;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
@Setter
public class ModSuite extends JavaPlugin {
    /* instance of the main class */
    @Getter private static ModSuite instance;

    /* manager of modSuite */
    @Getter private ModSuiteManager modSuiteManager;

    @Override
    public void onEnable(){
        instance = this;

        this.modSuiteManager = new ModSuiteManager();

        this.getServer().getPluginManager().registerEvents(new ModSuiteListener(), this);
        this.getCommand("mod").setExecutor(new ModSuiteCommand());
    }

    @Override
    public void onDisable(){
        for (Player player : Bukkit.getOnlinePlayers()){
            this.modSuiteManager.disable(player);
        }

        instance = null;
    }
}
