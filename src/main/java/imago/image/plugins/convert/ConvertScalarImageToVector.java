/**
 * 
 */
package imago.image.plugins.convert;

import imago.gui.ImagoFrame;
import imago.gui.ImagoGui;
import imago.image.ImageFrame;
import imago.image.ImageHandle;
import imago.gui.FramePlugin;
import net.sci.array.Array;
import net.sci.array.numeric.Float64VectorArray;
import net.sci.array.numeric.Scalar;
import net.sci.array.numeric.ScalarArray;
import net.sci.array.numeric.ScalarArray3D;
import net.sci.array.numeric.VectorArray;
import net.sci.array.numeric.VectorArray2D;
import net.sci.image.Image;


/**
 * Converts a 3D (or more) image containing scalar data into a 2D (or ND-1)
 * image containing vector data, by converting the last dimension into channels.
 * 
 * @see ConvertVectorImageToScalar
 */
public class ConvertScalarImageToVector implements FramePlugin
{
    /**
     * Default empty constructor.
     */
    public ConvertScalarImageToVector()
    {
        super();
    }

    /*
     * (non-Javadoc)
     * 
     * @see
     * java.awt.event.ActionListener#actionPerformed(java.awt.event.ActionEvent)
     */
    @Override
    public void run(ImagoFrame frame, String args)
    {
        // get current frame
        ImageHandle doc = ((ImageFrame) frame).getImageHandle();
        Image image = doc.getImage();

        if (image == null)
        {
            return;
        }
        Array<?> array = image.getData();
        if (array == null)
        {
            return;
        }
        if (!array.elementInstanceOf(Scalar.class))
        {
            ImagoGui.showErrorDialog(frame, "Requires an image containing scalar elements, not "
                    + array.elementClass().getName(), "Data Type Error");
            return;
        }
        
        @SuppressWarnings({ "unchecked", "rawtypes" })
        VectorArray<?, ?> vectArray = convertScalarArray(ScalarArray.wrap((Array<Scalar>) array));
        
        // create the image corresponding to channels concatenation
        Image result = new Image(vectArray, image);
        result.setName(image.getName() + "-vector");

        // add the image document to GUI
        ImageFrame.create(result, frame);
    }
    
    private VectorArray<?, ?> convertScalarArray(ScalarArray<?> array)
    {
        // for 3D arrays, calls dedicated method
        if (array.ndims() == 3)
        {
            return VectorArray2D.fromStack(ScalarArray3D.wrap(array));
        }

        // dimensions of input array
        int nd = array.ndims();
        int[] dims = array.shape();
        int nChannels = dims[nd - 1];

        // create result array
        int[] dims2 = new int[nd - 1];
        System.arraycopy(dims, 0, dims2, 0, nd - 1);
        Float64VectorArray res = Float64VectorArray.create(dims2, nChannels);

        // iterate over positions of result array
        int[] pos0 = new int[nd];
        for (int[] pos : res.positions())
        {
            System.arraycopy(pos, 0, pos0, 0, nd-1);

            for (int c = 0; c < nChannels; c++)
            {
                pos0[nd-1] = c;
                res.setValue(pos, c, array.getValue(pos0));
            }
        }

        return res;
    }
}
