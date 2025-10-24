package psp.chat.server;

/**
 * Punto de entrada del servidor del chat
 * Ejecuta un ServerSocket en el puerto que se le pasa por argumento
 * @author xaimeprb
 * @since 23/10/2025
 */
public final class ServerMain {
    
    public static void main(String[] args) {
        
        int puerto = 5050;
        
        if (args.length == 1) {
            
            try {
                
                puerto = Integer.parseInt(args[0]);
                
            } catch (NumberFormatException e) {
                
                e.getMessage();
                System.err.println("Puerto inválido, usando 5050");
                
            }
            
        }
        
        Servidor servidor = new Servidor(puerto);
        servidor.iniciar();
        
    }
    
}
