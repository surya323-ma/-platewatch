import com.sun.net.httpserver.*;
import java.io.*;
import java.net.URI;
import java.net.http.*;

/** Forwards uploads and the video stream to the Python service. */
class VisionProxy implements HttpHandler {
    private final HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
    private final String base;

    VisionProxy(String base) { this.base = base; }

    public void handle(HttpExchange x) throws IOException {
        HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(base + x.getRequestURI().getPath()));
        if (x.getRequestMethod().equals("POST")) {
            String type = x.getRequestHeaders().getFirst("Content-Type");
            if (type != null) req.header("Content-Type", type);
            req.POST(HttpRequest.BodyPublishers.ofInputStream(x::getRequestBody));
        }
        try {
            HttpResponse<InputStream> res = client.send(req.build(), HttpResponse.BodyHandlers.ofInputStream());
            res.headers().firstValue("Content-Type").ifPresent(v -> x.getResponseHeaders().set("Content-Type", v));
            x.sendResponseHeaders(res.statusCode(), 0);
            try (InputStream in = res.body(); OutputStream out = x.getResponseBody()) {
                byte[] buffer = new byte[8192];
                for (int n; (n = in.read(buffer)) != -1; ) { out.write(buffer, 0, n); out.flush(); }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (java.net.ConnectException e) {
            Server.send(x, 502, "text/plain", "Vision service is not running");
        }
    }
}
