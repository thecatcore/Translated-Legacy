package fr.catcore.translatedlegacy.ornithe.mixin.client.translations;

import net.minecraft.client.gui.screen.ConfirmScreen;
import net.ornithemc.osl.localization.api.L10n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ConfirmScreen.class)
public class ConfirmScreenMixin {
    @ModifyArg(method = "init", index = 3, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/widget/OptionButtonWidget;<init>(IIILjava/lang/String;)V", ordinal = 0))
    public String init$lang1(String string) {
        return L10n.get("backport.gui.yes");
    }

    @ModifyArg(method = "init", index = 3, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/widget/OptionButtonWidget;<init>(IIILjava/lang/String;)V", ordinal = 1))
    public String init$lang2(String string) {
        return L10n.get("backport.gui.no");
    }
}
