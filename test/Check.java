import java.nio.file.*;
import java.util.*;
import watchlist.*;

class Check {
    static void require(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    public static void main(String[] args) throws Exception {
        String transfer = "Found server, initiating transfer to mini189DM...";
        String start = "The game starts in 1 second!";
        var game = new Game();
        require(!game.accept(start));
        require(!game.accept(" GAME INFO "));
        require(!game.accept("The game starts in 5 seconds!"));
        require(!game.accept(transfer)); // cancelled
        require(!game.accept(start));
        require(!game.accept("Leaving during pre-game will result in death!"));
        require(!game.accept("Name: " + start));
        require(game.accept(start));
        require(!game.tick(false) && game.tick(true) && !game.tick(true));
        for (String line : List.of(start, "GAME INFO", "The game starts in 5 seconds!", start, "SOLO BUFF"))
            require(!game.accept(line));
        require(!game.accept(transfer));
        require(!game.accept("GAME INFO"));
        require(game.accept("SOLO BUFF"));
        require(!game.accept(start));
        require(!game.accept(transfer) && !game.tick(true));

        Path dir = Files.createTempDirectory("watchlist-check");
        Path red = dir.resolve("red"), blue = dir.resolve("blue");
        try {
            Names a = new Names(red), b = new Names(blue);
            require(a.edit("Shared", true) && !a.edit("SHARED", true));
            require(!a.edit("Bad name", true) && b.edit("shared", true));
            require(b.edit("Second", true));
            var groups = Names.group(List.of("Other", "Shared", "shared", "Second"), new Names(red), new Names(blue));
            require(groups.get("Cheaters").equals(List.of("Shared")));
            require(groups.get("Preteamers").equals(List.of("Second", "Shared")));
            require(groups.get("Others").equals(List.of("Other")));
            require(a.edit("shared", false) && new Names(red).all().isEmpty());
            require(new Names(blue).all().contains("Shared"));
        } finally {
            Files.deleteIfExists(red);
            Files.deleteIfExists(blue);
            Files.delete(dir);
        }
        System.out.println("Game and list checks passed.");
        if (args.length > 0) {
            var replay = new Game();
            int count = 0;
            try (var lines = Files.lines(Path.of(args[0]))) {
                for (String line : (Iterable<String>) lines::iterator) {
                    String marker = "[System] [CHAT] ";
                    int index = line.indexOf(marker);
                    if (index < 0) continue;
                    replay.accept(line.substring(index + marker.length()));
                    if (replay.tick(true)) {
                        System.out.println(line.substring(0, 10));
                        count++;
                    }
                }
            }
            System.out.println("Replay announcements: " + count);
        }
    }
}
