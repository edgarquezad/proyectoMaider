package Cliente;

import Menu.Menus;
import Modelo.Usuario;
import Utils.GestorLogs;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;
import java.util.logging.Level;

public class Cliente {
    private static final Menus menus = new Menus();
    private static Usuario usuario;


    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {

            // Conectamos con el servidor
            Socket socket = new Socket("localhost", 8888);
            GestorLogs.logger.log(Level.INFO, "Conectado al servidor de subastas");

            // Flujo para enviar información
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());


            // Enviamos un mensaje de prueba
            out.writeObject("Hola servidor, quiero conectarme");
            out.flush();
            // Recibimos la respuesta
            String respuesta = in.readObject().toString();
            GestorLogs.logger.log(Level.INFO,"Respuesta del servidor " +respuesta);


            //mostrar menu Pricipañ
            int opcion;
            String res;
            do {
                opcion = menus.menuPrincipal(scanner);
                switch (opcion) {
                    case 1:
                        out.writeObject(opcion);
                        out.flush();

                        out.writeObject(usuario = menus.registrarUsuario(scanner));
                        out.flush();

                        res = in.readObject().toString();
                        GestorLogs.logger.log(Level.INFO, res);
                        System.out.println(res);

                        break;
                    case 2:

                        out.writeObject(opcion);
                        out.flush();

                        out.writeObject(usuario = menus.iniciarSession(scanner));
                        out.flush();
                        res = in.readObject().toString();
                        GestorLogs.logger.log(Level.INFO, res);
                        System.out.println(res);
                        break;

                    case 0:
                        out.writeObject(opcion);
                        out.flush();
                        res = in.readObject().toString();
                        GestorLogs.logger.log(Level.INFO, res);
                        System.out.println(res);


                        break;


                }

            } while (opcion != 0);


            // Cerramos la conexión
            socket.close();

        } catch (IOException |
                 ClassNotFoundException e) {
            GestorLogs.logger.log(Level.SEVERE, "Error en el cliente", e);

        }
    }
}




