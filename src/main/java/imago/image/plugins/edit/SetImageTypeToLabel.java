/**
 * 
 */
package imago.image.plugins.edit;

import imago.gui.FramePlugin;
import imago.gui.ImagoFrame;
import imago.gui.ImagoGui;
import imago.image.ImageDataRenderer;
import imago.image.ImageFrame;
import imago.image.ImageFrameMenuBuilder;
import imago.image.ImageHandle;
import imago.image.ImageViewer;
import imago.image.render.LabelMapImageRenderer;
import net.sci.array.Array;
import net.sci.array.binary.BinaryArray;
import net.sci.array.numeric.Int;
import net.sci.array.numeric.IntArray;
import net.sci.image.Image;
import net.sci.image.ImageType;


/**
 * Changes type of current image to LABEL.
 * 
 * @author David Legland
 *
 */
public class SetImageTypeToLabel implements FramePlugin
{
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
        ImageFrame imageFrame = (ImageFrame) frame;
        ImageViewer viewer = imageFrame.getImageViewer();
        ImageHandle handle = imageFrame.getImageHandle();
        Image image = handle.getImage();

        if (image == null)
        { 
            return; 
        }
        Array<?> array = image.getData();
        if (array == null)
        {
            return;
        }
        if (!array.elementInstanceOf(Int.class))
        {
            ImagoGui.showErrorDialog(frame, "Requires a image containing int values, not " + array.elementClass().getName(), "Data Type Error");
            return;
        }

        // update type
        image.setType(ImageType.LABEL);

        // recompute display range to ensure labels are displayed with full colormap range
        int[] minMax = array instanceof BinaryArray ? new int[] {0, 1} : ((IntArray<?>) array).intRange();
        double[] displayRange = new double[] {0, minMax[1]};
        image.getDisplaySettings().setDisplayRange(displayRange);
        viewer.getDisplaySettings().setDisplayRange(displayRange);
        
        // update image renderer
        LabelMapImageRenderer renderer = (LabelMapImageRenderer) ImageDataRenderer.createRenderer(image);
        viewer.setRenderer(renderer);
        viewer.setDisplaySettings(image.getDisplaySettings().duplicate());
//        viewer.getDisplaySettings().setBackgroundColor(renderer.getBackgroundColor());

        // notify changes
        handle.notifyImageHandleChange(ImageHandle.Event.IMAGE_MASK | ImageHandle.Event.CHANGE_MASK);
        
        // need to refresh GUI menu
        new ImageFrameMenuBuilder(imageFrame).setupMenuBar();
        imageFrame.updateTitle();
        frame.getWidget().validate();
    }
}
