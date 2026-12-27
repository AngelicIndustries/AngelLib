package industries.angelic.angellib.compat;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;

import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S1EPacketRemoveEntityEffect;
import net.minecraft.potion.PotionEffect;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import industries.angelic.angellib.AngelLib;
import industries.angelic.angellib.Config;
import io.netty.buffer.Unpooled;
import io.netty.util.AttributeKey;

public final class PotionPacketCompat {

    private static final String CHANNEL = "AngelLib|S1E";
    private static final AttributeKey<Boolean> SUPPORT = new AttributeKey<>(CHANNEL);
    private static boolean enabled;
    private static boolean extendRemovals;

    private PotionPacketCompat() {}

    public static boolean enabled() {
        return enabled;
    }

    public static boolean extendRemovals() {
        return extendRemovals;
    }

    public static boolean supportsRemoval(NetworkManager manager) {
        return extendRemovals && Boolean.TRUE.equals(
            manager.channel()
                .attr(SUPPORT)
                .get());
    }

    // Let Forge advertise support during the normal handshake. No extra packets or global player list.
    @SubscribeEvent
    public void onChannels(FMLNetworkEvent.CustomPacketRegistrationEvent<?> event) {
        if (event.side.isServer() && event.registrations.contains(CHANNEL)) {
            event.manager.channel()
                .attr(SUPPORT)
                .set("REGISTER".equals(event.operation));
        }
    }

    // Probe the actual codecs after all transformers ran. No packets leave this process.
    public static void check() {
        if (!Config.fixExtendedPotionIds || !Loader.isModLoaded("endlessids_potion")
            || !Loader.isModLoaded("arsmagica2")) return;
        try {
            PotionEffect effect = new PotionEffect(257, 60, 2);
            byte[] add = encode(new S1DPacketEntityEffect(1, effect));
            byte[] remove = encode(new S1EPacketRemoveEntityEffect(1, effect));
            if (preservesId(add) && preservesId(remove)) {
                AngelLib.LOG.warn(
                    "\n***************************************************************\n"
                        + "  ANGELLIB: EXTENDED POTION IDS ALREADY WORK WITH ARS MAGICA 2\n"
                        + "  EndlessIDs or another mod may have fixed effect packets.\n"
                        + "  AngelLib skipped the workaround. Please report your versions.\n"
                        + "  Set B:fixExtendedPotionIds=false under misc-tweaks in\n"
                        + "  config/angellib/angellib.cfg to silence this warning.\n"
                        + "***************************************************************");
                return;
            }
            if (isWidePacket(add, 1)) {
                enabled = true;
                enabled = isWidePacket(encode(new S1DPacketEntityEffect(1, effect)), 257);
            }
            if (!enabled && !preservesId(add)) {
                AngelLib.LOG.warn("Unsupported effect packet. AngelLib could not preserve extended potion IDs.");
                return;
            }
            if (Arrays.equals(remove, new byte[] { 0, 0, 0, 1, 1 })) {
                NetworkRegistry.INSTANCE.newEventDrivenChannel(CHANNEL);
                FMLCommonHandler.instance()
                    .bus()
                    .register(new PotionPacketCompat());
                extendRemovals = true;
            }
            AngelLib.LOG
                .info("Extended potion ID fixes active for application={}, removal={}", enabled, extendRemovals);
        } catch (IOException | RuntimeException e) {
            enabled = false;
            extendRemovals = false;
            AngelLib.LOG.warn("Could not check extended potion IDs. Leaving effect packets unchanged.", e);
        }
    }

    // DragonAPI widens the original ID. EndlessIDs appends a full ID to the vanilla fields.
    static boolean preservesId(byte[] data) {
        return isWidePacket(data, 257) || data.length >= 8 && ByteBuffer.wrap(data)
            .getInt(data.length - 4) == 257;
    }

    static boolean isWidePacket(byte[] data, int id) {
        return Arrays.equals(
            data,
            ByteBuffer.allocate(11)
                .putInt(1)
                .putInt(id)
                .put((byte) 2)
                .putShort((short) 60)
                .array());
    }

    private static byte[] encode(Packet packet) throws IOException {
        PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());
        try {
            packet.writePacketData(buffer);
            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            return data;
        } finally {
            buffer.release();
        }
    }
}
