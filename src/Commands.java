package watchlist;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.IOException;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.*;

final class Commands {
    static void register(String category, Names list, int color) {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> {
            var root = literal(category);
            root.then(literal("list").executes(ctx -> {
                var names = list.all();
                String label = Character.toUpperCase(category.charAt(0)) + category.substring(1);
                ctx.getSource().sendFeedback(Component.literal(label + " list (" + names.size()
                        + "): " + (names.isEmpty() ? "Empty" : String.join(", ", names))).withColor(color));
                return 1;
            }));
            for (String verb : new String[]{"add", "remove", "check"}) {
                root.then(literal(verb).then(argument("name", StringArgumentType.word())
                    .suggests((ctx, builder) -> {
                        var options = Watchlist.roster(Minecraft.getInstance());
                        switch (verb) {
                            case "add" -> options.removeAll(list.all());
                            case "remove" -> { options.clear(); options.addAll(list.all()); }
                            case "check" -> options.addAll(list.all());
                        }
                        String prefix = builder.getRemaining();
                        for (String name : options)
                            if (name.regionMatches(true, 0, prefix, 0, prefix.length())) builder.suggest(name);
                        return builder.buildFuture();
                    })
                    .executes(ctx -> run(ctx.getSource(), category, list, color, verb,
                            StringArgumentType.getString(ctx, "name")))));
            }
            dispatcher.register(root);
        });
    }

    private static int run(FabricClientCommandSource source, String category, Names list,
                           int color, String verb, String name) {
        if (!Names.valid(name)) {
            source.sendError(Component.literal("Enter a Minecraft username without ranks or spaces."));
            return 0;
        }
        String action;
        try {
            if (verb.equals("check")) action = list.all().contains(name) ? " is on" : " is not on";
            else if (verb.equals("add")) action = list.edit(name, true) ? " added to" : " already on";
            else action = list.edit(name, false) ? " removed from" : " is not on";
        } catch (IOException e) {
            source.sendError(Component.literal("Could not save your " + category + " list: " + e.getMessage()));
            return 0;
        }
        source.sendFeedback(Component.literal(name + action + " your " + category + " list.").withColor(color));
        return 1;
    }
}
