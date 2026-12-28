package toni.sodiumextras.compat;

import java.util.Locale;
import java.util.function.IntFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import toni.sodiumextras.ExtrasConfig;
import toni.sodiumextras.ExtrasConfig.BoolValue;
import toni.sodiumextras.ExtrasConfig.DoubleValue;
import toni.sodiumextras.ExtrasConfig.EnumValue;
import toni.sodiumextras.ExtrasConfig.IntValue;
import toni.sodiumextras.SodiumExtras;
import toni.sodiumextras.feature.Fullscreen;
import toni.sodiumoptionsapi.api.options.ModOptionsBuilder;
import toni.sodiumoptionsapi.api.options.OptionBuilder;
import toni.sodiumoptionsapi.api.options.OptionImpact;
import toni.sodiumoptionsapi.api.options.SodiumOptions;

/**
 * The pages in Sodium's settings, through Sodium Options API: the same code gives pages in official Sodium (1.21.1 and
 * up) and in Sodium 0.5 / Embeddium (1.20.1). Only loaded when Sodium Options API is installed (SodiumExtrasClient
 * reaches it by name).
 */
public final class OptionsPage {
    private OptionsPage() {
    }

    private static Identifier id(String path) {
        return SodiumExtras.id(path);
    }

    private static Component text(String key) {
        return Component.translatable("sodium.extras.options." + key);
    }

    private static final IntFunction<Component> BLOCKS = value -> Component.translatable("sodium.extras.options.blocks", value);
    private static final IntFunction<Component> PERCENT = value -> Component.literal(value + "%");

    // Before 1.19 the game does not measure what the GPU does
    //? if >=1.19 {
    private static final java.util.Set<ExtrasConfig.FPSDisplaySystemMode> SYSTEM_MODES = java.util.EnumSet.allOf(ExtrasConfig.FPSDisplaySystemMode.class);
    //?} else {
    /*private static final java.util.Set<ExtrasConfig.FPSDisplaySystemMode> SYSTEM_MODES = java.util.EnumSet.of(ExtrasConfig.FPSDisplaySystemMode.OFF, ExtrasConfig.FPSDisplaySystemMode.RAM);
    *///?}

    private static ExtrasConfig.FPSDisplaySystemMode systemMode() {
        var mode = ExtrasConfig.fpsDisplaySystemMode.get();
        if (SYSTEM_MODES.contains(mode)) return mode;
        return mode.ram() ? ExtrasConfig.FPSDisplaySystemMode.RAM : ExtrasConfig.FPSDisplaySystemMode.OFF;
    }

    public static void register() {
        SodiumOptions.register(SodiumExtras.MOD_ID, options -> options
            .setName("Extras")   // in Sodium's menu "Sodium" would be said twice
            .setNonTintedIcon(id("icon.png"))
            .setColorTheme(0x97E060)   // the green of the mod's logo
            .addPage(options.createOptionPage(id("general"))
                .setName(text("general.page"))
                .addOptionGroup(options.createOptionGroup(id("screen"))
                    .addOption(options.createEnumOption(id("fullscreen"), ExtrasConfig.FullScreenMode.class)
                        .setName(text("screen.title"))
                        .setTooltip(text("screen.desc"))
                        .setElementNameProvider(mode -> switch (mode) {
                            case WINDOWED -> text("screen.windowed");
                            case BORDERLESS -> text("screen.borderless");
                            case FULLSCREEN -> Component.translatable("options.fullscreen");
                        })
                        .setDefaultValue(ExtrasConfig.FullScreenMode.WINDOWED)
                        .setBinding(Fullscreen::set, Fullscreen::current))
                    .addOption(enumOption(options, "f11", "others.borderless.attachmode", ExtrasConfig.AttachMode.class, ExtrasConfig.borderlessAttachModeF11,
                        mode -> text("common." + mode.name().toLowerCase(Locale.ROOT)))))
                .addOptionGroup(options.createOptionGroup(id("fps"))
                    .addOption(enumOption(options, "fps_display", "displayfps", ExtrasConfig.FPSDisplayMode.class, ExtrasConfig.fpsDisplayMode,
                        mode -> text("common." + mode.name().toLowerCase(Locale.ROOT))).setImpact(OptionImpact.LOW))
                    .addOption(enumOption(options, "fps_system", "displayfps.system", ExtrasConfig.FPSDisplaySystemMode.class, ExtrasConfig.fpsDisplaySystemMode,
                        mode -> switch (mode) {
                            case OFF -> text("common.off");
                            case ON -> text("common.on");
                            case GPU -> text("displayfps.system.gpu");
                            case RAM -> text("displayfps.system.ram");
                        }).setAllowedValues(SYSTEM_MODES).setBinding(ExtrasConfig.fpsDisplaySystemMode::set, OptionsPage::systemMode))
                    .addOption(enumOption(options, "fps_gravity", "displayfps.gravity", ExtrasConfig.FPSDisplayGravity.class, ExtrasConfig.fpsDisplayGravity,
                        gravity -> text("displayfps.gravity." + gravity.name().toLowerCase(Locale.ROOT))))
                    .addOption(intOption(options, "fps_margin", "displayfps.margin", ExtrasConfig.fpsDisplayMargin, 0, 48, 1, value -> Component.literal(value + "px")))
                    .addOption(toggle(options, "fps_shadow", "displayfps.shadow", ExtrasConfig.fpsDisplayShadow))))
            .addPage(options.createOptionPage(id("quality"))
                .setName(text("quality.page"))
                .addOptionGroup(options.createOptionGroup(id("world"))
                    .addOption(toggle(options, "fog", "fog", ExtrasConfig.fog).setImpact(OptionImpact.LOW))
                    .addOption(intOption(options, "cloud_height", "clouds.height", ExtrasConfig.cloudsHeight, 64, 364, 4, BLOCKS)))
                .addOptionGroup(options.createOptionGroup(id("text"))
                    .addOption(toggle(options, "font_shadows", "fontshadow", ExtrasConfig.fontShadows).setImpact(OptionImpact.VARIES))
                    .addOption(toggle(options, "fast_language_reload", "others.languagescreen.fastreload", ExtrasConfig.fastLanguageReload))))
            .addPage(options.createOptionPage(id("darkness"))
                .setName(text("darkness.page"))
                .addOptionGroup(options.createOptionGroup(id("mode"))
                    .addOption(enumOption(options, "darkness_mode", "darkness.mode", ExtrasConfig.DarknessMode.class, ExtrasConfig.darknessMode,
                        mode -> switch (mode) {
                            case PITCH_BLACK -> text("darkness.mode.pitchblack");
                            case TOTAL_DARKNESS -> text("darkness.mode.reallydark");
                            case DARK -> text("darkness.mode.dark");
                            case DIM -> text("darkness.mode.dim");
                            case OFF -> Component.translatable("options.off");
                        }))
                    .addOption(toggle(options, "darkness_no_skylight", "darkness.noskylight", ExtrasConfig.darknessOnNoSkyLight)))
                .addOptionGroup(options.createOptionGroup(id("dimensions"))
                    .addOption(toggle(options, "darkness_others", "darkness.others", ExtrasConfig.darknessByDefault))
                    .addOption(toggle(options, "darkness_overworld", "darkness.overworld", ExtrasConfig.darknessOnOverworld)))
                .addOptionGroup(options.createOptionGroup(id("nether"))
                    .addOption(toggle(options, "darkness_nether", "darkness.nether", ExtrasConfig.darknessOnNether))
                    .addOption(percent(options, "darkness_nether_fog", "darkness.nether.brightness", ExtrasConfig.darknessNetherFogBright)))
                .addOptionGroup(options.createOptionGroup(id("end"))
                    .addOption(toggle(options, "darkness_end", "darkness.end", ExtrasConfig.darknessOnEnd))
                    .addOption(percent(options, "darkness_end_fog", "darkness.end.brightness", ExtrasConfig.darknessEndFogBright)))
                .addOptionGroup(options.createOptionGroup(id("moon"))
                    .addOption(toggle(options, "darkness_block_light_only", "darkness.blocklightonly", ExtrasConfig.darknessBlockLightOnly))
                    .addOption(toggle(options, "darkness_moon_phase", "darkness.moonphase", ExtrasConfig.darknessAffectedByMoonPhase))
                    .addOption(percent(options, "darkness_new_moon", "darkness.moonphase.fresh", ExtrasConfig.darknessNewMoonBright))
                    .addOption(percent(options, "darkness_full_moon", "darkness.moonphase.full", ExtrasConfig.darknessFullMoonBright))))
            .addPage(options.createOptionPage(id("culling"))
                .setName(text("culling.page"))
                .addOptionGroup(options.createOptionGroup(id("entities"))
                    .addOption(toggle(options, "entity_culling", "culling.entity", ExtrasConfig.entityDistanceCulling).setImpact(OptionImpact.HIGH))
                    .addOption(squared(options, "entity_distance", "culling.entity.distance.horizontal", ExtrasConfig.entityCullingDistanceX, 16, 192, 8))
                    .addOption(intOption(options, "entity_distance_vertical", "culling.entity.distance.vertical", ExtrasConfig.entityCullingDistanceY, 16, 64, 4, BLOCKS)))
                .addOptionGroup(options.createOptionGroup(id("block_entities"))
                    .addOption(toggle(options, "block_entity_culling", "culling.tiles", ExtrasConfig.tileEntityDistanceCulling).setImpact(OptionImpact.HIGH))
                    .addOption(squared(options, "block_entity_distance", "culling.tile.distance.horizontal", ExtrasConfig.tileEntityCullingDistanceX, 16, 256, 8))
                    .addOption(intOption(options, "block_entity_distance_vertical", "culling.tile.distance.vertical", ExtrasConfig.tileEntityCullingDistanceY, 16, 64, 4, BLOCKS)))));
    }

    private static toni.sodiumoptionsapi.api.options.BooleanOptionBuilder toggle(ModOptionsBuilder options, String path, String key, BoolValue value) {
        return options.createBooleanOption(id(path))
            .setName(text(key + ".title"))
            .setTooltip(text(key + ".desc"))
            .setDefaultValue(value.getDefault())
            .setBinding(value::set, value::get)
            .setStorageHandler(ExtrasConfig::save);
    }

    private static <E extends Enum<E>> toni.sodiumoptionsapi.api.options.EnumOptionBuilder<E> enumOption(ModOptionsBuilder options, String path, String key, Class<E> type,
            EnumValue<E> value, java.util.function.Function<E, Component> names) {
        return options.createEnumOption(id(path), type)
            .setName(text(key + ".title"))
            .setTooltip(text(key + ".desc"))
            .setElementNameProvider(names)
            .setDefaultValue(value.getDefault())
            .setBinding(value::set, value::get)
            .setStorageHandler(ExtrasConfig::save);
    }

    private static int snap(int value, int min, int max, int step) {
        int clamped = Math.max(min, Math.min(max, value));
        return min + Math.round((clamped - min) / (float) step) * step;
    }

    private static OptionBuilder<?> intOption(ModOptionsBuilder options, String path, String key, IntValue value, int min, int max, int step, IntFunction<Component> formatter) {
        return options.createIntegerOption(id(path))
            .setName(text(key + ".title"))
            .setTooltip(text(key + ".desc"))
            .setRange(min, max, step)
            .setValueFormatter(formatter)
            .setDefaultValue(snap(value.getDefault(), min, max, step))
            .setBinding(value::set, () -> snap(value.get(), min, max, step))
            .setStorageHandler(ExtrasConfig::save);
    }

    /** A distance shown in blocks and stored squared, as the config file always had it. */
    private static OptionBuilder<?> squared(ModOptionsBuilder options, String path, String key, IntValue value, int min, int max, int step) {
        return options.createIntegerOption(id(path))
            .setName(text(key + ".title"))
            .setTooltip(text(key + ".desc"))
            .setRange(min, max, step)
            .setValueFormatter(BLOCKS)
            .setImpact(OptionImpact.HIGH)
            .setDefaultValue(snap((int) Math.round(Math.sqrt(value.getDefault())), min, max, step))
            .setBinding(blocks -> value.set(blocks * blocks), () -> snap((int) Math.round(Math.sqrt(value.get())), min, max, step))
            .setStorageHandler(ExtrasConfig::save);
    }

    private static OptionBuilder<?> percent(ModOptionsBuilder options, String path, String key, DoubleValue value) {
        return options.createIntegerOption(id(path))
            .setName(text(key + ".title"))
            .setTooltip(text(key + ".desc"))
            .setRange(0, 100, 1)
            .setValueFormatter(PERCENT)
            .setDefaultValue((int) Math.round(value.getDefault() * 100))
            .setBinding(percent -> value.set(percent / 100d), () -> (int) Math.round(value.get() * 100))
            .setStorageHandler(ExtrasConfig::save);
    }
}
