package imago.image.render;

import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;
import java.awt.image.WritableRaster;

import imago.image.ImageDataRenderer;
import net.sci.array.Array;
import net.sci.array.binary.Binary;
import net.sci.array.binary.BinaryArray;
import net.sci.array.binary.BinaryArray2D;
import net.sci.array.color.RGB8;
import net.sci.image.DisplaySettings;

public class BinaryImageRenderer implements ImageDataRenderer
{
    /**
     * Default empty constructor.
     */
    public BinaryImageRenderer()
    {
    }
    
    @Override
    public BufferedImage render(Array<?> array, DisplaySettings displaySettings)
    {
        if (array.elementClass() != Binary.class)
        {
            throw new RuntimeException("Binary images must refer to an array of Binary");
        }

        // ensure array is binary class
        BinaryArray2D binaryArray = BinaryArray2D.wrap(BinaryArray.wrap(array));
        
        IndexColorModel colorModel = createIndexColorModel();

        // retrieve image size
        int sizeX = array.size(0);
        int sizeY = array.size(1);

        // Create the AWT image
        int type = java.awt.image.BufferedImage.TYPE_BYTE_INDEXED ;
        BufferedImage bufImg = new BufferedImage(sizeX, sizeY, type, colorModel);

        // Populate the raster
        WritableRaster raster = bufImg.getRaster();
        for (int y = 0; y < sizeY; y++)
        {
            for (int x = 0; x < sizeX; x++)
            {
                int value = binaryArray.getBoolean(x, y) ? 255 : 0;
                raster.setSample(x, y, 0, value); 
            }
        }

        return bufImg;
    }
    
    /**
     * Creates a color model specific for the display of Binary images.
     * 
     * @return the corresponding IndexColorModel
     */
    private static IndexColorModel createIndexColorModel()
    {
        RGB8 bgColor = RGB8.WHITE;
        RGB8 fgColor = RGB8.RED;

        // Computes the color model
        byte[] red = new byte[256];
        byte[] green = new byte[256];
        byte[] blue = new byte[256];
        red[0] = (byte) (bgColor.red() * 255);
        green[0] = (byte) (bgColor.green() * 255);
        blue[0] = (byte) (bgColor.blue() * 255);
        red[255] = (byte) (fgColor.red() * 255);
        green[255] = (byte) (fgColor.green() * 255);
        blue[255] = (byte) (fgColor.blue() * 255);
        return new IndexColorModel(8, 256, red, green, blue);
    }

    @Override
    public ImageDataRenderer duplicate()
    {
        BinaryImageRenderer dup = new BinaryImageRenderer();
        return dup;
    }
}
