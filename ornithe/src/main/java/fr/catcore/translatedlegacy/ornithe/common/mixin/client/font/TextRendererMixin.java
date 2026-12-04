package fr.catcore.translatedlegacy.ornithe.common.mixin.client.font;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.texture.TextureManager;
import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;
import net.ornithemc.osl.resource.loader.api.resource.manager.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.io.InputStream;

@Conditional(minecraftVersion = @Version(">11w48a <1.6.2"))
@Mixin(TextRenderer.class)
public class TextRendererMixin {
    // Replaceable font

    @Conditional(minecraftVersion = @Version("<13w09b"))
    @WrapOperation(method = "<init>(Lnet/minecraft/client/options/GameOptions;Ljava/lang/String;Lnet/minecraft/client/render/texture/TextureManager;Z)V",
            at = @At(value = "INVOKE", target = "Ljava/lang/Class;getResourceAsStream(Ljava/lang/String;)Ljava/io/InputStream;"))
    private InputStream tl$replaceableResourceInit(Class instance, String name, Operation<InputStream> original) throws IOException {
        return ResourceManager.client().getResource(name);
    }

    @Conditional(minecraftVersion = @Version(">=13w09b <13w18a"))
    @WrapOperation(method = "m_48284401(Ljava/lang/String;)V",
            at = @At(value = "INVOKE", target = "Ljava/lang/Class;getResourceAsStream(Ljava/lang/String;)Ljava/io/InputStream;"))
    private InputStream tl$replaceableResourceInitNew(Class instance, String name, Operation<InputStream> original) throws IOException {
        return ResourceManager.client().getResource(name);
    }

    @Conditional(minecraftVersion = @Version(">=13w18a <13w24a"))
    @WrapOperation(method = "m_48284401()V",
            at = @At(value = "INVOKE", target = "Ljava/lang/Class;getResourceAsStream(Ljava/lang/String;)Ljava/io/InputStream;"))
    private InputStream tl$replaceableResourceInitNewest(Class instance, String name, Operation<InputStream> original) throws IOException {
        return ResourceManager.client().getResource(name);
    }

    @Conditional(minecraftVersion = @Version("13w09b"))
    @WrapOperation(method = "m_94283580()V",
            at = @At(value = "INVOKE", target = "Ljava/lang/Class;getResourceAsStream(Ljava/lang/String;)Ljava/io/InputStream;"))
    private InputStream tl$replaceableResourceGlyphSize(Class instance, String name, Operation<InputStream> original) throws IOException {
        return ResourceManager.client().getResource(name);
    }

    @Conditional(minecraftVersion = @Version("<13w09a"))
    @WrapOperation(method = "bindFontPageTexture",
            at = @At(value = "INVOKE", target = "Ljava/lang/Class;getResourceAsStream(Ljava/lang/String;)Ljava/io/InputStream;"))
    private InputStream tl$replaceableResourcePage(Class instance, String name, Operation<InputStream> original) throws IOException {
        return ResourceManager.client().getResource(name);
    }

    // HD font support
    @Conditional(minecraftVersion = @Version("<13w09b"))
    @Inject(method = "<init>(Lnet/minecraft/client/options/GameOptions;Ljava/lang/String;Lnet/minecraft/client/render/texture/TextureManager;Z)V",
            at = @At(value = "INVOKE", target = "Ljava/awt/image/BufferedImage;getRGB(IIII[III)[I"))
    private void tl$computeDefaultGlyphSize(GameOptions options, String fontPath, TextureManager textureManager, boolean unicode, CallbackInfo ci,
                                            @Local(ordinal = 1) int width,
                                            @Local(ordinal = 2) int height,
                                            @Share(namespace = "translated-legacy", value = "entryHeight") LocalIntRef entryHeight,
                                            @Share(namespace = "translated-legacy", value = "entryWidth") LocalIntRef entryWidth,
                                            @Share(namespace = "translated-legacy", value = "scalingFactor") LocalFloatRef scalingFactor) {
        entryHeight.set(height / 16);
        entryWidth.set(width / 16);
        scalingFactor.set(8.0F / entryWidth.get());
    }

    @ModifyConstant(method = {
            "<init>(Lnet/minecraft/client/options/GameOptions;Ljava/lang/String;Lnet/minecraft/client/render/texture/TextureManager;Z)V",
            "m_48284401(Ljava/lang/String;)V",
            "m_48284401()V"
    }, require = 1,
            constant = @Constant(intValue = 7))
    private int tl$fixWidthBoundMinusOne(int constant,
                                         @Share(namespace = "translated-legacy", value = "entryWidth") LocalIntRef entryWidth) {
        return entryWidth.get() - 1;
    }

    @ModifyConstant(method = {
            "<init>(Lnet/minecraft/client/options/GameOptions;Ljava/lang/String;Lnet/minecraft/client/render/texture/TextureManager;Z)V",
            "m_48284401(Ljava/lang/String;)V",
            "m_48284401()V"
    }, require = 1,
            constant = {
                    @Constant(intValue = 8, ordinal = 0),
                    @Constant(intValue = 8, ordinal = 2)
    })
    private int tl$fixWidthBound(int constant,
                                 @Share(namespace = "translated-legacy", value = "entryWidth") LocalIntRef entryWidth) {
        return entryWidth.get();
    }

    @ModifyConstant(method = {
            "<init>(Lnet/minecraft/client/options/GameOptions;Ljava/lang/String;Lnet/minecraft/client/render/texture/TextureManager;Z)V",
            "m_48284401(Ljava/lang/String;)V",
            "m_48284401()V"
    }, require = 1,
            constant = @Constant(intValue = 8, ordinal = 1))
    private int tl$fixHeightBound(int constant,
                                  @Share(namespace = "translated-legacy", value = "entryHeight") LocalIntRef entryHeight) {
        return entryHeight.get();
    }

    @Definition(id = "var1", local = @Local(ordinal = 0, type = int[].class))
    @Expression("var1[?]")
    @ModifyExpressionValue(method = {
            "<init>(Lnet/minecraft/client/options/GameOptions;Ljava/lang/String;Lnet/minecraft/client/render/texture/TextureManager;Z)V",
            "m_48284401(Ljava/lang/String;)V",
            "m_48284401()V"
    }, require = 1, at = @At("MIXINEXTRAS:EXPRESSION"))
    private int tl$shiftBits(int original) {
        return original >> 24;
    }

    @Definition(id = "characterWidths", field = "Lnet/minecraft/client/render/TextRenderer;characterWidths:[I")
    @Expression("?.characterWidths[?] = ?")
    @WrapOperation(method = {
            "<init>(Lnet/minecraft/client/options/GameOptions;Ljava/lang/String;Lnet/minecraft/client/render/texture/TextureManager;Z)V"
    }, require = 1, at = @At("MIXINEXTRAS:EXPRESSION"))
    private void tl$fixSpaceWidth(int[] array, int index, int value, Operation<Void> original,
                                  @Share(namespace = "translated-legacy", value = "scalingFactor") LocalFloatRef scalingFactor) {
        if (index != 32) {
            int originalValue = value - 2;
            value = (int)(0.5 + ++originalValue * scalingFactor.get()) + 1;
        }

        original.call(array, index, value);
    }

    @Conditional(minecraftVersion = @Version(">=13w09b <13w18a"))
    @Inject(method = "m_48284401(Ljava/lang/String;)V",
            at = @At(value = "INVOKE", target = "Ljava/awt/image/BufferedImage;getRGB(IIII[III)[I"))
    private void tl$computeDefaultGlyphSizeNew(String path, CallbackInfo ci,
                                               @Local(ordinal = 0) int width,
                                               @Local(ordinal = 1) int height,
                                               @Share(namespace = "translated-legacy", value = "entryHeight") LocalIntRef entryHeight,
                                               @Share(namespace = "translated-legacy", value = "entryWidth") LocalIntRef entryWidth,
                                               @Share(namespace = "translated-legacy", value = "scalingFactor") LocalFloatRef scalingFactor) {
        entryHeight.set(height / 16);
        entryWidth.set(width / 16);
        scalingFactor.set(8.0F / entryWidth.get());
    }

    @Conditional(minecraftVersion = @Version(">=13w18a <13w24a"))
    @Inject(method = "m_48284401()V",
            at = @At(value = "INVOKE", target = "Ljava/awt/image/BufferedImage;getRGB(IIII[III)[I"))
    private void tl$computeDefaultGlyphSizeNewest(CallbackInfo ci,
                                                  @Local(ordinal = 0) int width,
                                                  @Local(ordinal = 1) int height,
                                                  @Share(namespace = "translated-legacy", value = "entryHeight") LocalIntRef entryHeight,
                                                  @Share(namespace = "translated-legacy", value = "entryWidth") LocalIntRef entryWidth,
                                                  @Share(namespace = "translated-legacy", value = "scalingFactor") LocalFloatRef scalingFactor) {
        entryHeight.set(height / 16);
        entryWidth.set(width / 16);
        scalingFactor.set(8.0F / entryWidth.get());
    }
}
