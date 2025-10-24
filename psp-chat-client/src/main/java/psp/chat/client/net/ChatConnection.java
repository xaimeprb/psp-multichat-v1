package psp.chat.client.net;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

/**
 * Conexión de red del cliente:
 *  - Conectar (host, puerto, nick)
 *  - Hilo lector que envía líneas
 * @author xaime
 * @since 23/10/2025
 */
public final class ChatConnection {
    
    private final String host;
    private final int puerto;
    private Socket socket;
    private PrintWriter pw;
    private BufferedReader br;
    private volatile boolean running = false;
    
    public ChatConnection(String host, int puerto) {
        
        this.host = host;
        this.puerto = puerto;
        
    }
    
    public void conectar(String helloNickName, Consumer<String> onLine, Runnable onClose) throws IOException {
        
        this.socket = new Socket(host, puerto);
        this.pw = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true); // Activar autoFlush, así con cada println() vaciamosel buffer
        this.br = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.running = true;
        
        if (helloNickName != null && !helloNickName.isBlank()) {
            
            pw.println("HELLO|" + helloNickName.trim());
            pw.flush(); // Redundante con autoFlush
            
        }
        
        Thread lector = new Thread(() -> {
            
            try {
                
                String linea;
                
                while (running && (linea = br.readLine()) != null) {
                    
                    String finalLinea = linea;
                    SwingUtilities.invokeLater(() -> onLine.accept(finalLinea));
                    
                }
                
            } catch (IOException ignored) {
                
            } finally {
                
                running = false;
                SwingUtilities.invokeLater(onClose);
                try { close(); } catch (IOException ignored) {}
            }
            
        }, "chat-lector");
        
        lector.start();
        
    }
    
    public synchronized void sendLine(String linea) {
        
        if (pw != null) { 
            
            pw.println(linea);
            pw.flush(); // Doble defensa autoFlush
        
        }
            
    }

    public synchronized boolean isRunning() {
        
        return running && socket != null && socket.isConnected() && !socket.isClosed();
        
    }

    public synchronized void close() throws IOException {
        
        running = false;
        
        if (pw != null) { 
            
            pw.flush();
            
        }
        
        if (socket != null && !socket.isClosed()) {
            
            socket.close();
            
        }
    }
    
}
