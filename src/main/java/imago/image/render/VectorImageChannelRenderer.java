package imago.image.render;

import net.sci.array.Array;
import net.sci.array.numeric.ScalarArray2D;
import net.sci.array.numeric.Vector;
import net.sci.array.numeric.VectorArray;

public class VectorImageChannelRenderer extends IndexedColorMapImageRenderer
{
    int channelIndex;
    
    /**
     * default empty constructor.
     */
    public VectorImageChannelRenderer()
    {
        this.channelIndex = 0;
    }
    
    public int getChannelIndex()
    {
        return this.channelIndex;
    }
    
    public VectorImageChannelRenderer setChannelIndex(int channelIndex)
    {
        this.channelIndex = channelIndex;  
        return this;   
    }
    
    @Override
    public VectorImageChannelRenderer duplicate()
    {
        return new VectorImageChannelRenderer().setChannelIndex(this.channelIndex);
    }

    @Override
    @SuppressWarnings("unchecked")
    public ScalarArray2D<?> computeRenderableArray(Array<?> array)
    {
        if (!array.elementInstanceOf(Vector.class))
        {
            throw new RuntimeException("Vector images must contain Vector image data");
        }
        @SuppressWarnings({ "rawtypes" })
        VectorArray vectorArray = VectorArray.wrap((Array<? extends Vector>) array);
        return ScalarArray2D.wrapScalar2d(vectorArray.channel(channelIndex));
    }
}
