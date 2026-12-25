import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.concurrent.Executors;

public class Server {
    public static void main(String[] args) throws IOException {
        RecordStore store = new RecordStore(Path.of("data/plates.csv"));
        VisionProxy proxy = new VisionProxy(System.getenv().getOrDefault("VISION_URL", "http://127.0.0.1:5000"));
        Auth auth = new Auth(System.getenv().getOrDefault("APP_PASSWORD", ""));
        HttpServer s = HttpServer.create(new InetSocketAddress(8080), 0);
        s.setExecutor(Executors.newCachedThreadPool()); // video must not block the API
        s.createContext("/", x -> send(x, 200, "text/html", Files.readString(Path.of("ui/index.html")))).setAuthenticator(auth.get());
        s.createContext("/api/records", new ApiHandler(store)).setAuthenticator(auth.get());
        s.createContext("/api/export", x -> {
            x.getResponseHeaders().set("Content-Disposition", "attachment; filename=plates.csv");
            send(x, 200, "text/csv", store.csv());
        }).setAuthenticator(auth.get());
        s.createContext("/source", proxy).setAuthenticator(auth.get());
        s.createContext("/video", proxy).setAuthenticator(auth.get());
        s.start();
        System.out.println("Dashboard: http://localhost:8080");
    }

    static void send(HttpExchange x, int code, String type, String body) throws IOException {
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        x.sendResponseHeaders(code, b.length);
        try (OutputStream o = x.getResponseBody()) { o.write(b); }
    }
}
