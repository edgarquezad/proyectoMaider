package Utils;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class GestorLogs {

    public static final Logger logger = Logger.getLogger("Aplicacion");

    static {
        try {
            FileHandler fh = new FileHandler("Aplicacion.log", true);
            SimpleFormatter formato = new SimpleFormatter();

            fh.setFormatter(formato);
            logger.addHandler(fh);

            logger.setLevel(Level.ALL);

        } catch (IOException e) {
            System.out.println("No se pudo crear el fichero de logs");
        }
    }
}
