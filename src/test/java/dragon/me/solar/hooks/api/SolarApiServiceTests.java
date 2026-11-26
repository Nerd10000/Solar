package dragon.me.solar.hooks.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import dragon.me.solar.api.SolarAPI;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;

class SolarApiServiceTests {

    @BeforeEach
    void startServer() {
        MockBukkit.mock();
    }

    @AfterEach
    void stopServer() {
        MockBukkit.unmock();
    }

    @Test
    void registersAndUnregistersApiWithThePluginLifecycle() {
        Plugin owner = MockBukkit.createMockPlugin();
        SolarAPI api = mock(SolarAPI.class);
        SolarApiService service = new SolarApiService(owner);

        service.register(api);

        assertThat(Bukkit.getServicesManager().load(SolarAPI.class)).isSameAs(api);
        assertThat(service.api()).isSameAs(api);

        service.unregister();

        assertThat(Bukkit.getServicesManager().load(SolarAPI.class)).isNull();
        assertThat(service.api()).isNull();
    }

    @Test
    void rejectsDuplicateRegistration() {
        SolarApiService service = new SolarApiService(MockBukkit.createMockPlugin());
        service.register(mock(SolarAPI.class));

        assertThatThrownBy(() -> service.register(mock(SolarAPI.class))).isInstanceOf(IllegalStateException.class);
    }
}
