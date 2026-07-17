/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package examenpractico;
import javax.swing.SwingUtilities;
/**
 *
 * @author isaiv
 */
// Clase principal del programa: arranca la aplicación
public class ExamenPractico {
    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(() -> {
            Interfaz ventana = new Interfaz();
            ventana.setVisible(true);
        });
    }
}

