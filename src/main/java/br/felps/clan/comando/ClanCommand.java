package br.felps.clan.comando;

import br.felps.clan.Clan;
import br.felps.clan.ClanData;
import br.felps.clan.ClanManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ClanCommand implements CommandExecutor {

    private ClanManager clanManager;

    public ClanCommand(ClanManager clanManager) {
        this.clanManager = clanManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Este comando só pode ser usado por jogadores.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage("Uso: /clan <criar|entrar|sair|info> [args]");
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "criar":
                if (args.length < 3) {
                    player.sendMessage("Uso: /clan criar <tag> <nome>");
                    return true;
                }
                String tag = args[1];
                String name = args[2];
                if (clanManager.createClan(name, tag, player)) {
                    player.sendMessage("Clan '" + name + "' com tag '" + tag + "' criado com sucesso!");
                } else {
                    player.sendMessage("Tag já existe ou erro ao criar clan.");
                }
                break;
            case "entrar":
                if (args.length < 2) {
                    player.sendMessage("Uso: /clan entrar <tag>");
                    return true;
                }
                String joinTag = args[1];
                if (clanManager.joinClan(joinTag, player)) {
                    player.sendMessage("Você entrou no clan com tag '" + joinTag + "'!");
                } else {
                    player.sendMessage("Clan não encontrado ou você já é membro.");
                }
                break;
            case "sair":
                if (clanManager.leaveClan(player)) {
                    player.sendMessage("Você saiu do clan.");
                } else {
                    player.sendMessage("Você não está em nenhum clan.");
                }
                break;
            case "info":
                if (args.length == 1) {
                    ClanData clan = clanManager.getPlayerClan(player.getUniqueId());
                    if (clan != null) {
                        player.sendMessage("Clan: " + clan.getName() + " [" + clan.getTag() + "]");
                        player.sendMessage("Líder: " + Clan.getInstance().getServer().getOfflinePlayer(clan.getLeader()).getName());
                        player.sendMessage("Membros: " + clan.getMembers().size());
                    } else {
                        player.sendMessage("Você não está em nenhum clan.");
                    }
                } else if (args.length == 2) {
                    // Info de outro clan
                    String infoTag = args[1];
                    ClanData clan = clanManager.getClanByTag(infoTag);
                    if (clan != null) {
                        player.sendMessage("Clan: " + clan.getName() + " [" + clan.getTag() + "]");
                        player.sendMessage("Líder: " + Clan.getInstance().getServer().getOfflinePlayer(clan.getLeader()).getName());
                        player.sendMessage("Membros: " + clan.getMembers().size());
                    } else {
                        player.sendMessage("Clan com tag '" + infoTag + "' não encontrado.");
                    }
                } else {
                    player.sendMessage("Uso: /clan info [tag]");
                }
                break;
            default:
                player.sendMessage("Subcomando desconhecido.");
                break;
        }

        return true;
    }
}
