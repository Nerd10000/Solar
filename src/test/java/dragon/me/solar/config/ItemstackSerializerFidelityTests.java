package dragon.me.solar.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dragon.me.solar.configs.utils.ItemStackSerializer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.spongepowered.configurate.BasicConfigurationNode;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;

/**
 * Fidelity tests for items whose meta carries more than a name and lore.
 *
 * Each case must satisfy two properties:
 *  1. Full equality: deserialize(serialize(x)) equals x, using ItemStack.equals
 *     (stricter than isSimilar, which ignores amount and is lenient on meta).
 *  2. Idempotency: serializing the deserialized item yields the exact same
 *     string. If it does not, something is being lost or reordered on the way.
 *
 * Needs the junit-jupiter-params artifact on the test classpath.
 *
 * Caveat: MockBukkit implements these metas in a simplified way. A failure on a
 * single case can mean the serializer drops data OR that MockBukkit does not
 * model that meta. Confirm any failure once on a real Paper server.
 */
class ItemStackSerializerFidelityTests {

    /** Amount used for stackable cases so the amount check is meaningful. */
    private static final int STACK_AMOUNT = 7;

    /** Arbitrary RGB used for dyed armor; any non-default color works. */
    private static final int LEATHER_COLOR_RGB = 0x3A7BD5;

    /** Duration in ticks for the custom potion effect (10 seconds). */
    private static final int POTION_EFFECT_TICKS = 200;

    /** Amplifier 1 means level II. */
    private static final int POTION_EFFECT_AMPLIFIER = 1;

    /** Arbitrary custom model data id. */
    private static final int CUSTOM_MODEL_DATA_ID = 1234;

    /** Valid Base64 whose decoded bytes are not an ItemStack at all. */
    private static final String VALID_BASE64_GARBAGE =
            Base64.getEncoder().encodeToString("this is not an item".getBytes(StandardCharsets.UTF_8));

    private ItemStackSerializer serializer;

    @BeforeEach
    void setUp() {
        MockBukkit.mock();
        serializer = new ItemStackSerializer();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    // -------------------------------------------------------
    // Case factory
    // -------------------------------------------------------

    private static Arguments item(String name, Supplier<ItemStack> factory) {
        return Arguments.of(name, factory);
    }

    /**
     * Cases are built lazily through suppliers because ItemMeta needs a
     * running (mock) server, which only exists after setUp().
     */
    static Stream<Arguments> richItems() {
        return Stream.of(
                item("potion with custom effect", () -> {
                    ItemStack stack = new ItemStack(Material.POTION);
                    PotionMeta meta = (PotionMeta) stack.getItemMeta();
                    meta.setBasePotionType(PotionType.STRONG_HEALING);
                    meta.addCustomEffect(
                            new PotionEffect(PotionEffectType.SPEED, POTION_EFFECT_TICKS, POTION_EFFECT_AMPLIFIER),
                            true);
                    stack.setItemMeta(meta);
                    return stack;
                }),
                item("dyed leather armor", () -> {
                    ItemStack stack = new ItemStack(Material.LEATHER_CHESTPLATE);
                    LeatherArmorMeta meta = (LeatherArmorMeta) stack.getItemMeta();
                    meta.setColor(Color.fromRGB(LEATHER_COLOR_RGB));
                    stack.setItemMeta(meta);
                    return stack;
                }),
                item("written book", () -> {
                    ItemStack stack = new ItemStack(Material.WRITTEN_BOOK);
                    BookMeta meta = (BookMeta) stack.getItemMeta();
                    meta.setTitle("Solar Handbook");
                    meta.setAuthor("Dragon");
                    meta.addPages(Component.text("Page one"), Component.text("Page two"));
                    stack.setItemMeta(meta);
                    return stack;
                }),
                item("firework rocket", () -> {
                    ItemStack stack = new ItemStack(Material.FIREWORK_ROCKET);
                    FireworkMeta meta = (FireworkMeta) stack.getItemMeta();
                    meta.setPower(2);
                    meta.addEffect(FireworkEffect.builder()
                            .with(FireworkEffect.Type.BALL_LARGE)
                            .withColor(Color.RED, Color.ORANGE)
                            .withFade(Color.YELLOW)
                            .trail(true)
                            .build());
                    stack.setItemMeta(meta);
                    return stack;
                }),
                item("custom model data", () -> {
                    ItemStack stack = new ItemStack(Material.DIAMOND_SWORD);
                    ItemMeta meta = stack.getItemMeta();
                    meta.setCustomModelData(CUSTOM_MODEL_DATA_ID);
                    stack.setItemMeta(meta);
                    return stack;
                }),
                item("stack with amount and name", () -> {
                    ItemStack stack = new ItemStack(Material.ARROW, STACK_AMOUNT);
                    ItemMeta meta = stack.getItemMeta();
                    meta.setDisplayName("Solar Arrow");
                    meta.setLore(List.of("Fast", "Sharp"));
                    stack.setItemMeta(meta);
                    return stack;
                }));
    }

    // -------------------------------------------------------
    // Properties
    // -------------------------------------------------------

    @ParameterizedTest(name = "{0}")
    @MethodSource("richItems")
    void shouldRoundTripWithFullEquality(String name, Supplier<ItemStack> factory) throws SerializationException {

        ItemStack original = factory.get();

        ConfigurationNode node = BasicConfigurationNode.root();
        serializer.serialize(ItemStack.class, original, node);
        ItemStack result = serializer.deserialize(ItemStack.class, node);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(original);
        assertThat(result.getItemMeta()).isEqualTo(original.getItemMeta());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("richItems")
    void shouldBeIdempotentAcrossRepeatedRoundTrips(String name, Supplier<ItemStack> factory)
            throws SerializationException {

        ItemStack original = factory.get();

        ConfigurationNode first = BasicConfigurationNode.root();
        serializer.serialize(ItemStack.class, original, first);

        ItemStack once = serializer.deserialize(ItemStack.class, first);

        ConfigurationNode second = BasicConfigurationNode.root();
        serializer.serialize(ItemStack.class, once, second);

        assertThat(second.getString()).as("Serialized form after a round trip").isEqualTo(first.getString());
    }

    // -------------------------------------------------------
    // Corrupt data past the Base64 stage
    // -------------------------------------------------------

    /**
     * Valid Base64 that is not an item must surface as SerializationException.
     * Like shouldRejectInvalidBase64, this stays red until the serializer wraps
     * the bytes-to-ItemStack step as well as the Base64 decode.
     */
    @Test
    void shouldRejectValidBase64ThatIsNotAnItem() {

        ConfigurationNode node = BasicConfigurationNode.root();
        node.raw(VALID_BASE64_GARBAGE);

        assertThatThrownBy(() -> serializer.deserialize(ItemStack.class, node))
                .isInstanceOf(SerializationException.class);
    }
}
