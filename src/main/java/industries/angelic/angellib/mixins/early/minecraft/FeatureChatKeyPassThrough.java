package industries.angelic.angellib.mixins.early.minecraft;

import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiSleepMP;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.angellib.compat.ChatKeyPassThrough;

/** Inert unless a chat screen started a {@link ChatKeyPassThrough}. */
public class FeatureChatKeyPassThrough {

    @Mixin(GuiChat.class)
    public static abstract class MixinGuiChat {

        // A higher order applies later, which puts this callback after every other HEAD callback
        @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true, order = ChatKeyPassThrough.LAST)
        private void angellib$endPassThrough(char c, int key, CallbackInfo ci) {
            if (ChatKeyPassThrough.isPending()) {
                ChatKeyPassThrough.reached();
                ci.cancel();
            }
        }
    }

    @Mixin(GuiSleepMP.class)
    public static abstract class MixinGuiSleepMP extends GuiChat {

        // Skip GuiSleepMP's own Esc and Enter handling and go straight to GuiChat's hooks
        @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true, order = ChatKeyPassThrough.LAST)
        private void angellib$passToGuiChat(char c, int key, CallbackInfo ci) {
            if (ChatKeyPassThrough.isPending()) {
                super.keyTyped(c, key);
                ci.cancel();
            }
        }
    }
}
