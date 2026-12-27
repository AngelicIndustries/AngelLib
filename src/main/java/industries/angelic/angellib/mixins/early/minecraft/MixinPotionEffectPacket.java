package industries.angelic.angellib.mixins.early.minecraft;

import net.minecraft.network.play.server.S1DPacketEntityEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;

import industries.angelic.angellib.compat.PotionPacketCompat;

@Mixin(S1DPacketEntityEffect.class)
public abstract class MixinPotionEffectPacket {

    // DragonAPI widens the field and the codec but leaves the ID mask. The amplifier has its own mask.
    @ModifyConstant(
        method = "<init>(ILnet/minecraft/potion/PotionEffect;)V",
        slice = @Slice(
            from = @At(value = "INVOKE", target = "Lnet/minecraft/potion/PotionEffect;getPotionID()I"),
            to = @At(value = "INVOKE", target = "Lnet/minecraft/potion/PotionEffect;getAmplifier()I")),
        constant = @Constant(intValue = 255, ordinal = 0),
        require = 0)
    private int angellib$effectIdMask(int mask) {
        return PotionPacketCompat.enabled() ? -1 : mask;
    }
}
