/**
 * 
 */
package imago.image.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Color;
import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;

import net.sci.array.numeric.Float32Array2D;
import net.sci.image.DisplaySettings;

/**
 * 
 */
class DefaultIntensityImageRendererTest
{
    /**
     * Test method for {@link imago.image.render.IndexedColorMapImageRenderer#render(net.sci.array.Array)}.
     */
    @Test
    final void test_render()
    {
        Float32Array2D array = Float32Array2D.of(new float[][] { 
            { 0.0f, 0.0f, 263f, 263f, 263f }, 
            { 0.0f, 0.0f, 263f, 263f, 263f },
            { 263f, 263f, 0.0f, 0.0f, 0.0f }, 
            { 263f, 263f, 0.0f, 0.0f, 0.0f } });
        IndexedColorMapImageRenderer renderer = new DefaultIntensityImageRenderer();

        BufferedImage res = renderer.render(array, new DisplaySettings());

        assertEquals(5, res.getWidth());
        assertEquals(4, res.getHeight());
        // black for background, white for foreground
        int BG = Color.BLACK.getRGB();
        int FG = Color.WHITE.getRGB();
        assertEquals(BG, res.getRGB(0, 0));
        assertEquals(FG, res.getRGB(4, 0));
        assertEquals(FG, res.getRGB(0, 3));
        assertEquals(BG, res.getRGB(4, 3));
    }
}
