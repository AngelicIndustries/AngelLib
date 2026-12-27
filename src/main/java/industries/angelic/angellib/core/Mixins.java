package industries.angelic.angellib.core;

import com.gtnewhorizon.gtnhmixins.builders.IBaseTransformer.Phase;
import com.gtnewhorizon.gtnhmixins.builders.IMixins;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;

public enum Mixins implements IMixins {

    // Minecraft
    ACCESSORS(new MixinBuilder("Accessors to vanilla and Forge internals").setPhase(Phase.EARLY)
        .addCommonMixins(
            "minecraftforge.AccessorDimensionManager",
            "minecraft.AccessorMinecraftServer",
            "minecraft.AccessorS00PacketServerInfo",
            "minecraft.AccessorNetHandlerStatusServer",
            "minecraft.AccessorC00Handshake")
        .addClientMixins("minecraft.AccessorGuiScreen")
        .addServerMixins("minecraft.AccessorNetworkSystem")),
    EXTENDED_POTION_IDS(new MixinBuilder("Preserve extended potion IDs in effect packets").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.ENDLESS_IDS)
        .addCommonMixins(
            "minecraft.MixinPotionEffectPacket",
            "minecraft.MixinPotionRemovalPacket",
            "minecraft.MixinPlayerPotionRemoval")),
    SESSION_TOKEN_OVERRIDE(new MixinBuilder("Override the session's access token").setPhase(Phase.EARLY)
        .addClientMixins("minecraft.SessionAccessTokenOverrideMixin")),
    GUI_OPEN_LOGGER(new MixinBuilder("Log the screens that open").setPhase(Phase.EARLY)
        .addClientMixins("minecraft.MixinMinecraftGuiOpenLogger")),
    SOUND_RADIUS(new MixinBuilder("Give sounds their own hearing distance").setPhase(Phase.EARLY)
        .addClientMixins("minecraft.MixinSoundManager", "minecraft.MixinSourceLWJGLOpenAL")),
    PASSIVE_MOB_DAMAGE(new MixinBuilder("Let listed passive mobs deal damage").setPhase(Phase.EARLY)
        .addCommonMixins("minecraft.EntityLivingBaseMixin")),
    JAR_DISCOVERER(new MixinBuilder("Survive mod classes FML cannot parse").setPhase(Phase.EARLY)
        .setApplyIf(EarlyMixinConfig::enableJarDiscovererMixin)
        .addCommonMixins("fml.MixinJarDiscoverer")),
    FML_HANDSHAKE(new MixinBuilder("Don't mix up players joining at the same moment").setPhase(Phase.EARLY)
        .addCommonMixins(
            "fml.MixinFMLNetworkHandler",
            "fml.MixinHandshakeCompletionHandler",
            "fml.MixinFMLHandshakeServerState")),
    ANIMATED_ICON(new MixinBuilder("Animated server icons").setPhase(Phase.EARLY)
        .addCommonMixins("minecraft.FeatureAnimatedIcon$MixinPacketBuffer")
        .addClientMixins(
            "minecraft.FeatureAnimatedIcon$MixinServerData",
            "minecraft.FeatureAnimatedIcon$MixinOldServerPinger",
            "minecraft.FeatureAnimatedIcon$MixinServerListEntryNormal")
        .addServerMixins("minecraft.FeatureAnimatedIcon$MixinMinecraftServer")),
    SERVER_ADDRESS(new MixinBuilder("Accept server addresses with a scheme or a path").setPhase(Phase.EARLY)
        .addClientMixins("minecraft.MixinServerAddress")),
    SERVER_LIST_REORDER(new MixinBuilder("Reorder the server list").setPhase(Phase.EARLY)
        .addClientMixins(
            "minecraft.FeatureServerListReorder$MixinGuiMultiplayer",
            "minecraft.FeatureServerListReorder$MixinServerListEntryNormal")),
    EXTRA_PING_DATA(new MixinBuilder("Extra data in server pings").setPhase(Phase.EARLY)
        .addCommonMixins(
            "minecraft.FeatureExtraPingData$NetHandlerStatusServerMixin",
            "minecraft.FeatureExtraPingData$ServerStatusResponseSerializerMixin",
            "minecraft.FeatureExtraPingData$MixinServerStatusResponse",
            "minecraft.FeatureExtraPingData$MixinNetHandlerHandshakeTCP",
            "minecraft.FeatureExtraPingData$MixinNetworkManager")
        .addClientMixins(
            "minecraft.FeatureExtraPingData$MixinFMLClientHandler",
            "minecraft.FeatureExtraPingData$MixinOldServerPinger")),
    FISHING_LOOT(new MixinBuilder("Fishing loot tables").setPhase(Phase.EARLY)
        .addCommonMixins("minecraft.FeatureFishingLoot$MixinEntityFishHook")),
    LOTR_FISHING_LOOT(new MixinBuilder("Fishing loot tables for LOTR's fishing").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.LOTR)
        .addCommonMixins(
            "lotr.FeatureFishingLoot$MixinLOTREntityFishHook",
            "lotr.FeatureFishingLoot$MixinLOTRFishing")),
    CHAT_KEY_PASS_THROUGH(new MixinBuilder("Pass keys through chat screens").setPhase(Phase.EARLY)
        .addClientMixins(
            "minecraft.FeatureChatKeyPassThrough$MixinGuiChat",
            "minecraft.FeatureChatKeyPassThrough$MixinGuiSleepMP")),
    PORT_UNIFICATION(new MixinBuilder("Serve more than Minecraft on the game port").setPhase(Phase.EARLY)
        .addServerMixins("minecraft.MixinNetworkSystemPortUnification")),
    IPV6(new MixinBuilder("IPv6 addresses in bans, logins and LAN games").setPhase(Phase.EARLY)
        .addClientMixins(
            "minecraft.FeatureIpv6Lan$MixinThreadLanServerPing",
            "minecraft.FeatureIpv6Lan$MixinThreadLanServerFind",
            "minecraft.FeatureIpv6Lan$MixinLanServerList")
        .addServerMixins(
            "minecraft.MixinBanListIpv6",
            "minecraft.MixinEntityPlayerMPIpv6",
            "minecraft.MixinNetHandlerLoginServerIpv6",
            "minecraft.MixinCommandBanIpIpv6",
            "minecraft.MixinCommandPardonIpIpv6")),
    REMOVE_INFO_BUTTON(new MixinBuilder("Remove the info button from FML's mod list").setPhase(Phase.LATE)
        .addClientMixins("fml.MixinRemoveInfoButton")),

    // Other mods
    MODULAR_UI_2(new MixinBuilder("ModularUI 2 panels that know their screen").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.MODULAR_UI_2)
        .addClientMixins("modularui2.AccessorWidget", "modularui2.MixinModularPanel")),
    ENTITY_DISMEMBERMENT(new MixinBuilder("Dismember models without boxes").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.ENTITY_DISMEMBERMENT)
        .addClientMixins("entdis.MixinEntityHelper")),
    ET_FUTURUM_BOATS(new MixinBuilder("Draw Et Futurum's boats in order under Angelica").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.ET_FUTURUM)
        .addClientMixins("etfuturum.MixinNewBoatRenderer")),
    ENDER_IO_INFO_BUTTON(new MixinBuilder("Remove the info button from EnderCore's mod list").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.ENDER_IO)
        .addClientMixins("enderio.MixinGuiEnhancedModList")),
    CATALOGUE(new MixinBuilder("Catalogue's mod list background and preferences").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CATALOGUE)
        .addClientMixins(
            "catalogue.MixinCatalogueModListScreenBackground",
            "catalogue.MixinCatalogueModListScreenPreferences")),
    CLEAR_MY_BACKGROUND(new MixinBuilder("Clear My Background's panorama").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CLEAR_MY_BACKGROUND)
        .addClientMixins("clearmybackground.MixinClientHelper")),
    SONIC_VISUALS(new MixinBuilder("Keep Sonic Visuals' effect lifetimes valid").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.SONIC_VISUALS)
        .addClientMixins("sonicvisuals.MixinVisualManager")),
    BETTER_QUESTING(new MixinBuilder("Better Questing's player portraits with modern skins").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.BETTER_QUESTING)
        .addClientMixins("betterquesting.MixinEntityPlayerPreview", "betterquesting.MixinPanelPlayerPortrait")),
    LOTR_MAP(new MixinBuilder("LOTR's map").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.LOTR)
        .addClientMixins("lotr.MixinLOTRGuiMap")),
    SERVER_UTILITIES(new MixinBuilder("Server Utilities' tab list faces with modern skins").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.SERVER_UTILITIES)
        .addClientMixins("serverutilities.MixinModernTabRenderer")),
    SALUTATION(new MixinBuilder("Run other mods' chat key hooks in Salutation's chat").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.SALUTATION)
        .addClientMixins("salutation.MixinChatScreen", "salutation.MixinMPChatScreen")),
    SERVER_TOOLS(new MixinBuilder("ServerTools' name formatting without a server").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.SERVER_TOOLS)
        .addCommonMixins("ServerTools.MixinVoiceHandler"));

    private final MixinBuilder builder;

    Mixins(MixinBuilder builder) {
        this.builder = builder;
    }

    @Override
    public MixinBuilder getBuilder() {
        return builder;
    }
}
