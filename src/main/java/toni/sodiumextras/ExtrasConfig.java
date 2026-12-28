package toni.sodiumextras;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import toni.sodiumextras.platform.Platform;

/**
 * The settings, kept in config/sodiumextras-client.toml. The file has the tables and keys the 1.x releases wrote
 * through the Forge config system ([embeddiumextras.general] and so on), so settings carry over, but it is read and
 * written here: no config library is needed on any loader. No Minecraft class in this file.
 */
public final class ExtrasConfig {
    public static final String FILE_NAME = "sodiumextras-client.toml";
    private static final String ROOT = "embeddiumextras";
    private static final List<Value<?>> VALUES = new ArrayList<>();
    /** Counts changes: caches made from settings (the culling whitelists) compare it. */
    public static volatile int revision;

    // general
    public static final EnumValue<FullScreenMode> fullScreen = new EnumValue<>("general", "fullscreen", FullScreenMode.WINDOWED,
        "Set Fullscreen mode", "Borderless let you change between screens more faster and move your mouse across monitors");
    public static final EnumValue<FPSDisplayMode> fpsDisplayMode = new EnumValue<>("general", "fpsDisplay", FPSDisplayMode.ADVANCED,
        "Configure FPS Display mode", "Complete mode gives you min FPS count and average count");
    public static final EnumValue<FPSDisplayGravity> fpsDisplayGravity = new EnumValue<>("general", "fpsDisplayGravity", FPSDisplayGravity.LEFT,
        "Configure FPS Display gravity", "Places counter on specified corner of your screen");
    public static final EnumValue<FPSDisplaySystemMode> fpsDisplaySystemMode = new EnumValue<>("general", "fpsDisplaySystem", FPSDisplaySystemMode.OFF,
        "Shows GPU and memory usage onto FPS display");
    public static final IntValue fpsDisplayMargin = new IntValue("general", "fpsDisplayMargin", 12, 0, 48,
        "Configure FPS Display margin", "Give some space between corner and text");
    public static final BoolValue fpsDisplayShadow = new BoolValue("general", "fpsDisplayShadow", false,
        "Toggle FPS Display shadow", "In case sometimes you can't see the text");

    // quality
    public static final BoolValue fog = new BoolValue("quality", "fog", true,
        "Toggle fog feature", "Fog was a vanilla feature, toggling off may increases performance");
    /** The game's own cloud height: 128 before 1.17. */
    //? if >=1.17 {
    public static final int VANILLA_CLOUDS = 192;
    //?} else {
    /*public static final int VANILLA_CLOUDS = 128;
    *///?}
    public static final IntValue cloudsHeight = new IntValue("quality", "cloudsHeight", VANILLA_CLOUDS, 0, 512,
        "Raise clouds", "Modify clouds height perfect for a adaptative world experience");

    // quality: true darkness
    public static final EnumValue<DarknessMode> darknessMode = new EnumValue<>("quality.darkness", "mode", DarknessMode.OFF,
        "Configure Darkness Mode", "Each config changes what is considered 'true darkness'");
    public static final BoolValue darknessOnOverworld = new BoolValue("quality.darkness", "enableOnOverworld", true,
        "Toggle Darkness on Overworld dimension");
    public static final BoolValue darknessOnNether = new BoolValue("quality.darkness", "enableOnNether", false,
        "Toggle Darkness on Nether dimension");
    public static final DoubleValue darknessNetherFogBright = new DoubleValue("quality.darkness", "netherFogBright", 0.5, 0, 1,
        "Configure fog brightness on nether when darkness is enabled");
    public static final BoolValue darknessOnEnd = new BoolValue("quality.darkness", "enableOnEnd", false,
        "Toggle Darkness on End dimension");
    public static final DoubleValue darknessEndFogBright = new DoubleValue("quality.darkness", "endFogBright", 0.5, 0, 1,
        "Configure fog brightness on the End when darkness is enabled");
    public static final BoolValue darknessByDefault = new BoolValue("quality.darkness", "valueByDefault", false,
        "Toggle Darkness default mode for modded dimensions");
    public static final ListValue darknessDimensionWhiteList = new ListValue("quality.darkness", "dimensionWhitelist", List.of(), s -> s.contains(":"),
        "List of all dimensions to use True Darkness", "This option overrides 'valueByDefault' state");
    public static final BoolValue darknessOnNoSkyLight = new BoolValue("quality.darkness", "enableOnNoSkyLight", false,
        "Toggle darkness when dimension has no SkyLight");
    public static final BoolValue darknessBlockLightOnly = new BoolValue("quality.darkness", "enableBlockLightOnly", false,
        "Disables all bright sources of darkness like moon or fog", "Only affects darkness effect");
    public static final BoolValue darknessAffectedByMoonPhase = new BoolValue("quality.darkness", "affectedByMoonPhase", true,
        "Toggles if moon phases affects darkness in the overworld");
    public static final DoubleValue darknessFullMoonBright = new DoubleValue("quality.darkness", "fullMoonBright", 0.25, 0, 1,
        "Configure max moon brightness level with darkness");
    public static final DoubleValue darknessNewMoonBright = new DoubleValue("quality.darkness", "newMoonBright", 0, 0, 1,
        "Configure min moon brightness level with darkness");

    // performance
    public static final BoolValue fontShadows = new BoolValue("performance", "fontShadows", true,
        "Toggles Minecraft Fonts shadows", "Depending of the case may increase performance", "Gives a flat style text");
    public static final BoolValue tileEntityDistanceCulling = new BoolValue("performance.distanceCulling.tileEntities", "enable", true,
        "Toggles distance culling for Block Entities", "Maybe you use another mod for that :(");
    public static final IntValue tileEntityCullingDistanceX = new IntValue("performance.distanceCulling.tileEntities", "cullingMaxDistanceX", 4096, 0, Integer.MAX_VALUE,
        "Configure horizontal max distance before cull Block entities", "Value is squared, default was 64^2 (or 64x64)");
    public static final IntValue tileEntityCullingDistanceY = new IntValue("performance.distanceCulling.tileEntities", "cullingMaxDistanceY", 32, 0, 512,
        "Configure vertical max distance before cull Block entities", "Value is raw");
    public static final ListValue tileEntityWhitelist = new ListValue("performance.distanceCulling.tileEntities", "whitelist", List.of("waterframes:*"), s -> s.contains(":"),
        "List of all Block Entities to be ignored by distance culling", "Uses ResourceLocation to identify it",
        "Example 1: \"minecraft:chest\" - Ignores chests only", "Example 2: \"ae2:*\" - ignores all Block entities from Applied Energetics 2");
    public static final BoolValue entityDistanceCulling = new BoolValue("performance.distanceCulling.entities", "enable", true,
        "Toggles distance culling for entities", "Maybe you use another mod for that :(");
    public static final IntValue entityCullingDistanceX = new IntValue("performance.distanceCulling.entities", "cullingMaxDistanceX", 4096, 0, Integer.MAX_VALUE,
        "Configure horizontal max distance before cull entities", "Value is squared, default was 64^2 (or 64x64)");
    public static final IntValue entityCullingDistanceY = new IntValue("performance.distanceCulling.entities", "cullingMaxDistanceY", 32, 0, 512,
        "Configure vertical max distance before cull entities", "Value is raw");
    public static final ListValue entityWhitelist = new ListValue("performance.distanceCulling.entities", "whitelist",
        List.of("minecraft:ghast", "minecraft:ender_dragon", "iceandfire:*", "create:*"), s -> s.contains(":"),
        "List of all Entities to be ignored by distance culling", "Uses ResourceLocation to identify it",
        "Example 1: \"minecraft:bat\" - Ignores bats only", "Example 2: \"alexsmobs:*\" - ignores all entities for alexmobs mod");

    // others
    public static final EnumValue<AttachMode> borderlessAttachModeF11 = new EnumValue<>("others", "borderlessAttachModeOnF11", AttachMode.OFF,
        "Configure if borderless fullscreen option should be attached to F11 or replace vanilla fullscreen");
    public static final BoolValue fastLanguageReload = new BoolValue("others", "fastLanguageReload", true,
        "Toggles fast language reload", "Only the language is loaded again instead of every resource");

    private ExtrasConfig() {
    }

    public enum AttachMode { ATTACH, REPLACE, OFF }

    public enum FPSDisplayMode {
        OFF, SIMPLE, ADVANCED;

        public boolean off() {
            return this == OFF;
        }
    }

    public enum FPSDisplayGravity { LEFT, CENTER, RIGHT }

    public enum FPSDisplaySystemMode {
        OFF, ON, GPU, RAM;

        public boolean ram() {
            return this == RAM || this == ON;
        }

        public boolean gpu() {
            return this == GPU || this == ON;
        }

        public boolean off() {
            return this == OFF;
        }
    }

    public enum DarknessMode {
        PITCH_BLACK(0f),
        TOTAL_DARKNESS(0.04f),
        DARK(0.08f),
        DIM(0.12f),
        OFF(-1);

        public final float value;

        DarknessMode(float value) {
            this.value = value;
        }
    }

    public enum FullScreenMode {
        WINDOWED, BORDERLESS, FULLSCREEN;

        /** F11 with "attach": windowed, borderless, fullscreen, windowed... */
        public static FullScreenMode nextOf(FullScreenMode current) {
            return switch (current) {
                case WINDOWED -> BORDERLESS;
                case BORDERLESS -> FULLSCREEN;
                case FULLSCREEN -> WINDOWED;
            };
        }

        /** F11 with "replace": windowed and borderless. */
        public static FullScreenMode nextBorderless(FullScreenMode current) {
            return current == WINDOWED ? BORDERLESS : WINDOWED;
        }

        /** F11 as in vanilla: windowed and fullscreen. */
        public static FullScreenMode nextFullscreen(FullScreenMode current) {
            return current == WINDOWED ? FULLSCREEN : WINDOWED;
        }
    }

    // ---- values ----

    public abstract static class Value<T> {
        final String table;
        final String key;
        final String[] comment;
        final T defaultValue;
        volatile T value;

        Value(String table, String key, T defaultValue, String... comment) {
            this.table = table;
            this.key = key;
            this.defaultValue = defaultValue;
            this.value = defaultValue;
            this.comment = comment;
            VALUES.add(this);
        }

        public T get() {
            return value;
        }

        public void set(T value) {
            this.value = value;
            revision++;
        }

        public T getDefault() {
            return defaultValue;
        }

        /** "general.fpsDisplay": the name the playtest checks use. */
        public String path() {
            return table + "." + key;
        }

        /** Takes the value from the file's text; leaves the current value when the text is not valid. */
        abstract void parse(String text);

        abstract String write();

        String note() {
            return null;
        }
    }

    public static final class BoolValue extends Value<Boolean> {
        BoolValue(String table, String key, boolean defaultValue, String... comment) {
            super(table, key, defaultValue, comment);
        }

        @Override
        void parse(String text) {
            if (text.equalsIgnoreCase("true")) value = true;
            else if (text.equalsIgnoreCase("false")) value = false;
        }

        @Override
        String write() {
            return String.valueOf(value);
        }
    }

    public static final class IntValue extends Value<Integer> {
        final int min;
        final int max;

        IntValue(String table, String key, int defaultValue, int min, int max, String... comment) {
            super(table, key, defaultValue, comment);
            this.min = min;
            this.max = max;
        }

        @Override
        void parse(String text) {
            try {
                int parsed = (int) Double.parseDouble(text.replace("_", ""));
                if (parsed >= min && parsed <= max) value = parsed;
            } catch (NumberFormatException ignored) {
            }
        }

        @Override
        String write() {
            return String.valueOf(value);
        }

        @Override
        String note() {
            return "Range: " + (max == Integer.MAX_VALUE ? "> " + (min - 1) : min + " ~ " + max);
        }
    }

    public static final class DoubleValue extends Value<Double> {
        final double min;
        final double max;

        DoubleValue(String table, String key, double defaultValue, double min, double max, String... comment) {
            super(table, key, defaultValue, comment);
            this.min = min;
            this.max = max;
        }

        @Override
        void parse(String text) {
            try {
                double parsed = Double.parseDouble(text.replace("_", ""));
                if (parsed >= min && parsed <= max) value = parsed;
            } catch (NumberFormatException ignored) {
            }
        }

        @Override
        String write() {
            return String.valueOf(value);
        }

        @Override
        String note() {
            return "Range: " + min + " ~ " + max;
        }
    }

    public static final class EnumValue<E extends Enum<E>> extends Value<E> {
        EnumValue(String table, String key, E defaultValue, String... comment) {
            super(table, key, defaultValue, comment);
        }

        @Override
        void parse(String text) {
            for (E constant : defaultValue.getDeclaringClass().getEnumConstants()) {
                if (constant.name().equalsIgnoreCase(text)) value = constant;
            }
        }

        @Override
        String write() {
            return '"' + value.name() + '"';
        }

        @Override
        String note() {
            return "Allowed Values: " + Arrays.stream(defaultValue.getDeclaringClass().getEnumConstants()).map(Enum::name).collect(Collectors.joining(", "));
        }
    }

    public static final class ListValue extends Value<List<String>> {
        final Predicate<String> valid;

        ListValue(String table, String key, List<String> defaultValue, Predicate<String> valid, String... comment) {
            super(table, key, defaultValue, comment);
            this.valid = valid;
        }

        @Override
        void parse(String text) {
            text = text.trim();
            if (!text.startsWith("[") || !text.endsWith("]")) return;
            List<String> parsed = new ArrayList<>();
            for (String item : splitList(text.substring(1, text.length() - 1))) {
                String entry = unquote(item.trim());
                if (!entry.isEmpty() && valid.test(entry)) parsed.add(entry);
            }
            value = List.copyOf(parsed);
        }

        @Override
        String write() {
            return value.stream().map(s -> '"' + s.replace("\\", "\\\\").replace("\"", "\\\"") + '"').collect(Collectors.joining(", ", "[", "]"));
        }
    }

    // ---- file ----

    private static Path file() {
        return Platform.get().configDir().resolve(FILE_NAME);
    }

    /** Reads the file if there is one, then writes it (so new settings and comments show up). */
    public static void load() {
        Path file = file();
        if (Files.isRegularFile(file)) {
            try {
                read(Files.readAllLines(file, StandardCharsets.UTF_8));
            } catch (IOException | RuntimeException e) {
                SodiumExtras.LOG.warn("Could not read {}, using the defaults", file, e);
            }
        }
        revision++;
        save();
    }

    static void read(List<String> lines) {
        Map<String, Value<?>> byPath = new LinkedHashMap<>();
        for (Value<?> value : VALUES) byPath.put(ROOT + "." + value.path(), value);
        String table = "";
        for (int i = 0; i < lines.size(); i++) {
            String line = stripComment(lines.get(i)).trim();
            if (line.isEmpty()) continue;
            if (line.startsWith("[") && line.endsWith("]") && !line.contains("=")) {
                table = line.substring(1, line.length() - 1).trim().replace("\"", "");
                continue;
            }
            int eq = line.indexOf('=');
            if (eq < 0) continue;
            String key = unquote(line.substring(0, eq).trim());
            StringBuilder text = new StringBuilder(line.substring(eq + 1).trim());
            // a list over several lines
            while (text.toString().startsWith("[") && !text.toString().endsWith("]") && i + 1 < lines.size()) {
                text.append(' ').append(stripComment(lines.get(++i)).trim());
            }
            Value<?> value = byPath.get(table.isEmpty() ? key : table + "." + key);
            if (value == null) continue;
            String raw = text.toString();
            value.parse(value instanceof ListValue ? raw : unquote(raw).toLowerCase(Locale.ROOT));
        }
    }

    public static synchronized void save() {
        try {
            Path file = file();
            Files.createDirectories(file.getParent());
            Files.writeString(file, write(), StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException e) {
            SodiumExtras.LOG.warn("Could not save {}", FILE_NAME, e);
        }
    }

    static String write() {
        Map<String, List<Value<?>>> tables = new LinkedHashMap<>();
        for (Value<?> value : VALUES) tables.computeIfAbsent(value.table, k -> new ArrayList<>()).add(value);
        StringBuilder out = new StringBuilder();
        for (var table : tables.entrySet()) {
            if (out.length() > 0) out.append('\n');
            out.append('[').append(ROOT).append('.').append(table.getKey()).append("]\n");
            for (Value<?> value : table.getValue()) {
                for (String line : value.comment) out.append("\t#").append(line).append('\n');
                if (value.note() != null) out.append("\t#").append(value.note()).append('\n');
                out.append('\t').append(value.key).append(" = ").append(value.write()).append('\n');
            }
        }
        return out.toString();
    }

    /** The setting with this path ("quality.fog"), for the playtest checks. */
    public static Value<?> find(String path) {
        for (Value<?> value : VALUES) {
            if (value.path().equalsIgnoreCase(path)) return value;
        }
        return null;
    }

    /** Sets a setting from text, like the file would ("quality.fog", "false"). */
    public static boolean setFromText(String path, String text) {
        Value<?> value = find(path);
        if (value == null) return false;
        value.parse(value instanceof ListValue ? text : text.toLowerCase(Locale.ROOT));
        revision++;
        return true;
    }

    public static String describe(Value<?> value) {
        return value.path() + "=" + (value instanceof ListValue ? value.write() : String.valueOf(value.get()));
    }

    private static String stripComment(String line) {
        boolean quoted = false;
        char quote = 0;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (quoted) {
                if (c == '\\' && quote == '"') i++;
                else if (c == quote) quoted = false;
            } else if (c == '"' || c == '\'') {
                quoted = true;
                quote = c;
            } else if (c == '#') {
                return line.substring(0, i);
            }
        }
        return line;
    }

    private static String unquote(String text) {
        if (text.length() >= 2 && ((text.startsWith("\"") && text.endsWith("\"")) || (text.startsWith("'") && text.endsWith("'")))) {
            String inner = text.substring(1, text.length() - 1);
            return text.startsWith("\"") ? inner.replace("\\\"", "\"").replace("\\\\", "\\") : inner;
        }
        return text;
    }

    private static List<String> splitList(String text) {
        List<String> items = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        char quote = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quoted) {
                current.append(c);
                if (c == '\\' && quote == '"' && i + 1 < text.length()) current.append(text.charAt(++i));
                else if (c == quote) quoted = false;
            } else if (c == '"' || c == '\'') {
                quoted = true;
                quote = c;
                current.append(c);
            } else if (c == ',') {
                items.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (!current.toString().trim().isEmpty()) items.add(current.toString());
        return items;
    }
}
