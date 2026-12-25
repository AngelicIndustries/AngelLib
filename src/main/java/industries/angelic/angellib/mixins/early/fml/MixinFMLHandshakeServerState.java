package industries.angelic.angellib.mixins.early.fml;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.handshake.NetworkDispatcher;
import cpw.mods.fml.relauncher.Side;

/** WAITINGCACK, where mods send what a joining player needs, like Forge's fluid ids. */
@SuppressWarnings("unused")
@Mixin(targets = "cpw.mods.fml.common.network.handshake.FMLHandshakeServerState$3", remap = false)
public abstract class MixinFMLHandshakeServerState {

    @Unique
    private static final Object angellib$LOCK = new Object();

    /** This sets the receiver on channels all connections share, so players joining together could get each other's. */
    @WrapOperation(
        method = "accept(Lio/netty/channel/ChannelHandlerContext;Lcpw/mods/fml/common/network/handshake/FMLHandshakeMessage;)Lcpw/mods/fml/common/network/handshake/FMLHandshakeServerState;",
        at = @At(
            value = "INVOKE",
            target = "Lcpw/mods/fml/common/network/NetworkRegistry;fireNetworkHandshake(Lcpw/mods/fml/common/network/handshake/NetworkDispatcher;Lcpw/mods/fml/relauncher/Side;)V"))
    private void angellib$oneAtATime(NetworkRegistry registry, NetworkDispatcher dispatcher, Side side,
        Operation<Void> original) {
        synchronized (angellib$LOCK) {
            original.call(registry, dispatcher, side);
        }
    }
}
