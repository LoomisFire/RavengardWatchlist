package watchlist;

import java.util.Locale;

public final class Game {
    private boolean pregame, announced;
    private int ticksLeft;

    public boolean pending() { return ticksLeft > 0; }

    public boolean tick(boolean ready) {
        if (!pending()) return false;
        if (!ready) {
            ticksLeft--;
            return false;
        }
        ticksLeft = 0;
        return true;
    }

    public boolean accept(String message) {
        String text = message.replace("\\n", " ").replaceAll("§.|[\\p{Co}]", "").strip()
                .replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        if (text.matches("found server, initiating transfer to [\\w-]+\\.\\.\\.")) {
            pregame = announced = false;
            ticksLeft = 0;
        } else if (text.equals("game info") ||
                   text.equals("leaving during pre-game will result in death!")) {
            pregame = true;
        } else if (pregame && !announced && (text.equals("the game starts in 1 second!")
                || text.equals("solo buff") || text.equals("the game has started!")
                || text.equals("you got lucky! you will receive double exp this game!"))) {
            announced = true;
            ticksLeft = 100;
            return true;
        }
        return false;
    }
}
