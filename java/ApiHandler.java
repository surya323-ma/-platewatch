import com.sun.net.httpserver.*;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

class ApiHandler implements HttpHandler {
    private final RecordStore store;

    ApiHandler(RecordStore store) { this.store = store; }

    public void handle(HttpExchange x) throws IOException {
        if (x.getRequestMethod().equals("POST")) {
            Map<String, String> f = new HashMap<>();
            for (String p : new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8).split("&")) {
                String[] kv = p.split("=", 2);
                if (kv.length == 2) f.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8)
                        .replaceAll("[^A-Za-z0-9:\\-]", ""));
            }
            if (!f.containsKey("id")) { Server.send(x, 400, "text/plain", "missing id"); return; }
            store.put(f.get("id"), f.getOrDefault("type", ""), f.getOrDefault("plate", ""), f.getOrDefault("time", ""));
        }
        Server.send(x, 200, "application/json", store.json());
    }
}
