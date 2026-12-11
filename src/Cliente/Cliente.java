package Cliente;

import Menu.Menus;
import Modelo.Usuario;
import Utils.GestorLogs;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;
import java.util.logging.Level;

public class Cliente {
    private static final Menus menus = new Menus();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {

            // Conectamos con el servidor
            Socket socket = new Socket("localhost", 8888);
            GestorLogs.logger.log(Level.INFO, "Conectado al servidor de subastas");

            // Flujo para enviar información
            ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
            // Flujo para recibir información
            ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream());

            // Enviamos un mensaje de prueba
            salida.writeObject("Hola servidor, quiero conectarme");
            // Recibimos la respuesta
            String respuesta = entrada.readObject().toString();
            System.out.println("Respuesta del servidor: " + respuesta);

            int opcion;
            do {
                System.out.println("Sistema de subastas Online");
                System.out.println("""
                        1 - Registrar Usuario
                        2 - Iniciar Sesion
                        0 - Salir
                        """);

                opcion = Integer.parseInt(scanner.nextLine());

                switch (opcion) {
                    case 1:
                    Usuario usuario =  menus.registrarUsuario(scanner);
                    salida.writeObject("registro");
                    salida.writeObject(usuario);
                    salida.flush();
                    String entrada1 = entrada.readObject().toString();
                        System.out.println(entrada1);
                        break;

                    case 2:

                        salida.writeObject("IniciarSession");
                        salida.writeObject(menus.iniciarSession(scanner));
                        salida.flush();

                        String respuestaLogin = entrada.readObject().toString();
                        System.out.println(respuestaLogin);
                        break;


                    case 0:
                        System.out.println("Saliendo...");
                        break;
                }

            } while (opcion != 0);


            // Cerramos la conexión
            socket.close();

        } catch (IOException | ClassNotFoundException e) {
            GestorLogs.logger.log(Level.ALL, "Error en el cliente", e);

        }
    }
}




