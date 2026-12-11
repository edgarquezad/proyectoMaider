package Modelo;
import Utils.GestorLogs;

import java.io.*;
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
            ObjectInputStream in = new ObjectInputStream(cliente.getInputStream());
            ObjectOutputStream out = new ObjectOutputStream(cliente.getOutputStream());

            // Recibimos el mensaje
            String mensaje = in.readObject().toString();
            System.out.println("Mensaje recibido: " + mensaje);

            // Enviamos una respuesta
            out.writeObject("Bienvenido al servidor de subastas");
            out.flush();

            // si se registra o inicia session

            String opciones = in.readObject().toString();
            if (opciones.equalsIgnoreCase("registro")){
                Usuario usuario = (Usuario) in.readObject();
             boolean ok=   gestorDeUsuarios.registrarUsuario(usuario);
             if (ok){
                 out.writeObject("usuario registrado con exito" + usuario.toString());
             }


            }


            // Cerramos la conexión
            cliente.close();

        } catch (Exception e) {

            GestorLogs.logger.log(Level.SEVERE,"no se puede comunicar con el usuario ");
        }
    }
}
