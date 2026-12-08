/**
 * 
 */
package imago.gui;

import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * A list of recurrent file filters.
 */
public class FileFilters
{
    public static final FileFilter TEXT = new FileNameExtensionFilter("Text files (*.txt)", "txt");
    
    public static final FileFilter CSV = new FileNameExtensionFilter("Coma separated values (*.csv)", "csv");
    
    public static final FileFilter JSON = new FileNameExtensionFilter("JSON files (*.json)", "json");
    

    /**
     * Private constructor to prevent instantiation.
     */
    private FileFilters()
    {   
    }
}
