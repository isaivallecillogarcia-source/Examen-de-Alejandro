/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package examenpractico;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

/**
 *
 * @author isaiv
 */
public class Interfaz extends javax.swing.JFrame {
private DefaultTableModel modeloTabla;
    private Map<Character, Character> configuracionActual;
    
   
    private final String RUTA_CONFIG = new java.io.File("config.txt").getAbsolutePath();

    public Interfaz() {
        
        initComponents();
        
        // Configuraciones iniciales y de diseño adicionales
        setTitle("Sistema de Encriptación de Frases");
        setLocationRelativeTo(null);
        
        
        configurarModeloTabla();
        
        
        BaseDatos.inicializarTablas();
        cargarConfiguracionArchivo();
        actualizarTabla();
        
        
        conectarEventosBotones();
    }

    private void configurarModeloTabla() {
        String[] columnas = {"ID", "Frase Original", "Frase Encriptada", "ID Config", "Fecha de Registro"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablafrases.setModel(modeloTabla);
    }

    private void conectarEventosBotones() {
        // Conecta el botón "Recargar config.txt" (btnCargarConfig)
        btnCargarConfig.addActionListener(e -> cargarConfiguracionArchivo());

        // Conecta el botón "Encriptar y Guardar" (btnEncriptar)
        btnEncriptar.addActionListener(e -> ejecutarEncriptacion());

        // Conecta el botón de abajo "Desencriptar seleccionado" (jButton1)
        jButton1.addActionListener(e -> ejecutarDesencriptacionSeleccionado());
    }

    private void cargarConfiguracionArchivo() {
        try {
          
            configuracionActual = ArchivoConfig.cargarConfiguracion(RUTA_CONFIG);
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<Character, Character> entrada : configuracionActual.entrySet()) {
                sb.append("'").append(entrada.getKey()).append("' ➜ '").append(entrada.getValue()).append("'\n");
            }
            
            jTextArea1.setText(sb.toString());
        } catch (IOException e) {
            
            try {
                String rutaAlternativa = new java.io.File("config").getAbsolutePath();
                configuracionActual = ArchivoConfig.cargarConfiguracion(rutaAlternativa);
                StringBuilder sb = new StringBuilder();
                for (Map.Entry<Character, Character> entrada : configuracionActual.entrySet()) {
                    sb.append("'").append(entrada.getKey()).append("' ➜ '").append(entrada.getValue()).append("'\n");
                }
                jTextArea1.setText(sb.toString());
            } catch (IOException ex) {
                
                JOptionPane.showMessageDialog(this, 
                        "Error al cargar la configuración: " + e.getMessage() + 
                        "\nAsegúrese de que el archivo 'config.txt' exista en el directorio raíz:\n" + RUTA_CONFIG, 
                        "Error de Configuración", JOptionPane.ERROR_MESSAGE);
                jTextArea1.setText("[Sin Configuración Cargada]");
            }
        }
    }

    private void ejecutarEncriptacion() {
        if (configuracionActual == null || configuracionActual.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay una configuración válida cargada para encriptar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }


        String original = txtEntrada.getText().trim();
        if (original.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, ingrese una frase para encriptar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // --- Detecta caracteres sin mapeo 
        StringBuilder caracteresNoMapeados = new StringBuilder();
        for (char c : original.toCharArray()) {
            if (!configuracionActual.containsKey(c) && c != ' ') { 
                if (caracteresNoMapeados.indexOf(String.valueOf(c)) == -1) {
                    caracteresNoMapeados.append("'").append(c).append("' ");
                }
            }
        }

        if (caracteresNoMapeados.length() > 0) {
            int respuesta = JOptionPane.showConfirmDialog(this, 
                    "Atención: Los siguientes caracteres de tu texto no tienen un mapeo de encriptación:\n" 
                    + caracteresNoMapeados.toString() + "\n\n¿Deseas continuar de todas formas?", 
                    "Caracteres sin Mapeo", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
            if (respuesta != JOptionPane.YES_OPTION) {
                return; 
            }
        }
        String encriptado = Encriptador.encriptar(original, configuracionActual);
        
        
        jTextArea2.setText(encriptado);

        try {
            BaseDatos.guardarConfiguracionYFrase(original, encriptado, configuracionActual);
            JOptionPane.showMessageDialog(this, "Frase encriptada y mapeo persistido exitosamente en SQLite.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            txtEntrada.setText("");
            actualizarTabla();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error de base de datos al guardar: " + e.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ejecutarDesencriptacionSeleccionado() {
       
        int filaSeleccionada = tablafrases.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un registro de la tabla inferior para desencriptar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int grupoConfigId = (int) modeloTabla.getValueAt(filaSeleccionada, 3);
        String textoEncriptado = (String) modeloTabla.getValueAt(filaSeleccionada, 2);

        try {
            Map<Character, Character> mapConfigHistorico = BaseDatos.obtenerConfiguracionPorGrupo(grupoConfigId);
            
            if (mapConfigHistorico.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No se encontró el mapa de cifrado histórico para este registro.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String desencriptado = Encriptador.desencriptar(textoEncriptado, mapConfigHistorico);
            
            JOptionPane.showMessageDialog(this, 
                    "Texto Encriptado: " + textoEncriptado + "\n" +
                    "Texto Desencriptado: " + desencriptado, 
                    "Resultado de Desencriptación Histórica", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al recuperar los datos de configuración: " + e.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarTabla() {
        modeloTabla.setRowCount(0);
        String query = "SELECT id, texto_original, texto_encriptado, grupo_config_id, fecha FROM Frases ORDER BY id DESC";
        
        try (Connection conn = BaseDatos.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Object[] fila = {
                    rs.getInt("id"),
                    rs.getString("texto_original"),
                    rs.getString("texto_encriptado"),
                    rs.getInt("grupo_config_id"),
                    rs.getString("fecha")
                };
                modeloTabla.addRow(fila);
            }
        } catch (SQLException e) {
            System.err.println("Error al poblar la tabla: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Interfaz().setVisible(true));
    }


   

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtEntrada = new javax.swing.JTextArea();
        jLabel2 = new javax.swing.JLabel();
        txtConfig = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        btnCargarConfig = new javax.swing.JButton();
        btnEncriptar = new javax.swing.JButton();
        txtResultado = new javax.swing.JScrollPane();
        jTextArea2 = new javax.swing.JTextArea();
        jLabel3 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tablafrases = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Ingrese su frase:");

        txtEntrada.setColumns(20);
        txtEntrada.setRows(5);
        jScrollPane1.setViewportView(txtEntrada);

        jLabel2.setText("Configuracion Activa");

        jTextArea1.setEditable(false);
        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        txtConfig.setViewportView(jTextArea1);

        btnCargarConfig.setText("Recargar config.txt");
        btnCargarConfig.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCargarConfigActionPerformed(evt);
            }
        });

        btnEncriptar.setText("Encriptar y Guardar");
        btnEncriptar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEncriptarActionPerformed(evt);
            }
        });

        jTextArea2.setEditable(false);
        jTextArea2.setColumns(20);
        jTextArea2.setRows(5);
        txtResultado.setViewportView(jTextArea2);

        jLabel3.setText("Historial de frases guardadas:");

        tablafrases.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Frase Original", "Frase Encriptada", "ID config.", "Fecha"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tablafrases);

        jButton1.setText("Desencriptar seleccionado");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jLabel4.setText("Resultado");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnEncriptar))
                            .addComponent(txtResultado, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(50, 50, 50)
                                .addComponent(jLabel2)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtConfig, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(138, 138, 138))))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 518, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCargarConfig)
                .addGap(169, 169, 169))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnEncriptar))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(txtResultado, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(txtConfig, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCargarConfig)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 60, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jButton1, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCargarConfigActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarConfigActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCargarConfigActionPerformed

    private void btnEncriptarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEncriptarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEncriptarActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCargarConfig;
    private javax.swing.JButton btnEncriptar;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextArea jTextArea2;
    private javax.swing.JTable tablafrases;
    private javax.swing.JScrollPane txtConfig;
    private javax.swing.JTextArea txtEntrada;
    private javax.swing.JScrollPane txtResultado;
    // End of variables declaration//GEN-END:variables
}
