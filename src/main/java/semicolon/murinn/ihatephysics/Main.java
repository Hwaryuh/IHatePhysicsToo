package semicolon.murinn.ihatephysics;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public class Main extends JavaPlugin {
    private static Main instance;

    static boolean PHYSICS_REMOVER = false;

    @Override
    public void onEnable() {
        instance = this;

        registerEvents();
        registerCommands();
    }

    public static Main inst() {
        return instance;
    }

    private void registerEvents() {
        getServer().getPluginManager().registerEvents(new GlobalListener(), this);
    }

    private void registerCommands() {
        Objects.requireNonNull(getCommand("hatephysics")).setExecutor(new IHPCommand());
        Objects.requireNonNull(getCommand("hatephysics")).setTabCompleter(new IHPCommand());
    }
}