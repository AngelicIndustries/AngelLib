package industries.angelic.angellib.mixins.early.minecraft;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.Packet;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import industries.angelic.angellib.compat.PotionPacketCompat;
import industries.angelic.angellib.mixininterfaces.ExtendedPotionRemoval;

@Mixin(EntityPlayerMP.class)
public abstract class MixinPlayerPotionRemoval {

    @Shadow
    public NetHandlerPlayServer playerNetServerHandler;

    @ModifyArg(
        method = "onFinishedPotionEffect",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/NetHandlerPlayServer;sendPacket(Lnet/minecraft/network/Packet;)V"))
    private Packet angellib$usePeerFormat(Packet packet) {
        if (packet instanceof ExtendedPotionRemoval
            && PotionPacketCompat.supportsRemoval(playerNetServerHandler.netManager)) {
            ((ExtendedPotionRemoval) packet).angellib$useExtendedId();
        }
        return packet;
    }
}
