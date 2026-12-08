/**
 * 
 */
package imago.table.plugins.file;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

import imago.gui.FileFilters;
import imago.gui.FramePlugin;
import imago.gui.GenericDialog;
import imago.gui.ImagoFrame;
import imago.gui.ImagoGui;
import imago.table.TableFrame;
import net.sci.table.Table;
import net.sci.table.io.DelimitedTableReader;


/**
 * Opens a dialog to choose a table file, typically in CSV format, and opens the
 * selected file in a new image frame.
 * 
 * Provides also static methods to read data table from a file path.
 * 
 * @author dlegland
 */
public class OpenTable implements FramePlugin
{
    /**
     * Tries to open a data table from a file path given as a string, using the
     * specified frame to display potential errors or exceptions.
     * 
     * @param pathToFile
     *            the path to the file. Can also be the path to a resource
     *            within a jar.
     * @param frame
     *            the frame used to display error messages
     * @return the resulting Table instance, or null if an error occurred.
     */
    public static final Table readTable(String pathToFile, ImagoFrame frame)
    {
        // builds a "standard" CSV format table reader
        DelimitedTableReader reader = new DelimitedTableReader()
                .setDelimiters(",")
                .setReadHeader(true)
                .setReadRowNames(false);
        
        return readTable(pathToFile, reader, frame);
    }

    /**
     * Tries to open a data table from a file path given as a string, using the
     * specified frame to display potential errors or exceptions.
     * 
     * @param pathToFile
     *            the path to the file. Can also be the path to a resource
     *            within a jar.
     * @param reader
     *            an instance of delimited table reader containing the options
     *            necessary to parse text data
     * @param frame
     *            the frame used to display error messages
     * @return the resulting Table instance, or null if an error occurred.
     */
	public static final Table readTable(String pathToFile, DelimitedTableReader reader, ImagoFrame frame)
    {
        // First try to read the table from within the jar
        try (InputStream stream = OpenTable.class.getClassLoader().getResourceAsStream(pathToFile))
        {
            if (stream != null)
            {
                return reader.readTable(stream);
            }
        }
        catch(Exception ex)
        {
            // could not find within jar, so continue with local file system
        }
        
        // If table could not be found, try with more standard method
        try 
        {
            return reader.readTable(new File(pathToFile));
        }
        catch (FileNotFoundException ex)
        {
            // ex.printStackTrace(System.err);
            frame.showErrorDialog("Could not find the file: " + pathToFile);
        }
        catch (IOException ex)
        {
            ex.printStackTrace(System.err);
            ImagoGui.showExceptionDialog(frame, ex, "Table File Input Error");
        }
        
        return null;
    }

    /* (non-Javadoc)
	 * @see java.awt.event.ActionListener#actionPerformed(java.awt.event.ActionEvent)
	 */
	@Override
	public void run(ImagoFrame frame, String options)
	{
        // If options is given, use it to choose the file
        if (options != null && !options.isEmpty())
        {
            String fileName = FramePlugin.parseOptionsString(options).get("fileName");
            if (fileName != null)
            {
                Table table = readTable(fileName, frame);
                if (table == null) return;

                // setup meta-data
                table.setName(Path.of(fileName).getFileName().toString());

                // add the new frame to the GUI
                TableFrame.create(table, frame);
                return;
            }
        }

        // opens a dialog to choose the file
        File file = frame.getGui().chooseFileToOpen(frame, "Open Table", FileFilters.TEXT, FileFilters.CSV);
        if (file == null)
        {
            return;
        }
        
        // Check the chosen file is valid
        if (!file.isFile())
        {
            ImagoGui.showErrorDialog(frame,
                    "Could not find the selected file: " + file.getName(),
                    "Image I/O Error");
            return;
        }
        
        GenericDialog dlg = new GenericDialog(frame, "Table Options");
        dlg.addTextField("Delimiters", " \t");
        dlg.addCheckBox("Header", true);
        dlg.addNumericField("Skip lines", 0, 0);
        dlg.addCheckBox("Read Row Names", false);
        dlg.addCheckBox("Parse Double-Quotes", false);
        
        // wait for user input
        dlg.showDialog();
        if (dlg.getOutput() == GenericDialog.Output.CANCEL) 
        {
            return;
        }
        
        DelimitedTableReader reader = new DelimitedTableReader()
                .setDelimiters(dlg.getNextString())
                .setReadHeader(dlg.getNextBoolean())
                .setSkipLines((int) dlg.getNextNumber())
                .setReadRowNames(dlg.getNextBoolean())
                .setParseDoubleQuotes(dlg.getNextBoolean());
        reader.addAlgoListener(frame);
        
        // try reading the table
        Table table;
        long t0 = System.nanoTime();
        try
        {
            table = reader.readTable(file);
        }
        catch (Exception ex)
        {
            ex.printStackTrace(System.err);
            ImagoGui.showExceptionDialog(frame, ex, "Table I/O Error");
            return;
        }
        reader.removeAlgoListener(frame);
        
        table.setName(file.toPath().getFileName().toString());
        long t1 = System.nanoTime();
        frame.algoTerminated("Read Table", (t1 - t0) / 1_000_000.0);
        
        // add the new frame to the GUI
        TableFrame.create(table, frame);
    }
}
