package psp.chat.client.ui;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import psp.chat.client.net.ChatConnection;

/**
 * Controlador que una UI y red
 * @author xaime
 * @since 23/10/2025
 */
public final class ChatController {

    private final VentanaChat v;
    private ChatConnection conn;

    public ChatController(VentanaChat ventana) { this.v = ventana; }

    public void inicializarEventos() {
        
        v.btnConectar.addActionListener(e -> conectar());
        
        v.btnEnviar.addActionListener(e -> enviar());

        v.tfMensaje.addKeyListener(new KeyAdapter() {
            
            @Override public void keyPressed(KeyEvent e) {
                
                if (e.getKeyCode() == KeyEvent.VK_ENTER) { 
                    
                    enviar(); 
                
                }
                
            }
            
        });
    }

    private void conectar() {
        
        String host = v.tfHost.getText().trim();
        String sp = v.tfPuerto.getText().trim();
        
        int puerto;
        
        try { 
            
            puerto = Integer.parseInt(sp); 
        
        }
        
        catch (NumberFormatException ex) {
            
            JOptionPane.showMessageDialog(v, "Puerto inválido", "Error", JOptionPane.ERROR_MESSAGE);
            return;
            
        }
        String nick = v.tfNick.getText().trim();

        this.conn = new ChatConnection(host, puerto);
        
        try {
            
            v.taChat.setText("");
            conn.conectar(nick, this::onLinea, this::onCierre);
            v.lblEstado.setText("Conectado a " + host + ":" + puerto);
            v.setTitle("PSP Chat v1.0 — " + host + ":" + puerto);
            v.mostrarChat();
            
        } catch (Exception ex) {
            
            JOptionPane.showMessageDialog(v, "No se pudo conectar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            
        }
    }

    private void enviar() {
        
        if (conn == null || !conn.isRunning()) {
            
            JOptionPane.showMessageDialog(v, "No estás conectado.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
            
        }
        
        String texto = v.tfMensaje.getText().trim();
        
        if (texto.isEmpty()) {
            
            return;
            
        }

        conn.sendLine("MSG|" + texto);
        v.tfMensaje.setText("");
        
    }

    private void onLinea(String linea) {
        
        if (linea.startsWith("FROM|")) {
            
            var resto = linea.substring("FROM|".length());
            int pipe = resto.indexOf('|');
            
            if (pipe > 0) {
                
                var remitente = resto.substring(0, pipe);
                var texto = resto.substring(pipe + 1);
                v.taChat.append("[" + remitente + "] " + texto + "\n");
                
            } else {
                
                v.taChat.append(linea + "\n");
                
            }
            
            autoScroll(); return;
            
        }
        
        if (linea.startsWith("SYS|")) {
            
            String resto = linea.substring("SYS|".length());
            v.taChat.append("* " + resto + "\n");
            autoScroll();
            
            return;
            
        }
        
        v.taChat.append(linea + "\n");
        autoScroll();
        
    }

    private void onCierre() {
        
        v.lblEstado.setText("Desconectado");
        v.setTitle("PSP Chat v1.0");
        v.mostrarConexion();
        
    }

    private void autoScroll() {
        
        var area = v.taChat;
        area.setCaretPosition(area.getDocument().getLength());
        
    }
}

