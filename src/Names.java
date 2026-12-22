package watchlist;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class Names {
    private final Path file;
    private final SortedSet<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

    public Names(Path file) throws IOException {
        this.file = file;
        Files.createDirectories(file.getParent());
        if (Files.notExists(file)) Files.createFile(file);
        for (String line : Files.readAllLines(file))
            if (valid(line.strip())) names.add(line.strip());
    }

    public static boolean valid(String name) {
        return name.matches("[A-Za-z0-9_]{1,16}");
    }

    public Set<String> all() {
        return Collections.unmodifiableSet(names);
    }

    public boolean edit(String name, boolean add) throws IOException {
        if (!valid(name) || names.contains(name) == add) return false;
        var next = new TreeSet<>(names);
        if (add) next.add(name); else next.remove(name);
        Path temp = Files.createTempFile(file.getParent(), "names", ".tmp");
        try {
            Files.write(temp, next);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
        names.clear();
        names.addAll(next);
        return true;
    }

    public static Map<String, List<String>> group(Collection<String> roster, Names cheats, Names teams) {
        var unique = new TreeSet<String>(String.CASE_INSENSITIVE_ORDER);
        unique.addAll(roster);
        var groups = new LinkedHashMap<String, List<String>>();
        for (String label : List.of("Cheaters", "Preteamers", "Others"))
            groups.put(label, new ArrayList<>());
        for (String name : unique) {
            boolean red = cheats.names.contains(name), blue = teams.names.contains(name);
            if (red) groups.get("Cheaters").add(name);
            if (blue) groups.get("Preteamers").add(name);
            if (!red && !blue) groups.get("Others").add(name);
        }
        return groups;
    }
}
