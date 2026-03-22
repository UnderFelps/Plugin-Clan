package br.felps.clan;

import java.sql.*;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class DatabaseHelper {
    private Connection connection;

    public DatabaseHelper() {
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:clans.db");
            createTables();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void createTables() throws SQLException {
        String createClansTable = "CREATE TABLE IF NOT EXISTS clans (" +
                "tag TEXT PRIMARY KEY," +
                "name TEXT NOT NULL," +
                "leader TEXT NOT NULL" +
                ");";
        String createMembersTable = "CREATE TABLE IF NOT EXISTS members (" +
                "tag TEXT," +
                "player_uuid TEXT," +
                "PRIMARY KEY (tag, player_uuid)," +
                "FOREIGN KEY (tag) REFERENCES clans(tag) ON DELETE CASCADE" +
                ");";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createClansTable);
            stmt.execute(createMembersTable);
        }
    }

    public void saveClan(ClanData clan) {
        try {
            String insertClan = "INSERT OR REPLACE INTO clans (tag, name, leader) VALUES (?, ?, ?);";
            PreparedStatement pstmt = connection.prepareStatement(insertClan);
            pstmt.setString(1, clan.getTag());
            pstmt.setString(2, clan.getName());
            pstmt.setString(3, clan.getLeader().toString());
            pstmt.executeUpdate();

            String deleteMembers = "DELETE FROM members WHERE tag = ?;";
            PreparedStatement deleteStmt = connection.prepareStatement(deleteMembers);
            deleteStmt.setString(1, clan.getTag());
            deleteStmt.executeUpdate();

            String insertMember = "INSERT INTO members (tag, player_uuid) VALUES (?, ?);";
            for (UUID member : clan.getMembers()) {
                PreparedStatement memberStmt = connection.prepareStatement(insertMember);
                memberStmt.setString(1, clan.getTag());
                memberStmt.setString(2, member.toString());
                memberStmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ClanData loadClan(String tag) {
        try {
            String query = "SELECT * FROM clans WHERE tag = ?;";
            PreparedStatement pstmt = connection.prepareStatement(query);
            pstmt.setString(1, tag);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String name = rs.getString("name");
                UUID leader = UUID.fromString(rs.getString("leader"));
                ClanData clan = new ClanData(name, tag, leader);

                String memberQuery = "SELECT player_uuid FROM members WHERE tag = ?;";
                PreparedStatement memberStmt = connection.prepareStatement(memberQuery);
                memberStmt.setString(1, tag);
                ResultSet memberRs = memberStmt.executeQuery();
                while (memberRs.next()) {
                    clan.addMember(UUID.fromString(memberRs.getString("player_uuid")));
                }
                return clan;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void deleteClan(String tag) {
        try {
            String deleteClan = "DELETE FROM clans WHERE tag = ?;";
            PreparedStatement pstmt = connection.prepareStatement(deleteClan);
            pstmt.setString(1, tag);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Set<String> getAllTags() {
        Set<String> tags = new HashSet<>();
        try {
            String query = "SELECT tag FROM clans;";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                tags.add(rs.getString("tag"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tags;
    }

    public void close() {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
