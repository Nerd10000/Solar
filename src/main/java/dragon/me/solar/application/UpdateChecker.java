package dragon.me.solar.application;

import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class UpdateChecker {

    private static final String LATEST_URL = "https://api.github.com/repos/Nerd10000/Solar-vcs/releases/latest";

    /** Don't let a slow API hang the check. */
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final JavaPlugin plugin;

    public UpdateChecker(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /** Checks once, off the main thread, and logs a message if a newer version exists. */
    public void check() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                HttpRequest request = HttpRequest.newBuilder(URI.create(LATEST_URL))
                        .header("User-Agent", plugin.getName()) // GitHub rejects requests without one
                        .timeout(TIMEOUT)
                        .GET()
                        .build();
                HttpResponse<String> response =
                        HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() != 200) {
                    plugin.getLogger().warning("Update check failed: HTTP " + response.statusCode());
                    return;
                }

                String latest = JsonParser.parseString(response.body())
                        .getAsJsonObject()
                        .get("tag_name")
                        .getAsString();
                String current = plugin.getDescription().getVersion();

                if (VersionComparator.isNewer(current, latest)) {
                    plugin.getLogger().info("Update available: " + latest + " (running " + current + ")");
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Update check failed: " + e.getMessage());
            }
        });
    }
}
