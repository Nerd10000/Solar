package dragon.me.solar.hooks.api;

import org.bukkit.Bukkit;

public final class ApiThreadGuard {

    private ApiThreadGuard() {}

    public static void requireServerThread(String operation) {
        if (!Bukkit.isPrimaryThread()) {
            throw new IllegalStateException(operation + " must be called on the server thread");
        }
    }
}
