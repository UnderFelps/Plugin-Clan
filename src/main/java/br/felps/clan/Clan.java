package br.felps.clan;

import br.felps.clan.comando.ClanCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class Clan extends JavaPlugin {

    private static Clan instance;
    private ClanManager clanManager;
    private DatabaseHelper db;

    @Override
    public void onEnable() {
        instance = this;
        db = new DatabaseHelper();
        clanManager = new ClanManager(db);
        getCommand("clan").setExecutor(new ClanCommand(clanManager));
        getLogger().info("Clan plugin ativado!");
    }

    @Override
    public void onDisable() {
        if (db != null) {
            db.close();
        }
        getLogger().info("Clan plugin desativado!");
    }

    public static Clan getInstance() {
        return instance;
    }

    public ClanManager getClanManager() {
        return clanManager;
    }
}