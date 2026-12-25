package industries.angelic.angellib.mixins.early.fml;

import java.lang.ref.WeakReference;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import cpw.mods.fml.common.network.FMLIndexedMessageToMessageCodec;
import cpw.mods.fml.common.network.internal.FMLProxyPacket;
import cpw.mods.fml.common.network.internal.FMLRuntimeCodec;
import cpw.mods.fml.common.network.internal.HandshakeCompletionHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.Attribute;

@SuppressWarnings("unused")
@Mixin(value = HandshakeCompletionHandler.class, remap = false)
public abstract class MixinHandshakeCompletionHandler {

    /** The connection the message came from, rather than the last one that wrote itself on the shared channel. */
    @WrapOperation(
        method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lcpw/mods/fml/common/network/internal/FMLMessage$CompleteHandshake;)V",
        at = @At(value = "INVOKE", target = "Lio/netty/util/Attribute;getAndRemove()Ljava/lang/Object;"))
    private Object angellib$getOwnDispatcher(Attribute<?> shared, Operation<Object> original,
        @Local(argsOnly = true) ChannelHandlerContext ctx) {
        // The codec keeps the packet it's reading
        WeakReference<FMLProxyPacket> reading = ctx.pipeline()
            .context(FMLRuntimeCodec.class)
            .attr(FMLIndexedMessageToMessageCodec.INBOUNDPACKETTRACKER)
            .get()
            .get();
        FMLProxyPacket packet = reading == null ? null : reading.get();
        return packet == null || packet.getDispatcher() == null ? original.call(shared) : packet.getDispatcher();
    }
}
