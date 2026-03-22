package br.felps.clan;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ClanData {
    private String name;
    private String tag;
    private UUID leader;
    private Set<UUID> members;

    public ClanData(String name, String tag, UUID leader) {
        this.name = name;
        this.tag = tag;
        this.leader = leader;
        this.members = new HashSet<>();
        this.members.add(leader);
    }

    public String getName() {
        return name;
    }

    public String getTag() {
        return tag;
    }

    public UUID getLeader() {
        return leader;
    }

    public Set<UUID> getMembers() {
        return members;
    }

    public void addMember(UUID player) {
        members.add(player);
    }

    public void removeMember(UUID player) {
        members.remove(player);
    }

    public boolean isMember(UUID player) {
        return members.contains(player);
    }
}
