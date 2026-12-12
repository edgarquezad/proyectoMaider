package Modelo;

import Utils.GestorLogs;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.logging.Level;

public class HiloCliente implements Runnable {

    private Socket cliente;
    private PublicKey publicKey;
    private PrivateKey privateKey;
    private GestorDeUsuarios gestorDeUsuarios;

    public HiloCliente(Socket cliente, PublicKey publicKey, PrivateKey privateKey, GestorDeUsuarios gestorDeUsuarios) {
        this.cliente = cliente;
        this.publicKey = publicKey;
        this.privateKey = privateKey;
        this.gestorDeUsuarios = gestorDeUsuarios;
    }

    @Override
    public void run() {

        try {
            // Flujo para enviar información
            ObjectOutputStream out = new ObjectOutputStream(cliente.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(cliente.getInputStream());

            // Recibimos el mensaje
            String mensaje = in.readObject().toString();
            GestorLogs.logger.log(Level.INFO, "Mensaje recibido " + mensaje);


            // Enviamos una respuesta
            out.writeObject("Bienvenido al servidor de subastas");
            out.flush();

            // si se registra o inicia session
            while (!cliente.isClosed()) {
                int opciones = (int) in.readObject();
                if (opciones == 1) {
                    Usuario usuario = (Usuario) in.readObject();
                    boolean ok = gestorDeUsuarios.registrarUsuario(usuario);
                    if (ok) {
                        out.writeObject("Usuario registrado con exito");


                    } else {
                        out.writeObject("Usuario no se ha podido registrar");

                    }
                    out.flush();


                } else if (opciones == 2) {
                    Usuario usuario = (Usuario) in.readObject();
                    boolean ok = gestorDeUsuarios.validarUsuario(usuario.getUsuario(), usuario.getPassword());
                    if (ok) {
                        out.writeObject("Bienvenido: " + usuario.getUsuario());
                    } else {
                        out.writeObject("Usuario o contraseña no existen o no son correctos");
                    }
                    out.flush();

                } else if (opciones == 0) {
                    out.writeObject("conexion con el servidor cerrada");
                    out.flush();
                    break;
                }

            }
            // Cerramos la conexión
            cliente.close();

        } catch (Exception e) {

            GestorLogs.logger.log(Level.SEVERE, "no se puede comunicar con el usuario", e);
        }
    }
}
