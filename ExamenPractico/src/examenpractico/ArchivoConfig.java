package examenpractico;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
// Clase encargada de leer y validar el archivo config.txt con los mapeos de encriptación
public class ArchivoConfig {
 // Lee el archivo línea por línea y arma un mapa Character->Character (original -> cifrado)
 // Lanza IOException si el archivo no existe o si alguna línea no tiene el formato "x,y"
    
    public static Map<Character, Character> cargarConfiguracion(String rutaArchivo) throws IOException {
        Map<Character, Character> mapa = new HashMap<>();
        File archivo = new File(rutaArchivo);

        if (!archivo.exists()) {
            throw new IOException("El archivo de configuración '" + rutaArchivo + "' no existe.");
        }

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = br.readLine()) != null) {
                numeroLinea++;
                linea = linea.trim();
                if (linea.isEmpty()) continue;

                String[] partes = linea.split(",");
                if (partes.length != 2 || partes[0].length() != 1 || partes[1].length() != 1) {
                    throw new IOException("Error de formato en línea " + numeroLinea + ": '" + linea + "'. Debe ser x,y");
                }

                char original = partes[0].charAt(0);
                char cifrado = partes[1].charAt(0);
                mapa.put(original, cifrado);
            }
        }
        return mapa;
    }
}