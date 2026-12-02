package imago.image.render;

import java.awt.image.IndexColorModel;

import imago.image.ImageDataRenderer;
import net.sci.array.Array;
import net.sci.array.numeric.Scalar;
import net.sci.array.numeric.ScalarArray;
import net.sci.array.numeric.ScalarArray2D;
import net.sci.image.DisplaySettings;

/**
 * An implementation of ImageDataRenderer for distance maps. Uses a mapping of
 * values based on display range, but uses the background color to render values
 * equal to zero.
 */
public class DistanceMapImageRenderer extends IndexedColorMapImageRenderer
{
    /**
     * Default empty constructor.
     */
    public DistanceMapImageRenderer()
    {
    }
    

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public ScalarArray2D<?> computeRenderableArray(Array<?> array)
    {
        // Check if the array contains scalar data
        if (!array.elementInstanceOf(Scalar.class))
        {
            throw new RuntimeException("intensity images must refer to an array of scalar elements, not " + array.elementClass().getName());
        }
        
        // convert to ScalarArray2D either by class cast or by wrapping
        return ScalarArray2D.wrapScalar2d(ScalarArray.wrap((Array<Scalar>) array));
    }
    
    /**
     * Creates the 256-colors color model based on current colormap. Can be
     * overridden to provide a more specific behavior.
     */
    public IndexColorModel computeColorModel(DisplaySettings displaySettings)
    {
        return ImageDataRenderer.createIndexColorModel(displaySettings.getColorMap(), displaySettings.getBackgroundColor());
    }
    
    @Override
    public DistanceMapImageRenderer duplicate()
    {
        return new DistanceMapImageRenderer();
    }
}
