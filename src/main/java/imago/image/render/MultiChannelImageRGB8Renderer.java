package imago.image.render;

import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;

import imago.image.ImageDataRenderer;
import net.sci.array.Array;
import net.sci.array.numeric.ScalarArray;
import net.sci.array.numeric.Vector;
import net.sci.array.numeric.VectorArray;
import net.sci.image.DisplaySettings;

/**
 * Represents a multi-channel image by computing a synthetic color image, using
 * three specific channels for each color, and storing internally the associated
 * ranges.
 * 
 * @see imago.image.plugins.convert.CreateVectorImageRGB8View
 */
public class MultiChannelImageRGB8Renderer implements ImageDataRenderer
{
    int channelIndexR;
    int channelIndexG;
    int channelIndexB;
    
    /**
     * Default empty constructor.
     */
    public MultiChannelImageRGB8Renderer()
    {
        this(0, 1, 2);
    }
    
    /**
     * Constructor that specifies the vector array channel indices that map to
     * each color channel.
     * 
     * @param redChannelIndex
     *            the channel index of the vector array that will be associated
     *            to the red channel
     * @param greenChannelIndex
     *            the channel index of the vector array that will be associated
     *            to the green channel
     * @param blueChannelIndex
     *            the channel index of the vector array that will be associated
     *            to the blue channel
     */
    public MultiChannelImageRGB8Renderer(int redChannelIndex, int greenChannelIndex, int blueChannelIndex)
    {
        this.channelIndexR = redChannelIndex;
        this.channelIndexG = greenChannelIndex;
        this.channelIndexB = blueChannelIndex;
    }
    
    public int[] getChannelIndex()
    {
        return new int[] {channelIndexR, channelIndexG, channelIndexB};
    }
    
    public MultiChannelImageRGB8Renderer setChannelIndex(int[] channelIndices)
    {
        this.channelIndexR = channelIndices[0];
        this.channelIndexG = channelIndices[1];
        this.channelIndexB = channelIndices[2];
        return this;   
    }
    
    @Override
    public BufferedImage render(Array<?> array, DisplaySettings displaySettings)
    {
        // check and cast array element class
        if (!array.elementInstanceOf(Vector.class))
        {
            throw new RuntimeException("Requires an array with vector element type, not " + array.elementClass().getName());
        }
        @SuppressWarnings({ "rawtypes", "unchecked" })
        VectorArray<?,?> vectorArray = VectorArray.wrap((Array<Vector>) array);
        int nc = vectorArray.channelCount();
        int requiredChannelCount = Math.max(Math.max(this.channelIndexR, this.channelIndexG), this.channelIndexB);
        if (nc < requiredChannelCount)
        {
            throw new RuntimeException("Requires a vector array with at lest "
                    + requiredChannelCount + " channels, found only " + nc);
        }
        
        // retrieve the image arrays associated to each color channel
        ScalarArray<?> channelRed = vectorArray.channel(this.channelIndexR);
        ScalarArray<?> channelGreen = vectorArray.channel(this.channelIndexG);
        ScalarArray<?> channelBlue = vectorArray.channel(this.channelIndexB);
        double[] rangeRed = displaySettings.getDisplayRange(channelIndexR);
        double[] rangeGreen = displaySettings.getDisplayRange(channelIndexG);
        double[] rangeBlue = displaySettings.getDisplayRange(channelIndexB);
        
        // retrieve array size
        int sizeX = array.size(0);
        int sizeY = array.size(1);
        
        BufferedImage bufImg = new BufferedImage(sizeX, sizeY, BufferedImage.TYPE_INT_RGB);
        WritableRaster raster = bufImg.getRaster();
        
        int[] pos = new int[2];
        for (int y = 0; y < sizeY; y++)
        {
            pos[1] = y;
            for (int x = 0; x < sizeX; x++)
            {
                pos[0] = x;
                
                int r = clampToUInt8(channelRed.getValue(pos), rangeRed);
                int g = clampToUInt8(channelGreen.getValue(pos), rangeGreen);
                int b = clampToUInt8(channelBlue.getValue(pos), rangeBlue);
                raster.setSample(x, y, 0, r);
                raster.setSample(x, y, 1, g);
                raster.setSample(x, y, 2, b);
            }
        }
        
        return bufImg;
    }
    
    private static final int clampToUInt8(double value, double[] range)
    {
        return (int) (255 * (value - range[0]) / (range[1] - range[0]));
    }
    
    @Override
    public MultiChannelImageRGB8Renderer duplicate()
    {
        return new MultiChannelImageRGB8Renderer(this.channelIndexR, this.channelIndexG, this.channelIndexB);
    }
}
