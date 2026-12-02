package imago.image.render;


import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;
import java.awt.image.WritableRaster;

import imago.image.ImageDataRenderer;
import net.sci.array.Array;
import net.sci.array.numeric.Int;
import net.sci.array.numeric.IntArray;
import net.sci.array.numeric.IntArray2D;
import net.sci.array.numeric.ScalarArray2D;
import net.sci.image.DisplaySettings;

/**
 * Renders an array of integers by using the background color for value 0, and
 * making the color map cyclic over label values.
 */
public class LabelMapImageRenderer extends IndexedColorMapImageRenderer
{
    /**
     * Default empty constructor.
     */
    public LabelMapImageRenderer()
    {
    }
    
    @Override
    public BufferedImage render(Array<?> array, DisplaySettings displaySettings)
    {
        if (!array.elementInstanceOf(Int.class))
        {
            throw new RuntimeException("Label images assume inner array implements IntArray");
        }
        @SuppressWarnings({ "unchecked", "rawtypes" })
        IntArray2D<?> intArray = IntArray2D.wrap(IntArray.wrap((Array<? extends Int>) array));

        // retrieve image size
        int sizeX = array.size(0);
        int sizeY = array.size(1);
        
        // create the color model
        IndexColorModel colorModel = ImageDataRenderer.createIndexColorModel(
                displaySettings.getColorMap(), displaySettings.getBackgroundColor());
        
        // Create the AWT image
        int type = java.awt.image.BufferedImage.TYPE_BYTE_INDEXED ;
        BufferedImage bufImg = new BufferedImage(sizeX, sizeY, type, colorModel);
        
        // Populate the raster
        WritableRaster raster = bufImg.getRaster();
        for (int y = 0; y < sizeY; y++)
        {
            for (int x = 0; x < sizeX; x++)
            {
                int index = intArray.getInt(x, y);
                if (index > 0)
                {
                    index = ((index - 1) % 255) + 1;
                }
                raster.setSample(x, y, 0, index); 
            }
        }

        return bufImg;
    }

    @Override
    public LabelMapImageRenderer duplicate()
    {
        return new LabelMapImageRenderer();
    }

    @Override
    public ScalarArray2D<?> computeRenderableArray(Array<?> array)
    {
        if (!array.elementInstanceOf(Int.class))
        {
            throw new RuntimeException("Label images assume inner array implements IntArray");
        }
        @SuppressWarnings({ "unchecked", "rawtypes" })
        IntArray2D<?> intArray = IntArray2D.wrap(IntArray.wrap((Array<? extends Int>) array));
        return intArray;
    }
}
