package imago.image.render;

import imago.image.ImageDataRenderer;
import net.sci.array.Array;
import net.sci.array.numeric.ScalarArray2D;
import net.sci.array.numeric.Vector;
import net.sci.array.numeric.VectorArray;

public class VectorImageNormRenderer extends IndexedColorMapImageRenderer
{
    /**
     * Default empty constructor.
     */
    public VectorImageNormRenderer()
    {
    }

    @Override
    public ImageDataRenderer duplicate()
    {
        return new VectorImageNormRenderer();
    }

    @Override
    public ScalarArray2D<?> computeRenderableArray(Array<?> array)
    {
        if (!array.elementInstanceOf(Vector.class))
        {
            throw new RuntimeException("Vector images must contain Vector image data");
        }
        @SuppressWarnings({ "unchecked", "rawtypes" })
        ScalarArray2D<?> norm = ScalarArray2D.wrapScalar2d(VectorArray.norm(VectorArray.wrap((Array<? extends Vector>) array)));
        return norm;
    }
}
