package psp.chat.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Servidor bloqueante
 *  - El hilo principal usa accept() y se bloquea esperando clientes
 *  - Por cada conexión se crea un hilo ClientHandler que lee mensajes del cliente
 *  - Cada mensaje recibido se reenvía (broadcast) a todos los clientes conectados
 * Modelo con un hilo principal + un hilo por cliente
 * @author xaime
 * @since 23/10/2025
 */
public final class Servidor {
    
    private final int puerto;
    private ServerSocket serverSocket;
    private final List<Cliente> clientes = new CopyOnWriteArrayList();
    private volatile boolean activo = true;
    
    public Servidor(int puerto) {
        
        this.puerto = puerto;
        
    }
    
    /**
     * Inicia el servidor y acepta conexiones mientras esté activo
     */
    public void iniciar() {
        
        try (ServerSocket ss = new ServerSocket(puerto)) {
            
            this.serverSocket = ss;
            log("Servidor escuchando en el puerto " + puerto);
            
            while(activo) {
                
                try {
                    
                    Socket socket = ss.accept();
                    Cliente cliente = new Cliente(socket);
                    clientes.add(cliente);
                    anunciarEntrada(cliente);
                    
                    ClientHandler handler = new ClientHandler(this, cliente);
                    
                    new Thread(handler, "client-" + cliente.getIp()).start();
                    
                } catch (IOException e) {
                    
                    if (activo) {
                        
                        log("Error aceptando cliente: " + e.getMessage());
                        
                    }
                    
                }
                
            }
            
        } catch (IOException e) {
            
            log("Error aceptando cliente: " + e.getMessage());
            
        } finally {
            
            detener();
            
        }
    
    }
    
    /**
     * Envía un mensaje a todos los clientes conectados
     * @param linea 
     */
    public void broadcast(String linea) {
        
        for (Cliente cliente : clientes) {
        
            cliente.enviarLinea(linea);
        
        }
                
    }

    /**
     * Elimina un cliente de la lista activa
     * @param cliente
     */
    public void eliminar(Cliente cliente) {
        
        clientes.remove(cliente);
    
    }

    /**
     * Anuncia la entrada de un cliente
     * @param cliente 
     */
    private void anunciarEntrada(Cliente cliente) {
        
        broadcast("SYS|" + cliente.getIp() + "|joined");
        log("Conectado: " + cliente.getIp());
        
    }

    /**
     * Anuncia la desconexión de un cliente
     * @param cliente 
     */
    public void anunciarSalida(Cliente cliente) {
            
        broadcast("SYS|" + cliente.getIp() + "|left");
        log("Desconectado: " + cliente.getIp());
        
    }
    
    /**
     * Detiene el servidor de manera controlada
     */
    public void detener() {
        
        activo = false;
        
        try {
            
            if (serverSocket != null && !serverSocket.isClosed()) {
                
                serverSocket.close();
                
            }
            
        } catch (IOException e) {
            
            log("Error al cerrar el servidor: "  + e.getMessage());
            
        }
        
        for (Cliente cliente : clientes) {
            
            try {
                
                cliente.close();
                
            } catch (IOException ignored) { }
            
        }
        
        clientes.clear();
        
        log("Servidor detenido");
        
    }

    /**
     * Imprime mensajes en consola con prefijo [SERVER]
     * @param string
     */
    static void log(String string) { 
        
        System.out.println("[SERVER] " + string);
    
    }

    
}