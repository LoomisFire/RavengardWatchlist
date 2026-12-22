package watchlist;

import java.io.IOException;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;

public final class Watchlist implements ClientModInitializer {
    private Game game = new Game();
    private Names cheats, teams;

    @Override public void onInitializeClient() {
        var dir = FabricLoader.getInstance().getConfigDir().resolve("ravengard-watchlist");
        try {
            cheats = new Names(dir.resolve("cheaters.txt"));
            teams = new Names(dir.resolve("preteamers.txt"));
        } catch (IOException e) {
            System.getLogger("RavengardWatchlist").log(System.Logger.Level.ERROR, "Cannot load " + dir, e);
            return;
        }
        Commands.register("cheater", cheats, 0xff5555);
        Commands.register("preteamer", teams, 0x55ffff);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> game = new Game());
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            var mc = Minecraft.getInstance();
            var server = mc.getCurrentServer();
            if (overlay || server == null) return;
            String host = server.ip.split(":", 2)[0].toLowerCase(Locale.ROOT);
            if (!(host.equals("hypixel.net") || host.endsWith(".hypixel.net"))) return;
            game.accept(message.getString());
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!game.pending()) return;
            var players = roster(mc);
            if (game.tick(!players.isEmpty() && mc.getResourceManager().getNamespaces()
                    .contains("hypixel_ravengard"))) announce(mc, players);
        });
    }

    static Set<String> roster(Minecraft mc) {
        var names = new TreeSet<String>(String.CASE_INSENSITIVE_ORDER);
        var connection = mc.getConnection();
        if (connection == null || mc.player == null || mc.level == null) return names;
        var listed = connection.getListedOnlinePlayers();
        for (var info : connection.getOnlinePlayers()) {
            var profile = info.getProfile();
            if ((listed.contains(info) || profile.id().version() == 4)
                    && info.getGameMode() != GameType.SPECTATOR
                    && !profile.id().equals(mc.player.getUUID()) && Names.valid(profile.name()))
                names.add(profile.name());
        }
        for (var player : mc.level.players()) {
            var profile = player.getGameProfile();
            if (!player.isRemoved() && !player.isSpectator() && profile.id().version() == 4
                    && !profile.id().equals(mc.player.getUUID()) && Names.valid(profile.name()))
                names.add(profile.name());
        }
        names.remove(mc.player.getGameProfile().name());
        return names;
    }

    private void announce(Minecraft mc, Set<String> players) {
        var chat = Component.literal("Ravengard Watchlist (" + players.size() + " Players)").withColor(0xffaa00);
        Names.group(players, cheats, teams).forEach((label, names) -> {
            int color = switch (label) {
                case "Cheaters" -> 0xff5555;
                case "Preteamers" -> 0x55ffff;
                default -> 0xaaaaaa;
            };
            if (!names.isEmpty()) chat.append(Component.literal("\n" + label + " (" + names.size()
                    + "): " + String.join(", ", names)).withColor(color));
        });
        mc.gui.hud.getChat().addClientSystemMessage(chat);
    }
}
