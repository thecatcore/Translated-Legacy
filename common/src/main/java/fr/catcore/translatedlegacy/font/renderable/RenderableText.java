package fr.catcore.translatedlegacy.font.renderable;

import fr.catcore.translatedlegacy.font.GlyphContainer;
import fr.catcore.translatedlegacy.font.api.GameProvider;

import java.util.List;

public class RenderableText {
    private final List<GlyphContainer> containers;

    public RenderableText(List<GlyphContainer> containers) {
        this.containers = containers;
    }

    public void render(int x, int y, int defaultColor, int blitOffset, GameProvider game, boolean flag) {
        int currentX = x;

        for (GlyphContainer container : this.containers) {
            container.render(currentX, y, defaultColor, blitOffset, game, flag);
            currentX += container.getWidth();
        }
    }

    /**
     * Renders the part of the text between {@code minX} and {@code maxX}, measured from the
     * start of the text, with {@code minX} placed at {@code x}.
     */
    public void render(int x, int y, int defaultColor, int blitOffset, GameProvider game, boolean flag, int minX, int maxX) {
        int clipMin = x;
        int clipMax = x + maxX - minX;
        int currentX = x - minX;

        for (GlyphContainer container : this.containers) {
            if (currentX >= clipMax) break;

            int width = container.getWidth();

            // Combining marks can draw slightly outside their container, so only skip containers well out of view
            if (currentX + width + 8 > clipMin) {
                container.render(currentX, y, defaultColor, blitOffset, game, flag, clipMin, clipMax);
            }

            currentX += width;
        }
    }

    public int getWidth() {
        return containers.stream().mapToInt(GlyphContainer::getWidth).sum();
    }
    public int getHeight() {
        return containers.stream().mapToInt(GlyphContainer::getHeight).max().orElse(8);
    }
}
