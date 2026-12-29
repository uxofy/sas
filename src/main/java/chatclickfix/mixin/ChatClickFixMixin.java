package chatclickfix.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// priority = 1: runs before other mods' mixins at the same point
@Mixin(value = ChatScreen.class, priority = 1)
public abstract class ChatClickFixMixin {

    @Shadow
    protected abstract boolean handleComponentClicked(Style style, boolean insert);

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void chatclickfix$click(MouseButtonEvent event, boolean doubleClick,
                                    CallbackInfoReturnable<Boolean> cir) {
        if (event.button() != 0) return;
        Minecraft mc = Minecraft.getInstance();
        ActiveTextCollector.ClickableStyleFinder finder =
                new ActiveTextCollector.ClickableStyleFinder(mc.font, (int) event.x(), (int) event.y());
        mc.gui.getChat().captureClickableText(
                finder, mc.getWindow().getGuiScaledHeight(), mc.gui.getGuiTicks(), true);
        Style style = finder.result();
        if (style != null && style.getClickEvent() != null
                && this.handleComponentClicked(style, false)) {
            cir.setReturnValue(true);
        }
    }
}
