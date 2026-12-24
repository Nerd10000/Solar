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

    public static boolean updateAvailable = false;
    public static String latestVersion;

    private final JavaPlugin plugin;

    public UpdateChecker(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void check() {
        plugin.getLogger().info("[UpdateChecker] Starting update check...");

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {

                HttpRequest request = HttpRequest.newBuilder(URI.create(LATEST_URL))
                        .header("User-Agent", plugin.getName())
                        .timeout(TIMEOUT)
                        .GET()
                        .build();

                HttpResponse<String> response =
                        HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() != 200) {
                    plugin.getLogger().warning("[UpdateChecker] Update check failed: HTTP " + response.statusCode());
                    return;
                }

                plugin.getLogger().info("[UpdateChecker] Parsing latest version...");

                String latest = JsonParser.parseString(response.body())
                        .getAsJsonObject()
                        .get("tag_name")
                        .getAsString();

                String current = plugin.getDescription().getVersion();
                plugin.getLogger().info("[UpdateChecker] Comparing versions...");

                boolean updateAvailable2 = VersionComparator.isNewer(current, latest);

                if (updateAvailable2) {
                    plugin.getLogger().info("—".repeat(15));
                    plugin.getLogger()
                            .info("[UpdateChecker] Update available: " + latest + " (running " + current + ")");
                    latestVersion = latest;
                    plugin.getLogger().info("—".repeat(15));
                    updateAvailable = true;
                } else {
                    plugin.getLogger().info("[UpdateChecker] Plugin is up to date.");

                    updateAvailable = false;
                }

            } catch (Exception e) {
                plugin.getLogger().warning("[UpdateChecker] Update check failed: " + e.getMessage());
                plugin.getLogger().log(java.util.logging.Level.WARNING, "[UpdateChecker] Exception details:", e);
            }
        });
    }
}
