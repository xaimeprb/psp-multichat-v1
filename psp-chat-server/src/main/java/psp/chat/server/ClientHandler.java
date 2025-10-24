package psp.chat.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Hilo dedicado a leer líneas del cliente y procesarlas
 * @author xaime
 */
public final class ClientHandler implements Runnable {
    
    private final Servidor servidor;
    private final Cliente cliente;
    
    public ClientHandler(Servidor servidor, Cliente cliente) {
        
        this.servidor = servidor;
        this.cliente = cliente;
        
    }
    
    @Override
    public void run() {
        
        try(BufferedReader bf = new BufferedReader(new InputStreamReader(cliente.getSocket().getInputStream(), StandardCharsets.UTF_8))) {
            
            String linea;
            
            while ((linea = bf.readLine()) != null) {
                
                linea = linea.strip(); // Elimina todos los caracteres de espacio en blanco Unicode, eliminando también tabulaciones o saltos de línea
                
                if (linea.isEmpty()) {
                    
                    continue;
                    
                }
                
                if (linea.startsWith("HELLO|")) {
                    
                    String nickName = linea.substring("HELLO|".length()).strip();
                    
                    if (!nickName.isEmpty()) {
                        
                        cliente.setNickName(nickName);
                        Servidor.log("Nick de " + cliente.getIp() + " -> " + nickName);
                        
                    }
                    
                    continue;
                    
                }
                
                if (linea.startsWith("MSG|")) {
                    
                    String texto = limpia(linea.substring("MSG|".length()).strip());
                    
                    if (!texto.isEmpty()) {
                        
                        String prefijo = "[" + cliente.nickOrIp() + "] ";
                        servidor.broadcast(prefijo + texto);
                        
                    }
                    
                }
                
            }
            
        } catch (IOException ignored) { 
        
        } finally {
                
                try {
                
                    cliente.close();
                
                } catch (IOException ignored) { }
                
                servidor.eliminar(cliente);
                servidor.anunciarSalida(cliente);
                
        }
        
    }
    
    
    private String limpia(String s) {
        
        String limpio = s.replaceAll("\\p{Cntrl}", "");
        
        if (limpio.length() > 1024) {
            
            return limpio.substring(0, 1024);
            
        } else {
            
            return limpio;
            
        }
        
    }
    
}
