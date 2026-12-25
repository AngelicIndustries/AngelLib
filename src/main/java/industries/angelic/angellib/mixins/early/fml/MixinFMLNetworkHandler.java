package industries.angelic.angellib.mixins.early.fml;

import java.util.Collections;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import cpw.mods.fml.common.network.handshake.NetworkDispatcher;
import cpw.mods.fml.common.network.internal.FMLMessage;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.common.network.internal.FMLProxyPacket;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.Unpooled;

@SuppressWarnings("unused")
@Mixin(value = FMLNetworkHandler.class, remap = false)
public abstract class MixinFMLNetworkHandler {

    /**
     * FML encodes this message with the one channel all connections share, from each connection's own thread. Players
     * joining at the same moment got each other's message, or none, and were kicked. It's only two bytes: the message's
     * number and the side.
     */
    @Inject(method = "forwardHandshake", at = @At("HEAD"), cancellable = true)
    private static void angellib$encodeWithoutChannel(FMLMessage.CompleteHandshake push, NetworkDispatcher target,
        Side side, CallbackInfoReturnable<List<FMLProxyPacket>> cir) {
        FMLProxyPacket packet = new FMLProxyPacket(
            Unpooled.wrappedBuffer(new byte[] { 0, (byte) side.ordinal() }),
            "FML");
        packet.setDispatcher(target);
        cir.setReturnValue(Collections.singletonList(packet));
    }
}
