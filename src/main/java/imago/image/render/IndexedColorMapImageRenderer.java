/**
 * 
 */
package imago.image.render;

import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;

import imago.image.ImageDataRenderer;
import net.sci.array.Array;
import net.sci.array.color.ColorMap;
import net.sci.array.color.ColorMaps;
import net.sci.array.numeric.ScalarArray2D;
import net.sci.image.DisplaySettings;

/**
 * Implementation stub for all classes that need to render an intensity image.
 * Default behavior is to map intensity values within the interval [0 255] based
 * on the display range, and to generate an indexed buffered image using a
 * colormodel computed from the colormap.
 */
public abstract class IndexedColorMapImageRenderer implements ImageDataRenderer
{
    // =============================================================
    // Class fields

    
    // =============================================================
    // Constructor

    /**
     * Default empty constructor.
     */
    protected IndexedColorMapImageRenderer()
    {
    }
    

    // =============================================================
    // Computation methods

    /**
     * Creates the 256-colors color model based on current colormap. Can be
     * overridden to provide a more specific behavior.
     */
    public IndexColorModel computeColorModel(DisplaySettings displaySettings)
    {
        ColorMap colorMap = displaySettings.getColorMap();
        if (colorMap == null) 
        {
            colorMap = ColorMaps.GRAY.createColorMap(256);
        }
        return ImageDataRenderer.createIndexColorModel(colorMap);
    }
    
    @Override
    public BufferedImage render(Array<?> array, DisplaySettings displaySettings)
    {
        ScalarArray2D<?> array2d = computeRenderableArray(array);
        IndexColorModel colorModel = computeColorModel(displaySettings);
        return ImageDataRenderer.renderScalarArray2D(array2d, displaySettings.getDisplayRange(), colorModel);
    }
    
    /**
     * Creates an array of scalar that will be used for rendering array data.
     * The conversion depends on the renderer.
     * 
     * @param array
     *            the array to convert. Its number of dimensions is expected to
     *            equals 2
     * @return a 2D array of scalar that can be used for rendering.
     */
    public abstract ScalarArray2D<?> computeRenderableArray(Array<?> array);
}
