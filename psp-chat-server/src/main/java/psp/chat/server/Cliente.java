package psp.chat.server;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Representa el estado de un cliente conectado en el servidor
 * Utiliza Socket + PrintWriter para enviar líneas
 * IP + Nickname
 * @author xaime
 * @since 23/10/2025
 */
public final class Cliente {
    
    private final Socket socket;
    private final PrintWriter pw;
    private final String ip;
    private String nickName;
    
    public Cliente(Socket socket) throws IOException {
        
        this.socket = socket;
        // Vacía el buffer automáticamente para que los mensajes no se queden "atascados"
        this.pw = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true); // autoFlush = true
        InetAddress addr = socket.getInetAddress(); // Pide al socket la dirección del extremo remoto (IP con quien nos conectamos)
        
        if (addr != null) {
            
            this.ip = addr.getHostAddress();
            
        } else {
            
            this.ip = "desconocido"; // Si no está conectado
            
        }
        
    }
    
    public Socket getSocket() {
        return socket;
    }

    public String getIp() {
        return ip;
    }
    
    public synchronized void setNickName(String nickName) {
        
        this.nickName = nickName;
        
    }
    
    public synchronized String nickOrIp() {
        
        if (nickName == null || nickName.isBlank()) {
            
            return ip;
            
        } else {
            
            return nickName;
            
        }
        
    }
    
    public synchronized void enviarLinea(String linea) {
        
        pw.println(linea);
        
        if (pw.checkError()) {
            
            // Si hay error de E/S, cerramos el socket
            try {
                
                socket.close();
                
            } catch (IOException ignored) { }
            
        }
        
    }
    
    public void close() throws IOException {
        
        try {
            
            pw.flush();
            
        } catch (Exception ignored) {
            
            socket.close();
            
        }
        
    }
    
}
