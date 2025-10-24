package psp.chat.client;

import javax.swing.SwingUtilities;
import psp.chat.client.ui.VentanaChat;

/**
 * Punto de entrada del cliente
 * @author xaime
 * @since 23/10/2025
 */
public class ClienteMain {
    
    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(() -> {
        
            VentanaChat vc = new VentanaChat();
            vc.setVisible(true);
        
        });
        
    }
    
}
