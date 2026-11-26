package fr.catcore.translatedlegacy.font;

import fr.catcore.translatedlegacy.font.api.GameProvider;
import fr.catcore.translatedlegacy.font.renderable.RenderableItem;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.stream.Collectors;

public class GlyphContainer {
    private final List<RenderableItem> renderables;
    private final Style style;

    public GlyphContainer(List<RenderableItem> renderables, Style style) {
        this.renderables = renderables;
        this.style = style;
    }

    public void render(int x, int y, int defaultColor, int blitOffset, GameProvider game, boolean flag) {
        render(x, y, defaultColor, blitOffset, game, flag, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    /**
     * Renders this container with its pen starting at {@code x}, only drawing what lies
     * between the screen columns {@code clipMin} and {@code clipMax}.
     */
    public void render(int x, int y, int defaultColor, int blitOffset, GameProvider game, boolean flag, int clipMin, int clipMax) {
        int currentX = x;

        float alpha = (float)(defaultColor >> 24 & 255) / 255.0F;

        if (alpha == 0.0F) {
            alpha = 1.0F;
        }

        float red = (float)(defaultColor >> 16 & 255) / 255.0F;
        float green = (float)(defaultColor >> 8 & 255) / 255.0F;
        float blue = (float)(defaultColor & 255) / 255.0F;

        if (style != null && style.color != null) {
            red = style.color.r;
            green = style.color.g;
            blue = style.color.b;

            if (flag) {
                red /= 4;
                green /= 4;
                blue /= 4;
            }
        }

        GL11.glColor4f(red, green, blue, alpha);

        // Decorations disable texturing, so a run containing them can't be batched straight
        // through - we fall back to flushing per character only where that's actually needed.
        boolean hasDecorations = style != null && (Boolean.TRUE.equals(style.strikethrough) || Boolean.TRUE.equals(style.underline));

        NativeTexture boundTexture = null;
        boolean batchOpen = false;

        for (RenderableItem renderable : renderables) {
            if (currentX >= clipMax) break;

            int currentY = y;

            int height = renderable.getHeight();

            if (height > 8) {
                currentY -= height - 9;
            }

            renderable.beforeRender();

            NativeTexture texture = renderable.getTexture();

            boolean italic = style != null && Boolean.TRUE.equals(style.italic);

            if (texture != null) {
                if (texture != boundTexture) {
                    if (batchOpen) {
                        game.endGlyphBatch();
                        batchOpen = false;
                    }
                    texture.bind();
                    boundTexture = texture;
                }

                if (!batchOpen) {
                    game.beginGlyphBatch();
                    batchOpen = true;
                }

                renderable.drawBatchedClipped(game, currentX, currentY, blitOffset, italic, clipMin, clipMax);
            }

            int currentWidth = renderable.getWidth();

            if (style != null) {
                if (style.bold) {
                    if (texture != null) {
                        renderable.drawBatchedClipped(game, currentX + 1, currentY, blitOffset, italic, clipMin, clipMax);
                    }
                    // Combining marks take no space of their own, their base letter already got wider
                    if (currentWidth > 0) currentWidth++;
                }

                int decorationStart = Math.max(currentX, clipMin);
                int decorationEnd = Math.min(currentX + currentWidth, clipMax);

                if (hasDecorations && decorationEnd > decorationStart) {
                    if (batchOpen) {
                        game.endGlyphBatch();
                        batchOpen = false;
                    }

                    game.doDecorations(decorationStart, y, decorationEnd - decorationStart, 9, Boolean.TRUE.equals(style.strikethrough), Boolean.TRUE.equals(style.underline));
                }
            }

            currentX += currentWidth;
        }

        if (batchOpen) {
            game.endGlyphBatch();
        }
    }

    public int getWidth() {
        return renderables.stream().mapToInt(RenderableItem::getWidth).sum();
    }
    public int getHeight() {
        return renderables.stream().mapToInt(RenderableItem::getHeight).max().orElse(8);
    }

    public String getVisualString() {
        return renderables.stream().map(RenderableItem::getVisualString).collect(Collectors.joining());
    }
}
