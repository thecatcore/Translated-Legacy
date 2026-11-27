package fr.catcore.translatedlegacy.ornithe.mixin.client.translations;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.world.DeleteWorldScreen;
import net.minecraft.client.gui.screen.menu.world.SelectWorldScreen;
import net.ornithemc.osl.localization.api.L10n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(DeleteWorldScreen.class)
public class DeleteWorldScreenMixin extends SelectWorldScreen {
    public DeleteWorldScreenMixin(Screen parent) {
        super(parent);
    }

    @ModifyArg(method = "addButtons", index = 3, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/widget/ButtonWidget;<init>(IIILjava/lang/String;)V", ordinal = 0))
    public String init$lang1(String string) {
        return L10n.get("gui.cancel");
    }

    @Definition(id = "ConfirmScreen", type = ConfirmScreen.class)
    @Expression("new ConfirmScreen(?, ?, ?, ?)")
    @WrapOperation(method = "selectWorld", at = @At("MIXINEXTRAS:EXPRESSION"))
    private ConfirmScreen screen$lang(Screen parent, String title, String description, int id, Operation<ConfirmScreen> original,
                                      @Local(ordinal = 0) String worldName) {
        return original.call(parent, L10n.get("backport.selectWorld.deleteQuestion"), L10n.get("selectWorld.deleteWarning", worldName), id);
    }

    @Override
    public void init() {
        super.init();
        this.title = L10n.get("selectWorld.deleteTitle");
    }
}
