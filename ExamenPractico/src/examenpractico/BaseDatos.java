/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package examenpractico;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
/**
 *
 * @author isaiv
 */
// Clase encargada de toda la conexión y manejo de la base de datos SQLite
public class BaseDatos {
    // Ruta/URL de conexión a la base de datos SQLite
    private static final String URL = "jdbc:sqlite:encriptador.db";

// Abre y devuelve una conexión a la base de datos, cargando el driver de SQLite
    public static Connection conectar() throws SQLException {
        
String url = "jdbc:sqlite:encriptador.db";
    try {
        Class.forName("org.sqlite.JDBC");
    } catch (ClassNotFoundException e) {
        System.err.println("Driver no encontrado: " + e.getMessage());
    }
    return DriverManager.getConnection(url);
    }
// Crea las tablas Frases y ConfiguracionEncriptacion si no existen todavía
    public static void inicializarTablas() {
      
    String sqlConfig = "CREATE TABLE IF NOT EXISTS ConfiguracionEncriptacion (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "grupo_id INTEGER, " +
            "original CHAR, " +           
            "cifrado CHAR, " +             
            "fecha DATETIME DEFAULT CURRENT_TIMESTAMP" +
            ");";

    String sqlFrases = "CREATE TABLE IF NOT EXISTS Frases (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "texto_original TEXT, " +
            "texto_encriptado TEXT, " +
            "grupo_config_id INTEGER, " +
            "fecha DATETIME DEFAULT CURRENT_TIMESTAMP" +
            ");";

    try (Connection conn = conectar();
         Statement stmt = conn.createStatement()) {
        stmt.execute(sqlConfig);
        stmt.execute(sqlFrases);
    } catch (SQLException e) {
        System.err.println("Error al inicializar la base de datos: " + e.getMessage());
    }
}
    
// Guarda en una sola transacción: el mapeo de caracteres usado (con un grupo_id nuevo)
// y la frase encriptada asociada a ese grupo_id, para mantener el historial correcto
    public static int guardarConfiguracionYFrase(String original, String encriptado, Map<Character, Character> mapa) throws SQLException {
        Connection conn = null;
        PreparedStatement psConfig = null;
        PreparedStatement psFrase = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = conectar();
            conn.setAutoCommit(false); 
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT IFNULL(MAX(grupo_id), 0) + 1 AS proximo_id FROM ConfiguracionEncriptacion");
            int grupoId = 1;
            if (rs.next()) {
                grupoId = rs.getInt("proximo_id");
            }

        
            String sqlInsertConfig = "INSERT INTO ConfiguracionEncriptacion (grupo_id, original, cifrado) VALUES (?, ?, ?)";
            psConfig = conn.prepareStatement(sqlInsertConfig);
            for (Map.Entry<Character, Character> entrada : mapa.entrySet()) {
                psConfig.setInt(1, grupoId);
                psConfig.setString(2, String.valueOf(entrada.getKey()));
                psConfig.setString(3, String.valueOf(entrada.getValue()));
                psConfig.addBatch();
            }
            psConfig.executeBatch();

            
            String sqlInsertFrase = "INSERT INTO Frases (texto_original, texto_encriptado, grupo_config_id) VALUES (?, ?, ?)";
            psFrase = conn.prepareStatement(sqlInsertFrase);
            psFrase.setString(1, original);
            psFrase.setString(2, encriptado);
            psFrase.setInt(3, grupoId);
            psFrase.executeUpdate();

            conn.commit();
            return grupoId;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (psConfig != null) psConfig.close();
            if (psFrase != null) psFrase.close();
            if (conn != null) conn.close();
        }
    }
// Recupera el mapa de caracteres que se usó en un grupo_id específico (para desencriptar frases viejas)
    public static Map<Character, Character> obtenerConfiguracionPorGrupo(int grupoId) throws SQLException {
        Map<Character, Character> mapa = new HashMap<>();
        String sql = "SELECT original, cifrado FROM ConfiguracionEncriptacion WHERE grupo_id = ?";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, grupoId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String orig = rs.getString("original");
                    String cifr = rs.getString("cifrado");
                    if (orig != null && cifr != null && !orig.isEmpty() && !cifr.isEmpty()) {
                        mapa.put(orig.charAt(0), cifr.charAt(0));
                    }
                }
            }
        }
        return mapa;
    }
}
