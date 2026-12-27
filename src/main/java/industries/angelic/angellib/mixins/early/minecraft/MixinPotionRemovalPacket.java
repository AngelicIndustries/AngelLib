package industries.angelic.angellib.mixins.early.minecraft;

import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.S1EPacketRemoveEntityEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.angellib.compat.PotionPacketCompat;
import industries.angelic.angellib.mixininterfaces.ExtendedPotionRemoval;

@Mixin(S1EPacketRemoveEntityEffect.class)
public abstract class MixinPotionRemovalPacket implements ExtendedPotionRemoval {

    @Shadow
    private int field_149078_b;
    @Unique
    private boolean angellib$extended;

    @Override
    public void angellib$useExtendedId() {
        angellib$extended = true;
    }

    // As in EndlessIDs, keep the vanilla byte and append the full effect ID.
    @Inject(method = "writePacketData", at = @At("RETURN"))
    private void angellib$writeId(PacketBuffer buffer, CallbackInfo ci) {
        if (angellib$extended && field_149078_b > 255) buffer.writeInt(field_149078_b);
    }

    @Inject(method = "readPacketData", at = @At("RETURN"))
    private void angellib$readId(PacketBuffer buffer, CallbackInfo ci) {
        if (PotionPacketCompat.extendRemovals() && buffer.readableBytes() == 4) field_149078_b = buffer.readInt();
    }
}
