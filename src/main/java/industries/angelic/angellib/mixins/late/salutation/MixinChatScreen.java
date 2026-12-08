package industries.angelic.angellib.mixins.late.salutation;

import net.minecraft.client.gui.GuiChat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.angellib.Config;
import industries.angelic.angellib.compat.ChatKeyPassThrough;
import speiger.src.salutation.client.gui.chat.ChatScreen;

// Salutation's keyTyped never calls super, so other mods' hooks on GuiChat.keyTyped would not run
@Mixin(ChatScreen.class)
public abstract class MixinChatScreen extends GuiChat {

    @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true, require = 1)
    private void angellib$runGuiChatHooks(char c, int key, CallbackInfo ci) {
        if (!Config.salutationChatHooks) {
            return;
        }
        boolean consumed;
        ChatKeyPassThrough.begin();
        try {
            super.keyTyped(c, key);
        } finally {
            consumed = ChatKeyPassThrough.end();
        }
        if (consumed) {
            ci.cancel();
        }
    }
}
