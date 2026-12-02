package imago.image.render;

import net.sci.array.Array;
import net.sci.array.numeric.Scalar;
import net.sci.array.numeric.ScalarArray;
import net.sci.array.numeric.ScalarArray2D;

public class DefaultIntensityImageRenderer extends IndexedColorMapImageRenderer
{
    /**
     * Default empty constructor.
     */
    public DefaultIntensityImageRenderer()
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


    @Override
    public IndexedColorMapImageRenderer duplicate()
    {
        return new DefaultIntensityImageRenderer();
    }
}
