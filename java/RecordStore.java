import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Keeps one row per tracked vehicle and saves them to CSV. */
class RecordStore {
    private final Map<String, String[]> rows = new LinkedHashMap<>();
    private final Path file;

    RecordStore(Path file) throws IOException {
        this.file = file;
        Files.createDirectories(file.getParent());
        if (Files.exists(file))
            Files.readAllLines(file).stream().skip(1).map(l -> l.split(",", -1))
                 .filter(r -> r.length == 4).forEach(r -> rows.put(r[0], r));
    }

    synchronized void put(String id, String type, String plate, String time) throws IOException {
        rows.put(id, new String[]{id, type, plate, time});
        Files.writeString(file, csv());
    }

    synchronized String csv() {
        StringBuilder out = new StringBuilder("id,type,plate,time\n");
        rows.values().forEach(r -> out.append(String.join(",", r)).append('\n'));
        return out.toString();
    }

    synchronized String json() {
        StringJoiner out = new StringJoiner(",", "[", "]");
        for (String[] r : rows.values())
            out.add(String.format("{\"id\":\"%s\",\"type\":\"%s\",\"plate\":\"%s\",\"time\":\"%s\"}", (Object[]) r));
        return out.toString();
    }
}
