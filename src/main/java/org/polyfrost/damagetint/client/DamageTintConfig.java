/* Based on DamageTint by Polyfrost. Modified by JustHari01 for 1.20.1 Fabric and YACL. */
package org.polyfrost.damagetint.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import org.polyfrost.damagetint.client.utils.DamageVariant;
import org.polyfrost.damagetint.client.utils.OverlayModifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Color;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class DamageTintConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("DamageTint");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("damagetint.json");
    private static final Color DEFAULT_COLOR = new Color(0x4DFF0000, true);
    private static final Color DEFAULT_CRIT_COLOR = new Color(0x66CFA62B, true);

    public static boolean enabled = true;
    public static Color colorV2 = DEFAULT_COLOR;
    public static boolean colorChroma;
    public static boolean separateColors;
    public static Color melee = DEFAULT_COLOR;
    public static boolean meleeChroma;
    public static Color ranged = DEFAULT_COLOR;
    public static boolean rangedChroma;
    public static Color explosion = DEFAULT_COLOR;
    public static boolean explosionChroma;
    public static Color magic = DEFAULT_COLOR;
    public static boolean magicChroma;
    public static Color crit = DEFAULT_CRIT_COLOR;
    public static boolean critChroma;
    public static boolean fade;
    public static int fadeDuration = 10;
    public static boolean fadeDeath;

    static {
        load();
    }

    private DamageTintConfig() {
    }

    public static Screen createScreen(Screen parent) {
        OptionGroup.Builder general = OptionGroup.createBuilder().name(Component.literal("General"));
        general.option(bool("Enable Damage Tint", true, () -> enabled, value -> enabled = value));
        general.option(color("Damage Tint Color", DEFAULT_COLOR, () -> colorV2, value -> colorV2 = value));
        general.option(bool("Chroma", false, () -> colorChroma, value -> colorChroma = value));

        OptionGroup.Builder damageTypes = OptionGroup.createBuilder().name(Component.literal("Separate Colors Per Damage Type"));
        damageTypes.option(bool("Enable Separate Colors", false, () -> separateColors, value -> separateColors = value));
        addColorOptions(damageTypes, "Melee", DEFAULT_COLOR, () -> melee, value -> melee = value,
                () -> meleeChroma, value -> meleeChroma = value);
        addColorOptions(damageTypes, "Ranged", DEFAULT_COLOR, () -> ranged, value -> ranged = value,
                () -> rangedChroma, value -> rangedChroma = value);
        addColorOptions(damageTypes, "Explosion", DEFAULT_COLOR, () -> explosion, value -> explosion = value,
                () -> explosionChroma, value -> explosionChroma = value);
        addColorOptions(damageTypes, "Magic", DEFAULT_COLOR, () -> magic, value -> magic = value,
                () -> magicChroma, value -> magicChroma = value);
        addColorOptions(damageTypes, "Critical Hit", DEFAULT_CRIT_COLOR, () -> crit, value -> crit = value,
                () -> critChroma, value -> critChroma = value);

        OptionGroup.Builder fadeOptions = OptionGroup.createBuilder().name(Component.literal("Fade"));
        fadeOptions.option(bool("Fade Out Damage Tint", false, () -> fade, value -> fade = value));
        fadeOptions.option(Option.<Integer>createBuilder()
                .name(Component.literal("Fade Duration (ticks)"))
                .binding(10, () -> fadeDuration, value -> fadeDuration = value)
                .controller(option -> IntegerSliderControllerBuilder.create(option).range(1, 10).step(1))
                .build());
        fadeOptions.option(bool("Fade Out Dead Entities", false, () -> fadeDeath, value -> fadeDeath = value));

        ConfigCategory category = ConfigCategory.createBuilder()
                .name(Component.literal("DamageTint"))
                .group(general.build())
                .group(damageTypes.build())
                .group(fadeOptions.build())
                .build();

        return YetAnotherConfigLib.createBuilder()
                .title(Component.literal("DamageTint (UNOFFICIAL)"))
                .category(category)
                .save(() -> {
                    save();
                    updateOverlayColors();
                })
                .build()
                .generateScreen(parent);
    }

    private static void addColorOptions(OptionGroup.Builder group, String name, Color defaultColor,
                                        Supplier<Color> colorGetter, Consumer<Color> colorSetter,
                                        Supplier<Boolean> chromaGetter, Consumer<Boolean> chromaSetter) {
        group.option(color(name + " Damage Color", defaultColor, colorGetter, colorSetter));
        group.option(bool(name + " Chroma", false, chromaGetter, chromaSetter));
    }

    private static Option<Boolean> bool(String name, boolean defaultValue,
                                        Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return Option.<Boolean>createBuilder()
                .name(Component.literal(name))
                .binding(defaultValue, getter, setter)
                .controller(TickBoxControllerBuilder::create)
                .build();
    }

    private static Option<Color> color(String name, Color defaultValue,
                                       Supplier<Color> getter, Consumer<Color> setter) {
        return Option.<Color>createBuilder()
                .name(Component.literal(name))
                .binding(defaultValue, getter, setter)
                .controller(option -> ColorControllerBuilder.create(option).allowAlpha(true))
                .build();
    }

    public static boolean hasChroma() {
        return colorChroma || (separateColors && (meleeChroma || rangedChroma || explosionChroma || magicChroma || critChroma));
    }

    public static void updateOverlayColors() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            if (minecraft.gameRenderer != null) {
                applyOverlayColors((OverlayModifier) minecraft.gameRenderer.overlayTexture());
            }
        });
    }

    public static void applyOverlayColors(OverlayModifier overlay) {
        if (!enabled) {
            overlay.damageTint$restoreOverlayColors();
            return;
        }

        int[] columns = new int[DamageVariant.COLUMNS];
        Arrays.fill(columns, colorArgb(colorV2, colorChroma));
        if (separateColors) {
            columns[DamageVariant.MELEE.column()] = colorArgb(melee, meleeChroma);
            columns[DamageVariant.RANGED.column()] = colorArgb(ranged, rangedChroma);
            columns[DamageVariant.EXPLOSION.column()] = colorArgb(explosion, explosionChroma);
            columns[DamageVariant.MAGIC.column()] = colorArgb(magic, magicChroma);
            columns[DamageVariant.CRIT.column()] = colorArgb(crit, critChroma);
        }
        overlay.damageTint$setOverlayColors(columns, fade);
    }

    private static int colorArgb(Color color, boolean chroma) {
        if (!chroma) {
            return color.getRGB();
        }
        float hue = (System.nanoTime() % 5_000_000_000L) / 5_000_000_000.0f;
        int rgb = Color.HSBtoRGB(hue, 1.0f, 1.0f) & 0x00FFFFFF;
        return color.getAlpha() << 24 | rgb;
    }

    private static void load() {
        if (!Files.isRegularFile(CONFIG_PATH)) {
            return;
        }
        try {
            JsonObject root = GSON.fromJson(Files.readString(CONFIG_PATH, StandardCharsets.UTF_8), JsonObject.class);
            if (root == null) return;
            enabled = getBoolean(root, "enabled", enabled);
            colorV2 = getColor(root, "color", colorV2);
            colorChroma = getBoolean(root, "colorChroma", colorChroma);
            separateColors = getBoolean(root, "separateColors", separateColors);
            melee = getColor(root, "melee", melee);
            meleeChroma = getBoolean(root, "meleeChroma", meleeChroma);
            ranged = getColor(root, "ranged", ranged);
            rangedChroma = getBoolean(root, "rangedChroma", rangedChroma);
            explosion = getColor(root, "explosion", explosion);
            explosionChroma = getBoolean(root, "explosionChroma", explosionChroma);
            magic = getColor(root, "magic", magic);
            magicChroma = getBoolean(root, "magicChroma", magicChroma);
            crit = getColor(root, "crit", crit);
            critChroma = getBoolean(root, "critChroma", critChroma);
            fade = getBoolean(root, "fade", fade);
            fadeDuration = Math.max(1, Math.min(10, getInt(root, "fadeDuration", fadeDuration)));
            fadeDeath = getBoolean(root, "fadeDeath", fadeDeath);
        } catch (Exception exception) {
            LOGGER.warn("Could not load DamageTint configuration; using defaults", exception);
        }
    }

    private static boolean getBoolean(JsonObject root, String name, boolean fallback) {
        return root.has(name) ? root.get(name).getAsBoolean() : fallback;
    }

    private static int getInt(JsonObject root, String name, int fallback) {
        return root.has(name) ? root.get(name).getAsInt() : fallback;
    }

    private static Color getColor(JsonObject root, String name, Color fallback) {
        return root.has(name) ? new Color(root.get(name).getAsInt(), true) : fallback;
    }

    private static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("enabled", enabled);
        root.addProperty("color", colorV2.getRGB());
        root.addProperty("colorChroma", colorChroma);
        root.addProperty("separateColors", separateColors);
        root.addProperty("melee", melee.getRGB());
        root.addProperty("meleeChroma", meleeChroma);
        root.addProperty("ranged", ranged.getRGB());
        root.addProperty("rangedChroma", rangedChroma);
        root.addProperty("explosion", explosion.getRGB());
        root.addProperty("explosionChroma", explosionChroma);
        root.addProperty("magic", magic.getRGB());
        root.addProperty("magicChroma", magicChroma);
        root.addProperty("crit", crit.getRGB());
        root.addProperty("critChroma", critChroma);
        root.addProperty("fade", fade);
        root.addProperty("fadeDuration", fadeDuration);
        root.addProperty("fadeDeath", fadeDeath);
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(root) + System.lineSeparator(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            LOGGER.error("Could not save DamageTint configuration", exception);
        }
    }
}
