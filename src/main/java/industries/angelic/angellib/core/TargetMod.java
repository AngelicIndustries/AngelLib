package industries.angelic.angellib.core;

import com.gtnewhorizon.gtnhmixins.builders.ITargetMod;
import com.gtnewhorizon.gtnhmixins.builders.TargetModBuilder;

/** Optional targets, identified by mod ID, coremod or class without loading their classes. */
public enum TargetMod implements ITargetMod {

    /** Found by its target class too, as some builds use the mod ID BetterQuesting. */
    BETTER_QUESTING(new TargetModBuilder().setModId("betterquesting")
        .setTargetClass("betterquesting.api2.utils.EntityPlayerPreview")),
    CATALOGUE(new TargetModBuilder().setModId("catalogue")),
    CLEAR_MY_BACKGROUND(new TargetModBuilder().setModId("clearmybackground")),
    ENDLESS_IDS(new TargetModBuilder().setModId("endlessids")
        .setCoreModClass("com.falsepattern.endlessids.asm.EndlessIDsCore")),
    ENDER_IO(new TargetModBuilder().setModId("enderio")),
    ENTITY_DISMEMBERMENT(new TargetModBuilder().setModId("entdis")),
    ET_FUTURUM(new TargetModBuilder().setModId("etfuturum")),
    /** Found by its coremod for the early patches, as mods are not known yet when those load. */
    LOTR(new TargetModBuilder().setModId("lotr")
        .setCoreModClass("lotr.common.coremod.LOTRLoadingPlugin")),
    MODULAR_UI_2(new TargetModBuilder().setModId("modularui2")),
    SALUTATION(new TargetModBuilder().setModId("salutation")),
    /** Found by its target class too, as some builds use the mod ID ServerUtilities. */
    SERVER_UTILITIES(new TargetModBuilder().setModId("serverutilities")
        .setTargetClass("serverutils.client.tab.ModernTabRenderer")),
    SERVER_TOOLS(new TargetModBuilder().setModId("ServerTools")),
    /** No mod ID: only the builds that still have VisualManager, which later ones dropped. */
    SONIC_VISUALS(new TargetModBuilder().setTargetClass("com.sonicjumper.enhancedvisuals.visuals.VisualManager"));

    private final TargetModBuilder builder;

    TargetMod(TargetModBuilder builder) {
        this.builder = builder;
    }

    @Override
    public TargetModBuilder getBuilder() {
        return builder;
    }
}
