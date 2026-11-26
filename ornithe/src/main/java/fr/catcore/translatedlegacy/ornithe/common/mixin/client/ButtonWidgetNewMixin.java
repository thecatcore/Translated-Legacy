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

@Conditional(minecraftVersion = @Version(">=11w49a"))
@Mixin(ButtonWidget.class)
public class ButtonWidgetNewMixin extends GuiElement {
    @Shadow
    protected int width;

    @Shadow
    public int x;

    @Shadow
    public String message;


    @Unique
    private int tl$messageWidth = -1;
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

    private void tl$resetProperties(TextRenderer textRenderer) {
        tl$messageWidth = textRenderer.getWidth(this.message);
        tl$requireScrolling = tl$messageWidth > this.width - 4;
        tl$startingX = 0;
        tl$endingX = this.width - 5;
        tl$waiting = TextUtils.SCROLL_PAUSE;
        tl$forward = false;
        if (tl$requireScrolling) {
            tl$stopWatch = new StopWatch();
            tl$stopWatch.start();
        }
    }

    @Override
    public void drawCenteredString(TextRenderer textRenderer, String text, int centerX, int y, int color) {
        if (tl$messageWidth == -1 || textRenderer.getWidth(this.message) != tl$messageWidth) {
            tl$resetProperties(textRenderer);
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

            int startIndex = tl$getCharIndexForPixel(textRenderer, text, tl$startingX, true);

            String substring = text.substring(startIndex);

            int endIndex = tl$getCharIndexForPixel(textRenderer, substring, tl$endingX - tl$startingX, false);

            if (tl$endingX >= this.tl$messageWidth) {
                endIndex = substring.length() - 1;
            }

            substring = text.substring(startIndex, startIndex + endIndex + 1);

            super.drawString(textRenderer, substring, startingX, y, color);
        } else {
            super.drawCenteredString(textRenderer, text, centerX, y, color);
        }
    }

    private int tl$getCharIndexForPixel(TextRenderer textRenderer, String text, int pixelCount, boolean upper) {
        int width = 0;
        int index = 0;

        for (char c : text.toCharArray()) {
            width += textRenderer.getWidth("" + c);
            if (width >= pixelCount) {
                return index;
            }
            index++;
        }

        return index;
    }
}
