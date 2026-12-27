package industries.angelic.angellib;

import java.io.File;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

public class Config {

    private static Configuration config;

    public static class Categories {

        public static final String debug = "debug";
        public static final String general = "general";
        public static final String miscTweaks = "misc-tweaks";
        public static final String catalogueVintage = miscTweaks + ".catalogue-vintage";
    }

    public enum CatalogueSortOrder {
        ALPHABETICALLY,
        ALPHABETICALLY_REVERSED,
        FAVOURITES_FIRST
    }

    public static final int DEFAULT_SODIUM_GUI_ACCENT_COLOR = 0xFF94E4D3;
    public static final String DEFAULT_SODIUM_GUI_ACCENT_COLOR_VALUE = "#94E4D3";
    private static final String[] CATALOGUE_SORT_ORDER_VALUES = { CatalogueSortOrder.ALPHABETICALLY.name(),
        CatalogueSortOrder.ALPHABETICALLY_REVERSED.name(), CatalogueSortOrder.FAVOURITES_FIRST.name() };

    public static boolean debugMode;
    public static boolean logOpenedGuis = false;
    public static boolean printPotions = false;
    public static boolean printMobs = false;
    public static boolean printDimensions = false;
    public static boolean printBiomes = false;

    public static String[] passiveMobsWhichCanInflictDamage = {};
    public static int maxGifFrameCount = 1000;
    public static int gifSizeCap = 2;

    public static boolean enableFishingLootTable = false;

    public static boolean disableEnderCoreInfoButton = true;
    public static boolean milkyPanorama = true;
    public static boolean fixExtendedPotionIds = true;
    public static boolean terminalDepLoaderProgress = true;
    public static boolean fixEtFuturumBoatRendering = false;
    public static boolean fixEntityDismembermentEmptyParts = true;
    public static boolean salutationChatHooks = true;
    public static boolean persistCataloguePreferences = true;
    public static CatalogueSortOrder catalogueSortOrder = CatalogueSortOrder.FAVOURITES_FIRST;
    public static boolean catalogueConfigsOnly = false;
    public static boolean catalogueFavouritesOnly = false;
    public static boolean catalogueHideLibraries = true;
    public static boolean catalogueHideChildMods = true;

    public static String publicBaseUrl = "";
    public static String serverIconDirectory = "";

    public static int sodiumGuiAccentColor = DEFAULT_SODIUM_GUI_ACCENT_COLOR;

    public static void loadConfig(File configFile) {
        File parent = configFile.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            AngelLib.LOG.warn("Failed to create config directory {}", parent);
        }
        config = new Configuration(configFile);

        try {
            AngelLib.debug("Loading config");
            config.load();
            config.getCategory(Categories.general)
                .remove("useNativeGifReader");
            migrateProperty(
                Categories.miscTweaks,
                "rememberCatalogueSorting",
                Categories.catalogueVintage,
                "persistPreferences");
            migrateProperty(Categories.miscTweaks, "catalogueSortOrder", Categories.catalogueVintage, "sortOrder");
            repairBooleanProperty(Categories.catalogueVintage, "persistPreferences", true);

            // Debug
            debugMode = config.getBoolean("debugMode", Categories.debug, debugMode, "Enable debug mode.");
            logOpenedGuis = config.getBoolean(
                "logOpenedGuis",
                Categories.debug,
                logOpenedGuis,
                "If set to true, log every GUI opened through Minecraft.displayGuiScreen.");

            Property printPotionsProperty = config.get(
                Categories.debug,
                "printPotions",
                printPotions,
                "If set to true, print a list of potions in the logs on game post init.");
            printPotions = printPotionsProperty.getBoolean();

            Property printMobsProperty = config.get(
                Categories.debug,
                "printMobs",
                printMobs,
                "If set to true, print a list of mob names on game post init.");
            printMobs = printMobsProperty.getBoolean();

            Property printDimensionsProperty = config.get(
                Categories.debug,
                "printDimensions",
                printDimensions,
                "If set to true, print a list of dimension names on game post init.");
            printDimensions = printDimensionsProperty.getBoolean();

            Property printBiomesProperty = config.get(
                Categories.debug,
                "printBiomes",
                printBiomes,
                "If set to true, print a list of biome names on game post init.");
            printBiomes = printBiomesProperty.getBoolean();

            // General
            Property passiveMobsWhichCanInflictDamageProperty = config.get(
                Categories.general,
                "passiveMobsWhichCanInflictDamage",
                passiveMobsWhichCanInflictDamage,
                "List of passive mobs that should be able to inflict damage.");
            passiveMobsWhichCanInflictDamage = passiveMobsWhichCanInflictDamageProperty.getStringList();

            maxGifFrameCount = config.getInt(
                "maxGifFrameCount",
                Categories.general,
                maxGifFrameCount,
                1,
                9999,
                "Maximum frames a gif is allowed to have.");
            gifSizeCap = config.getInt(
                "gifSizeCap",
                Categories.general,
                gifSizeCap,
                1,
                10,
                "Gif size cap in megabytes after being stitched into a png spritesheet.");

            enableFishingLootTable = config.getBoolean(
                "enableFishingLootTable",
                Categories.general,
                enableFishingLootTable,
                "Enable fishing loot table override.");

            serverIconDirectory = normalizeOptionalPath(
                config.getString(
                    "serverIconDirectory",
                    Categories.general,
                    serverIconDirectory,
                    "Directory to search for server icons. Leave empty to use the default server root. "
                        + "Relative paths are resolved from the server root; absolute paths are used directly."));

            // HTTP
            publicBaseUrl = normalizePublicBaseUrl(
                config.getString(
                    "publicBaseUrl",
                    Categories.general,
                    publicBaseUrl,
                    "Public base URL of this server (e.g. myserver.example.com:25565 or https://myserver.example.com). This is the public base only; mods should append their own relative route paths."));

            Property sodiumGuiAccentColorProperty = config.get(
                Categories.general,
                "sodiumGuiAccentColor",
                DEFAULT_SODIUM_GUI_ACCENT_COLOR_VALUE,
                "Default sodiumgui accent color used when callers do not provide their own. "
                    + "Accepts #RRGGBB, #AARRGGBB, 0xRRGGBB, or 0xAARRGGBB.");
            sodiumGuiAccentColor = parseColorProperty(
                sodiumGuiAccentColorProperty,
                DEFAULT_SODIUM_GUI_ACCENT_COLOR,
                DEFAULT_SODIUM_GUI_ACCENT_COLOR_VALUE);

            // Misc tweaks
            disableEnderCoreInfoButton = config.getBoolean(
                "disableEnderCoreInfoButton",
                Categories.miscTweaks,
                disableEnderCoreInfoButton,
                "Disable the EnderCore information button in the modlist screen.");

            milkyPanorama = config.getBoolean(
                "milkyPanorama",
                Categories.miscTweaks,
                milkyPanorama,
                "Apply the vanilla title screen's milky gradient to panorama backgrounds.");

            fixExtendedPotionIds = config
                .get(
                    Categories.miscTweaks,
                    "fixExtendedPotionIds",
                    true,
                    "Keep potion IDs above 255 in effect packets with EndlessIDs and Ars Magica 2. "
                        + "Disable to skip the startup check and its warning. Requires a restart.")
                .setRequiresMcRestart(true)
                .getBoolean();

            terminalDepLoaderProgress = config.getBoolean(
                "terminalDepLoaderProgress",
                Categories.miscTweaks,
                terminalDepLoaderProgress,
                "Show FalsePattern DepLoader download progress in the terminal instead of a graphical window. "
                    + "This takes effect on the next launch.");

            Property fixEtFuturumBoatRenderingProperty = config.get(
                Categories.miscTweaks,
                "fixEtFuturumBoatRendering",
                false,
                "Fix Et Futurum Requiem boats appearing filled in or flat with Angelica's entity batching. "
                    + "Disables batching only for EFR boat and chest boat renderers, preserving their invisible water mask. "
                    + "Requires a restart.");
            fixEtFuturumBoatRenderingProperty.setRequiresMcRestart(true);
            fixEtFuturumBoatRendering = fixEtFuturumBoatRenderingProperty.getBoolean();

            fixEntityDismembermentEmptyParts = config.getBoolean(
                "fixEntityDismembermentEmptyParts",
                Categories.miscTweaks,
                true,
                "Prevent Entity Dismemberment crashes on empty model parts, such as SmartMoving/SmartRender's "
                    + "player joints. Skip empty parts while keeping their non-empty descendants.");

            salutationChatHooks = config.getBoolean(
                "salutationChatHooks",
                Categories.miscTweaks,
                true,
                "Run other mods' chat key handling, such as Minemoticon's emoji suggestions, in Salutation's chat screens.");

            loadCataloguePreferences();

            AngelLib.varInstanceCommon.buildPassiveMobList();
        } catch (Exception e) {
            AngelLib.LOG.error("Error loading config: ", e);
        } finally {
            config.save();
        }
    }

    public static Configuration getRawConfig() {
        return config;
    }

    public static void refreshCataloguePreferences() {
        if (config != null) {
            loadCataloguePreferences();
        }
    }

    public static void saveCataloguePreferences(CatalogueSortOrder sortOrder, boolean configsOnly,
        boolean favouritesOnly, boolean hideLibraries, boolean hideChildMods) {
        CatalogueSortOrder normalizedSortOrder = sortOrder == null ? CatalogueSortOrder.FAVOURITES_FIRST : sortOrder;
        boolean changed = normalizedSortOrder != catalogueSortOrder || configsOnly != catalogueConfigsOnly
            || favouritesOnly != catalogueFavouritesOnly
            || hideLibraries != catalogueHideLibraries
            || hideChildMods != catalogueHideChildMods;
        if (!changed) {
            return;
        }

        catalogueSortOrder = normalizedSortOrder;
        catalogueConfigsOnly = configsOnly;
        catalogueFavouritesOnly = favouritesOnly;
        catalogueHideLibraries = hideLibraries;
        catalogueHideChildMods = hideChildMods;
        if (config != null) {
            config
                .get(
                    Categories.catalogueVintage,
                    "sortOrder",
                    CatalogueSortOrder.FAVOURITES_FIRST.name(),
                    "Sort order used by Catalogue Vintage.",
                    CATALOGUE_SORT_ORDER_VALUES)
                .set(catalogueSortOrder.name());
            config
                .get(
                    Categories.catalogueVintage,
                    "configsOnly",
                    false,
                    "Show only mods with configuration screens in Catalogue Vintage.")
                .set(catalogueConfigsOnly);
            config
                .get(
                    Categories.catalogueVintage,
                    "favouritesOnly",
                    false,
                    "Show only favourited mods in Catalogue Vintage.")
                .set(catalogueFavouritesOnly);
            config.get(Categories.catalogueVintage, "hideLibraries", true, "Hide library mods in Catalogue Vintage.")
                .set(catalogueHideLibraries);
            config.get(Categories.catalogueVintage, "hideChildMods", true, "Hide child mods in Catalogue Vintage.")
                .set(catalogueHideChildMods);
            config.save();
        }
    }

    /**
     * Normalizes a public-facing base URL used by sibling mods.
     * Missing schemes default to plain HTTP because this is commonly the
     * Minecraft server port rather than a TLS terminator.
     */
    public static String normalizePublicBaseUrl(String rawBaseUrl) {
        String value = rawBaseUrl == null ? "" : rawBaseUrl.trim();
        while (value.endsWith("/") && !value.isEmpty()) {
            value = value.substring(0, value.length() - 1);
        }
        if (value.isEmpty()) {
            return "";
        }
        if (!looksLikeAbsoluteUrl(value)) {
            value = "http://" + value;
        }
        return value;
    }

    /**
     * Builds a public-facing URL by appending a relative route path to the
     * configured public base URL.
     *
     * @return the absolute public URL, or null if publicBaseUrl is unset
     */
    public static String buildPublicUrl(String relativePath) {
        String base = normalizePublicBaseUrl(publicBaseUrl);
        if (base.isEmpty()) {
            return null;
        }

        String normalizedPath = normalizeRelativePath(relativePath);
        return normalizedPath.isEmpty() ? base : base + "/" + normalizedPath;
    }

    private static String normalizeRelativePath(String rawPath) {
        String path = rawPath == null ? "" : rawPath.trim();
        while (path.startsWith("./")) {
            path = path.substring(2);
        }
        while (path.startsWith("/")) {
            path = path.substring(1);
        }
        while (path.endsWith("/") && !path.isEmpty()) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    private static String normalizeOptionalPath(String rawPath) {
        return rawPath == null ? "" : rawPath.trim();
    }

    private static CatalogueSortOrder parseCatalogueSortOrder(String rawSortOrder) {
        String sortOrder = rawSortOrder == null ? "" : rawSortOrder.trim();
        for (CatalogueSortOrder value : CatalogueSortOrder.values()) {
            if (value.name()
                .equalsIgnoreCase(sortOrder)) {
                return value;
            }
        }
        return CatalogueSortOrder.FAVOURITES_FIRST;
    }

    private static void loadCataloguePreferences() {
        persistCataloguePreferences = config.getBoolean(
            "persistPreferences",
            Categories.catalogueVintage,
            true,
            "Synchronize Catalogue Vintage's sorting and filtering preferences with AngelLib.");

        Property catalogueSortOrderProperty = config.get(
            Categories.catalogueVintage,
            "sortOrder",
            CatalogueSortOrder.FAVOURITES_FIRST.name(),
            "Sort order used by Catalogue Vintage.",
            CATALOGUE_SORT_ORDER_VALUES);
        catalogueSortOrder = parseCatalogueSortOrder(catalogueSortOrderProperty.getString());
        catalogueSortOrderProperty.set(catalogueSortOrder.name());

        catalogueConfigsOnly = config.getBoolean(
            "configsOnly",
            Categories.catalogueVintage,
            false,
            "Show only mods with configuration screens in Catalogue Vintage.");
        catalogueFavouritesOnly = config.getBoolean(
            "favouritesOnly",
            Categories.catalogueVintage,
            false,
            "Show only favourited mods in Catalogue Vintage.");
        catalogueHideLibraries = config
            .getBoolean("hideLibraries", Categories.catalogueVintage, true, "Hide library mods in Catalogue Vintage.");
        catalogueHideChildMods = config
            .getBoolean("hideChildMods", Categories.catalogueVintage, true, "Hide child mods in Catalogue Vintage.");
    }

    private static void migrateProperty(String oldCategory, String oldName, String newCategory, String newName) {
        if (!config.hasKey(oldCategory, oldName)) {
            return;
        }
        if (!config.hasKey(newCategory, newName)) {
            Property property = config.getCategory(oldCategory)
                .remove(oldName);
            property.setName(newName);
            config.getCategory(newCategory)
                .put(newName, property);
            return;
        }
        config.getCategory(oldCategory)
            .remove(oldName);
    }

    private static void repairBooleanProperty(String category, String name, boolean defaultValue) {
        if (!config.hasKey(category, name)) {
            return;
        }
        Property property = config.getCategory(category)
            .get(name);
        if (property.getType() == Property.Type.BOOLEAN) {
            return;
        }

        boolean value = property.getBoolean(defaultValue);
        config.getCategory(category)
            .remove(name);
        config.get(category, name, value);
    }

    private static int parseColorProperty(Property property, int fallbackColor, String fallbackValue) {
        String value = property.getString();
        try {
            return parseColor(value);
        } catch (IllegalArgumentException e) {
            AngelLib.LOG.warn("Invalid color config value '{}'; using {}.", value, fallbackValue);
            property.set(fallbackValue);
            return fallbackColor;
        }
    }

    private static int parseColor(String rawColor) {
        String value = rawColor == null ? "" : rawColor.trim();
        if (value.startsWith("#")) {
            value = value.substring(1);
        } else if (value.startsWith("0x") || value.startsWith("0X")) {
            value = value.substring(2);
        }

        if (value.length() != 6 && value.length() != 8) {
            throw new IllegalArgumentException("Expected 6 or 8 hex digits");
        }

        try {
            long parsed = Long.parseLong(value, 16);
            if (value.length() == 6) {
                parsed |= 0xFF000000L;
            }
            return (int) parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Expected a hex color", e);
        }
    }

    private static boolean looksLikeAbsoluteUrl(String value) {
        return value != null && value.contains("://");
    }
}
