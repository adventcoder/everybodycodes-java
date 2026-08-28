package common;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.HttpCookie;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class Client {
    private static final String apiBaseUrl = "https://api.everybody.codes/";
    private static final String assetsBaseUrl = "https://everybody.codes/assets/";

    private final CookieManager cookieManager;
    private final HttpClient client;
    private final Cache assetsCache;

    public Client() throws IOException {
        cookieManager = new CookieManager(null, CookiePolicy.ACCEPT_ALL);

        client = HttpClient.newBuilder()
            .cookieHandler(cookieManager)
            .build();

        assetsCache = new Cache("assets");
    }

    public void setSession(String session) {
        HttpCookie cookie = new HttpCookie("everybody-codes", session);
        cookieManager.getCookieStore().add(URI.create(apiBaseUrl), cookie);
    }

    public JsonElement api(String path) throws IOException {
        return JsonParser.parseString(GET(apiBaseUrl + path));
    }

    public String asset(String path) throws IOException {
        return assetsCache.computeIfAbsent(path, () -> GET(assetsBaseUrl + path));
    }

    public JsonObject getInput(int event, int quest, String seed) throws IOException {
        String path = String.format("%d/%d/input/%s.json", event, quest, seed);
        return JsonParser.parseString(asset(path)).getAsJsonObject();
    }

    private String GET(String url) throws IOException {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .GET()
            .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 != 2) {
                throw new IOException("HTTP " + response.statusCode() + ": " + response.body());
            }

            return response.body();
        } catch (InterruptedException ex) {
            throw new InterruptedIOException();
        }
    }

    private static class Cache {
        private final Path baseDir;

        public Cache(String prefix) throws IOException {
            baseDir = Files.createTempDirectory("everybody_codes").resolve(prefix);
        }

        public String computeIfAbsent(String path, IOSupplier<String> supplier) throws IOException {
            Path file = baseDir.resolve(path);
            if (Files.exists(file))
                return Files.readString(file);

            String text = supplier.get();

            Files.createDirectories(baseDir.getParent());
            try {
                Files.writeString(file, text);
            } catch (IOException ex) {
                Files.deleteIfExists(file);
                throw ex;
            }
            return text;
        }
    }

    private static interface IOSupplier<T> {
        public T get() throws IOException;
    }
}
