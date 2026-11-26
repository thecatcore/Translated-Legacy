package fr.catcore.translatedlegacy.ornithe.common.mixin.client;

import fr.catcore.translatedlegacy.util.TextUtils;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.TextRenderer;
import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;
import org.apache.commons.lang3.time.StopWatch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Conditional(minecraftVersion = @Version("<11w49a"))
@Mixin(ButtonWidget.class)
public class ButtonWidgetOldMixin extends GuiElement {
    @Shadow
    protected int width;

    @Shadow
    public int x;

    @Shadow
    public String message;


    @Unique
    private int tl$messageWidth;
    @Unique
    private boolean tl$requireScrolling;

    @Unique
    private int tl$startingX;
    @Unique
    private int tl$endingX;

    @Unique
    private int tl$waiting;

    @Unique
    private StopWatch tl$stopWatch;

    @Unique
    private boolean tl$forward;

    @Inject(method = "<init>(IIIIILjava/lang/String;)V", at = @At("TAIL"))
    private void tl$computeMessageWidth(int id, int x, int y, int width, int height, String message, CallbackInfo ci) {
        tl$resetProperties();
    }

    private void tl$resetProperties() {
        tl$messageWidth = fr.catcore.translatedlegacy.font.TextRenderer.getTextWidth(this.message);
        tl$requireScrolling = tl$messageWidth > this.width - 2;
        tl$startingX = 0;
        tl$endingX = this.width - 2;
        tl$waiting = TextUtils.SCROLL_PAUSE;
        tl$forward = false;
        if (tl$requireScrolling) {
            tl$stopWatch = new StopWatch();
            tl$stopWatch.start();
        }
    }

    @Override
    public void drawCenteredString(TextRenderer textRenderer, String text, int centerX, int y, int color) {
        if (fr.catcore.translatedlegacy.font.TextRenderer.getTextWidth(this.message) != tl$messageWidth) {
            tl$resetProperties();
        }

        if (tl$requireScrolling) {
            if (tl$stopWatch.getTime() >= tl$waiting) {
                tl$stopWatch.reset();

                if (tl$waiting == TextUtils.SCROLL_PAUSE) {
                    tl$waiting = TextUtils.SCROLL_SPEED;
                    tl$forward = !tl$forward;
                }

                if (tl$waiting == TextUtils.SCROLL_SPEED) {
                    if (tl$forward) {
                        tl$startingX++;
                        tl$endingX++;

                        if (tl$endingX >= this.tl$messageWidth) {
                            tl$waiting = TextUtils.SCROLL_PAUSE;
                        }
                    } else {
                        tl$startingX--;
                        tl$endingX--;

                        if (tl$startingX <= 0) {
                            tl$waiting = TextUtils.SCROLL_PAUSE;
                        }
                    }
                }

                tl$stopWatch.start();
            }

            int startingX = this.x + 1;

            fr.catcore.translatedlegacy.font.TextRenderer.
                    draw(text, startingX + 1, y + 1, color, true, tl$startingX, tl$endingX);
            fr.catcore.translatedlegacy.font.TextRenderer.
                    draw(text, startingX, y, color, false, tl$startingX, tl$endingX);
        } else {
            super.drawCenteredString(textRenderer, text, centerX, y, color);
        }
    }
}
