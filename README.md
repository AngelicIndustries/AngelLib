# AngelLib

AngelLib 1.0.0 replaces FentLib. This is a breaking release: update dependent mods together; old packages, mod IDs, network payloads, and configuration paths are not supported.
A shared code library and tweak/fix mod.

![logo](images/angel_logo_small.png)

[![hub](images/badges/github.png)](https://github.com/AngelicIndustries/AngelLib/releases)
[![curse](images/badges/curse.png)](https://www.curseforge.com/minecraft/mc-mods/angellib)
[![modrinth](images/badges/modrinth.png)](https://modrinth.com/mod/angellib)
[![mcmodcn](images/badges/mcmodcn.png)](https://www.mcmod.cn/class/27311.html)
[![67](images/badges/67.png)](https://67minecraft.com/mod/angellib)
[![maven](images/badges/maven.png)](https://maven.angelic.industries/#/releases/industries/angelic/angellib/AngelLib)
![forge](images/badges/forge.png)
[![cord](images/badges/cord.png)](https://discord.gg/xAWCqGrguG)

## Features
* Support for animated GIF and APNG server icons. Just drop a `server-icon.gif` or `server-icon.apng` file (or an animated `server-icon.png`) in the server root directory. Size limits are configurable. HodgePodge is a soft dependency, required if you want to use larger GIFs (because of the packet size limit).
![animated_server_icons](images/animated_server_icons.gif)
Use the `/reload_icon` command to reload the icon. Also works for `server-icon.png`.
* API to modify the `S00PacketServerInfo` packet. Example:
```java
public class ClientProxy extends CommonProxy {
    @Override
    public void preInit(FMLPreInitializationEvent event) {
      S00PacketServerInfoModifyService.registerDeserializeHandler((response, angellibData, serverData) -> {
        if (angellibData.has("server_to_client_payload")) {
          // Yoohoo we got something back!!!!
          // serverData contains stuff like server IP
        }
      });
    }
}

public class CommonProxy {
  public void preInit(FMLPreInitializationEvent event) {
    if (MiscUtil.isServer()) {
      S00PacketServerInfoModifyService.registerHandler((response, angelLibPresent) -> {
        // angelLibPresent is just a boolean indicating whether angellib is loaded
        return "server_to_client_payload";
        // You can return a String, a S00PacketServerInfoModifyService.KeyValue, or a JsonElement. If you return
        // a non-null value, it will be passed back to the client
      });
    }
  }
}
```
* `/dump_thaumonomicon <Optional Comment>` command. Run it from the client, and all Thaumcraft research will be dumped as a static website. The comment will be visible under the page title, and you can indicate the pack or mods for with which the dump was done.
![Dump example](images/dumper_example.png)
* `/warpdim` [dimension ID] command. Painlessly warp to a dimension (meant for debugging).
* `SessionAccessTokenOverrideMixin` allows overriding the session access token in dev launches via `-Dangellib.accessTokenOverride=<token>`.
* Client sound utilities to set a custom max attenuation distance without increasing the sound volume. Methods:
```java
SoundUtil.withMaxDistance(ISound sound, float maxDistance);
SoundUtil.playWithMaxDistance(ISound sound, float maxDistance);
SoundUtil.playWithMaxDistance(SoundHandler soundHandler, ISound sound, float maxDistance);
SoundUtil.playAt(ResourceLocation soundResource, double x, double y, double z, float volume, float pitch, float maxDistance);
```
Example:
```java
SoundUtil.playAt(waveSound, x, y, z, 0.25F, 1.0F, 64.0F);
```
* HTTP-on-Minecraft-port reverse proxying for local web UIs. Configure path-to-port mappings in `config/angellib/http-port-routes.json` so services like Dynmap can be reached through the server port, such as `/dynmap/...`, instead of separate ports.
Set `publicBaseUrl` in `config/angellib/angellib.cfg` to the public base URL of the server; mods should append their own relative route paths on top of it.
* QOI image format support and utils thanks to [saharNooby/qoi-java](https://github.com/saharNooby/qoi-java). For usage example, check out how support for `server-icon.qoi` is implemented.
* WebP image format support and utils thanks to [haraldk/TwelveMonkeys](https://github.com/haraldk/TwelveMonkeys). For usage example, check out how support for `server-icon.webp` is implemented.
* Default server icon path can be configured using the `serverIconDirectory` config option.

## Fishing Loot Config
Set `enableFishingLootTable=true` in `config/angellib/angellib.cfg` to enable AngelLib's fishing override. The loot table lives at `config/angellib/fishing-loot.json`. When enabled, vanilla still decides whether a catch is `fish`, `junk`, or `treasure`, but the item itself comes only from this JSON.

The JSON has top-level `fish`, `junk`, and `treasure` lists. Each entry uses vanilla-style `weight`, supports `count` and `meta` ranges, can be limited to a biome whitelist with `biomes` or inverted into a blacklist with `invertBiomes`, and biome selectors can be numeric IDs, biome names, or `*` to match any biome. Entries can also use explicit numeric enchant IDs or `useVanillaEnchantingRules` for vanilla-style random enchanting.

```json
{
  "fish": [
    {
      "item": "minecraft:fish",
      "weight": 60,
      "count": { "min": 1, "max": 1 },
      "meta": { "min": 0, "max": 0 }
    },
    {
      "item": "minecraft:fish",
      "weight": 10,
      "count": { "min": 1, "max": 2 },
      "meta": { "min": 1, "max": 1 },
      "biomes": ["ocean", "river"]
    }
  ]
}
```

## Patches
* Keep effect IDs above 255 intact with Ars Magica 2, EndlessIDs and DragonAPI. Update AngelLib on both sides for multiplayer. Disable the check with `fixExtendedPotionIds` in Misc Tweaks.
* Players joining a server at the same moment no longer get kicked with "Internal server error".
* Removal of [EnderCore](https://www.curseforge.com/minecraft/mc-mods/endercore) / [HodgePodge](https://github.com/GTNewHorizons/Hodgepodge) Info Button in the mod list screen.
* [LOTR](https://www.curseforge.com/minecraft/mc-mods/the-lord-of-the-rings-mod-legacy) map player face modern skin support.
* [Better Questing](https://github.com/GTNewHorizons/BetterQuesting) modern skin support.
* [Server Tools](https://www.curseforge.com/minecraft/mc-mods/forgeservertools) singleplayer crash with Wawel Auth fix.
* [Server Utilities](https://github.com/GTNewHorizons/ServerUtilities) modern skin support.

## Dependencies
* [UniMixins](https://modrinth.com/mod/unimixins) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/unimixins) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/unimixins/versions) [![git](images/icons/git.png)](https://github.com/LegacyModdingMC/UniMixins/releases)

## Building

`./gradlew build`.

## Credits
* [GT:NH buildscript](https://github.com/GTNewHorizons/ExampleMod1.7.10)

## License

`LGPLv3`.

## Buy me a coffee

* [ko-fi.com](https://ko-fi.com/jackisasubtlejoke)
* Monero: `893tQ56jWt7czBsqAGPq8J5BDnYVCg2tvKpvwTcMY1LS79iDabopdxoUzNLEZtRTH4ewAcKLJ4DM4V41fvrJGHgeKArxwmJ`

<br>

![license](images/license_small.png)
