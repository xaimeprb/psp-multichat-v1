package psp.chat.client.ui;


import javax.swing.*;
import java.awt.*;

/**
 * Ventana principal del cliente de chat.
 * Con CardLayout: conexión y chat.
 * @author xaime
 * @since 23/10/2025
 */
public final class VentanaChat extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    // Conexión
    JTextField tfHost = new JTextField("127.0.0.1");
    JTextField tfPuerto = new JTextField("5050");
    JTextField tfNick = new JTextField("");
    JButton btnConectar = new JButton("Conectar");

    // Chat
    JTextArea taChat = new JTextArea(20, 60);
    JTextField tfMensaje = new JTextField();
    JButton btnEnviar = new JButton("Enviar");
    JLabel lblEstado = new JLabel("Desconectado");

    private final ChatController controller = new ChatController(this);

    public VentanaChat() {
        super("PSP Chat v1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);

        root.add(creaPanelConexion(), "conn");
        root.add(creaPanelChat(), "chat");
        add(root, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
        cards.show(root, "conn");

        controller.inicializarEventos();
    }

    private JPanel creaPanelConexion() {
        var p = new JPanel(new GridBagLayout());
        var c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);
        c.fill = GridBagConstraints.HORIZONTAL;
        int y = 0;

        c.gridx = 0; c.gridy = y; p.add(new JLabel("Servidor (IP/Dominio):"), c);
        c.gridx = 1; c.gridy = y++; p.add(tfHost, c);

        c.gridx = 0; c.gridy = y; p.add(new JLabel("Puerto:"), c);
        c.gridx = 1; c.gridy = y++; p.add(tfPuerto, c);

        c.gridx = 0; c.gridy = y; p.add(new JLabel("Nick (opcional):"), c);
        c.gridx = 1; c.gridy = y++; p.add(tfNick, c);

        c.gridx = 0; c.gridy = y; c.gridwidth = 2; p.add(btnConectar, c);

        var wrap = new JPanel(new BorderLayout());
        wrap.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        wrap.add(p, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel creaPanelChat() {
        var p = new JPanel(new BorderLayout(5,5));
        taChat.setEditable(false);
        taChat.setLineWrap(true);
        taChat.setWrapStyleWord(true);
        var scroll = new JScrollPane(taChat, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        var abajo = new JPanel(new BorderLayout(5,5));
        abajo.add(tfMensaje, BorderLayout.CENTER);
        abajo.add(btnEnviar, BorderLayout.EAST);

        var norte = new JPanel(new BorderLayout());
        norte.add(lblEstado, BorderLayout.WEST);

        var wrap = new JPanel(new BorderLayout());
        wrap.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        wrap.add(norte, BorderLayout.NORTH);
        wrap.add(scroll, BorderLayout.CENTER);
        wrap.add(abajo, BorderLayout.SOUTH);

        p.add(wrap, BorderLayout.CENTER);
        return p;
    }

    // Navegación
    public void mostrarConexion() { cards.show(root, "conn"); }

    public void mostrarChat() {
        cards.show(root, "chat");
        getRootPane().setDefaultButton(btnEnviar);
        tfMensaje.requestFocusInWindow();
    }

    // Helpers públicos para lanzar con presets si hiciera falta
    public void presetConnection(String host, int port) {
        tfHost.setText(host);
        tfPuerto.setText(String.valueOf(port));
    }
    public void autoConnect() { btnConectar.doClick(); }
}