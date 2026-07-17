/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package examenpractico;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author isaiv
 */
// Clase encargada de encriptar y desencriptar texto usando un mapa de caracteres
public class Encriptador {
// Recorre el texto y reemplaza cada carácter según el mapa y si no está mapeado, lo deja igual
    public static String encriptar(String texto, Map<Character, Character> mapa) {
        if (texto == null) return "";
        StringBuilder resultado = new StringBuilder();
        for (char c : texto.toCharArray()) {
            resultado.append(mapa.getOrDefault(c, c));
        }
        return resultado.toString();
    }
// Invierte el mapa (cifrado -> original) y lo usa para recuperar el texto original
    public static String desencriptar(String textoCifrado, Map<Character, Character> mapa) {
        if (textoCifrado == null) return "";

        Map<Character, Character> mapaInverso = new HashMap<>();
        for (Map.Entry<Character, Character> entrada : mapa.entrySet()) {
            mapaInverso.put(entrada.getValue(), entrada.getKey());
        }

        StringBuilder resultado = new StringBuilder();
        for (char c : textoCifrado.toCharArray()) {
            resultado.append(mapaInverso.getOrDefault(c, c));
        }
        return resultado.toString();
    }

}
