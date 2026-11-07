package dragon.me.solar.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dragon.me.solar.configs.utils.ItemStackSerializer;
import java.nio.file.Path;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.spongepowered.configurate.BasicConfigurationNode;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

class ItemStackSerializerTests {

    /** Number of slots in a player inventory (36 main + 4 armor + 1 offhand). */
    private static final int INVENTORY_SIZE = 41;

    /**
     * Value written for an empty slot. A null child would be dropped from the
     * list by Configurate, shifting every later item down and breaking slot
     * indices. The serializer reads an empty string back as null.
     */
    private static final String EMPTY_SLOT_MARKER = "";

    private ItemStackSerializer serializer;

    @TempDir
    private Path tempDir;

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
    // Helpers
    // -------------------------------------------------------

    private ConfigurationNode createNode() {
        return BasicConfigurationNode.root();
    }

    private ItemStack roundTrip(ItemStack original) throws SerializationException {

        ConfigurationNode node = createNode();

        serializer.serialize(ItemStack.class, original, node);

        return serializer.deserialize(ItemStack.class, node);
    }

    private void assertItemEquals(ItemStack expected, ItemStack actual) {
        if (expected == null) {
            assertThat(actual).isNull();
            return;
        }

        assertThat(actual).as("Deserialized item").isNotNull();

        assertThat(actual.getType()).isEqualTo(expected.getType());
        assertThat(actual.getAmount()).isEqualTo(expected.getAmount());
        assertThat(actual.isSimilar(expected)).isTrue();
    }

    private ConfigurationNode serializeArray(ItemStack[] items) throws SerializationException {

        ConfigurationNode root = createNode();

        for (ItemStack item : items) {
            ConfigurationNode slot = root.appendListNode();
            serializer.serialize(ItemStack.class, item, slot);
        }

        return root;
    }

    private ItemStack[] deserializeArray(ConfigurationNode root) throws SerializationException {

        List<? extends ConfigurationNode> slots = root.childrenList();
        ItemStack[] result = new ItemStack[slots.size()];

        for (int i = 0; i < slots.size(); i++) {
            result[i] = serializer.deserialize(ItemStack.class, slots.get(i));
        }

        return result;
    }

    // -------------------------------------------------------
    // Basic serialization
    // -------------------------------------------------------

    @Test
    void shouldSerializeAndDeserializeSimpleItem() throws SerializationException {

        ItemStack original = new ItemStack(Material.DIAMOND);

        assertItemEquals(original, roundTrip(original));
    }

    @Test
    void shouldPreserveItemAmount() throws SerializationException {

        ItemStack original = new ItemStack(Material.GOLDEN_APPLE, 16);

        assertItemEquals(original, roundTrip(original));
    }

    @Test
    void shouldPreserveDifferentMaterials() throws SerializationException {

        for (Material material : List.of(
                Material.STONE,
                Material.DIAMOND,
                Material.IRON_INGOT,
                Material.NETHERITE_SWORD,
                Material.GOLDEN_APPLE,
                Material.SHIELD)) {
            ItemStack original = new ItemStack(material);

            assertItemEquals(original, roundTrip(original));
        }
    }

    // -------------------------------------------------------
    // Metadata
    // -------------------------------------------------------

    @Test
    void shouldPreserveDisplayNameAndLore() throws SerializationException {

        ItemStack original = new ItemStack(Material.DIAMOND_SWORD);

        ItemMeta meta = original.getItemMeta();
        meta.setDisplayName("Solar Test Sword");
        meta.setLore(List.of("First line", "Second line", "Third line"));

        original.setItemMeta(meta);

        assertItemEquals(original, roundTrip(original));
    }

    @Test
    void shouldPreserveEnchantments() throws SerializationException {

        ItemStack original = new ItemStack(Material.DIAMOND_SWORD);

        original.addUnsafeEnchantment(Enchantment.SHARPNESS, 10);
        original.addEnchantment(Enchantment.UNBREAKING, 3);

        ItemStack result = roundTrip(original);

        assertItemEquals(original, result);
        assertThat(result.getEnchantments()).isEqualTo(original.getEnchantments());
    }

    @Test
    void shouldPreserveDamage() throws SerializationException {

        ItemStack original = new ItemStack(Material.DIAMOND_SWORD);

        Damageable meta = (Damageable) original.getItemMeta();
        meta.setDamage(125);
        original.setItemMeta(meta);

        ItemStack result = roundTrip(original);

        assertItemEquals(original, result);
        assertThat(((Damageable) result.getItemMeta()).getDamage()).isEqualTo(125);
    }

    @Test
    void shouldPreserveUnbreakableState() throws SerializationException {

        ItemStack original = new ItemStack(Material.DIAMOND_CHESTPLATE);

        ItemMeta meta = original.getItemMeta();
        meta.setUnbreakable(true);
        original.setItemMeta(meta);

        assertItemEquals(original, roundTrip(original));
    }

    @Test
    void shouldPreserveItemFlags() throws SerializationException {

        ItemStack original = new ItemStack(Material.DIAMOND_SWORD);

        ItemMeta meta = original.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        original.setItemMeta(meta);

        assertItemEquals(original, roundTrip(original));
    }

    @Test
    void shouldPreservePersistentData() throws SerializationException {

        ItemStack original = new ItemStack(Material.DIAMOND);

        NamespacedKey key = new NamespacedKey("solar", "test");

        ItemMeta meta = original.getItemMeta();
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, "SolarCustomData");
        original.setItemMeta(meta);

        ItemStack result = roundTrip(original);

        assertItemEquals(original, result);

        assertThat(result.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING))
                .isEqualTo("SolarCustomData");
    }

    // -------------------------------------------------------
    // Null and empty handling
    // -------------------------------------------------------

    @Test
    void shouldSerializeNullItem() throws SerializationException {

        ConfigurationNode node = createNode();

        serializer.serialize(ItemStack.class, null, node);

        assertThat(node.raw()).isEqualTo(EMPTY_SLOT_MARKER);
    }

    @Test
    void shouldDeserializeNullItem() throws SerializationException {

        ConfigurationNode node = createNode();
        node.raw(null);

        assertThat(serializer.deserialize(ItemStack.class, node)).isNull();
    }

    @Test
    void shouldDeserializeEmptyStringAsNull() throws SerializationException {

        ConfigurationNode node = createNode();
        node.raw("");

        assertThat(serializer.deserialize(ItemStack.class, node)).isNull();
    }

    @Test
    void shouldDeserializeWhitespaceAsNull() throws SerializationException {

        ConfigurationNode node = createNode();
        node.raw("   ");

        assertThat(serializer.deserialize(ItemStack.class, node)).isNull();
    }

    // -------------------------------------------------------
    // Invalid input
    // -------------------------------------------------------

    /**
     * Requires ItemStackSerializer.deserialize to wrap the
     * IllegalArgumentException thrown by Base64 decoding in a
     * SerializationException. This test stays red until that is fixed
     * in the serializer itself.
     */
    @Test
    void shouldRejectInvalidBase64() {

        ConfigurationNode node = createNode();
        node.raw("%%%INVALID_BASE64%%%");

        assertThatThrownBy(() -> serializer.deserialize(ItemStack.class, node))
                .isInstanceOf(SerializationException.class);
    }

    // -------------------------------------------------------
    // Object independence
    // -------------------------------------------------------

    @Test
    void shouldReturnIndependentItemStack() throws SerializationException {

        ItemStack original = new ItemStack(Material.DIAMOND, 10);

        ItemStack result = roundTrip(original);

        assertThat(result).isNotSameAs(original);

        result.setAmount(5);

        assertThat(original.getAmount()).isEqualTo(10);
    }

    // -------------------------------------------------------
    // ItemStack[] serialization
    // -------------------------------------------------------

    @Test
    void shouldPreserveAllInventorySlots() throws SerializationException {

        ItemStack[] original = new ItemStack[INVENTORY_SIZE];

        original[0] = new ItemStack(Material.DIAMOND_SWORD);
        original[1] = new ItemStack(Material.GOLDEN_APPLE, 16);
        original[5] = new ItemStack(Material.ENDER_PEARL, 4);
        original[20] = new ItemStack(Material.STONE, 64);
        original[40] = new ItemStack(Material.SHIELD);

        ItemStack[] result = deserializeArray(serializeArray(original));

        assertThat(result).hasSameSizeAs(original);

        for (int i = 0; i < original.length; i++) {
            assertItemEquals(original[i], result[i]);
        }
    }

    @Test
    void shouldPreserveEmptySlots() throws SerializationException {

        ItemStack[] original = new ItemStack[INVENTORY_SIZE];

        original[0] = new ItemStack(Material.DIAMOND);
        original[40] = new ItemStack(Material.SHIELD);

        ItemStack[] result = deserializeArray(serializeArray(original));

        assertThat(result).hasSameSizeAs(original);
        assertThat(result[0]).isNotNull();
        assertThat(result[1]).isNull();
        assertThat(result[20]).isNull();
        assertThat(result[40]).isNotNull();
    }

    @Test
    void shouldPreserveEmptyInventory() throws SerializationException {

        ItemStack[] original = new ItemStack[INVENTORY_SIZE];

        ItemStack[] result = deserializeArray(serializeArray(original));

        assertThat(result).hasSameSizeAs(original);

        for (ItemStack item : result) {
            assertThat(item).isNull();
        }
    }

    @Test
    void shouldPreserveInventoryWithOnlyOneItem() throws SerializationException {

        ItemStack[] original = new ItemStack[INVENTORY_SIZE];
        original[17] = new ItemStack(Material.DIAMOND, 32);

        ItemStack[] result = deserializeArray(serializeArray(original));

        assertThat(result).hasSameSizeAs(original);
        assertThat(result[17].getAmount()).isEqualTo(32);

        for (int i = 0; i < result.length; i++) {
            if (i != 17) {
                assertThat(result[i]).isNull();
            }
        }
    }

    @Test
    void shouldPreserveInventorySlotsAcrossYamlSaveAndLoad() throws Exception {

        ItemStack[] original = new ItemStack[36];
        original[8] = new ItemStack(Material.DIAMOND_PICKAXE);
        original[17] = new ItemStack(Material.OAK_PLANKS, 64);
        original[26] = new ItemStack(Material.ARROW, 10);

        TypeSerializerCollection serializers = TypeSerializerCollection.builder()
                .registerAll(TypeSerializerCollection.defaults())
                .register(ItemStack.class, serializer)
                .build();

        YamlConfigurationLoader loader = YamlConfigurationLoader.builder()
                .path(tempDir.resolve("kit-items.yml"))
                .defaultOptions(options -> options.serializers(serializers))
                .build();

        ConfigurationNode root = loader.createNode();
        root.set(ItemStack[].class, original);
        loader.save(root);

        ItemStack[] result = loader.load().get(ItemStack[].class);

        assertThat(result).hasSameSizeAs(original);
        for (int i = 0; i < original.length; i++) {
            assertItemEquals(original[i], result[i]);
        }
    }
}
