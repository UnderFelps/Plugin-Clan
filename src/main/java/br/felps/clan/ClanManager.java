package br.felps.clan;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class ClanManager {
    private Map<String, ClanData> clansByTag = new HashMap<>();
    private Map<UUID, ClanData> playerClans = new HashMap<>();
    private DatabaseHelper db;

    public ClanManager(DatabaseHelper db) {
        this.db = db;
        loadAllClans();
    }

    private void loadAllClans() {
        Set<String> tags = db.getAllTags();
        for (String tag : tags) {
            ClanData clan = db.loadClan(tag);
            if (clan != null) {
                clansByTag.put(tag.toLowerCase(), clan);
                for (UUID member : clan.getMembers()) {
                    playerClans.put(member, clan);
                }
            }
        }
    }

    public boolean createClan(String name, String tag, Player leader) {
        if (clansByTag.containsKey(tag.toLowerCase())) {
            return false; // Tag ja existe
        }
        ClanData clan = new ClanData(name, tag, leader.getUniqueId());
        clansByTag.put(tag.toLowerCase(), clan);
        playerClans.put(leader.getUniqueId(), clan);
        db.saveClan(clan);
        return true;
    }

    public ClanData getClanByTag(String tag) {
        return clansByTag.get(tag.toLowerCase());
    }

    public ClanData getPlayerClan(UUID player) {
        return playerClans.get(player);
    }

    public boolean joinClan(String tag, Player player) {
        ClanData clan = getClanByTag(tag);
        if (clan == null || clan.isMember(player.getUniqueId())) {
            return false;
        }
        clan.addMember(player.getUniqueId());
        playerClans.put(player.getUniqueId(), clan);
        db.saveClan(clan);
        return true;
    }

    public boolean leaveClan(Player player) {
        ClanData clan = getPlayerClan(player.getUniqueId());
        if (clan == null) {
            return false;
        }
        clan.removeMember(player.getUniqueId());
        playerClans.remove(player.getUniqueId());
        db.saveClan(clan);
        return true;
    }

    public void disbandClan(String tag) {
        ClanData clan = clansByTag.remove(tag.toLowerCase());
        if (clan != null) {
            for (UUID member : clan.getMembers()) {
                playerClans.remove(member);
            }
            db.deleteClan(tag);
        }
    }
}
