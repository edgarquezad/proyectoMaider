package Cliente;

import Modelo.Puja;
import Modelo.Usuario;
import Utils.GestorLogs;
import Vistas.Menus;

import javax.crypto.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.util.Scanner;
import java.util.logging.Level;

public class Cliente {
    private static final Menus menus = new Menus();

    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);
        Usuario usuario;

        try {

            // Conectamos con el servidor
            Socket socket = new Socket("localhost", 8888);
            GestorLogs.logger.log(Level.INFO, "Conectado al servidor de subastas");

            // Flujo para enviar información
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());


            // recibimos la clave publica RSA SERVIDOR
            PublicKey publicKey = (PublicKey) in.readObject();

            //Enviamos la clava publica
            KeyGenerator keyGenerator= KeyGenerator.getInstance("AES");
            keyGenerator.init(128);
            SecretKey secretKeyCliente= keyGenerator.generateKey();

            Cipher rsaCifrada = Cipher.getInstance("RSA");
            rsaCifrada.init(Cipher.ENCRYPT_MODE,publicKey);
            byte[]claveCifrada= rsaCifrada.doFinal(secretKeyCliente.getEncoded());

            out.writeObject(claveCifrada);
            out.flush();
            // Recibimos la respuesta
            String respuesta = in.readObject().toString();
            GestorLogs.logger.log(Level.INFO, "Respuesta del servidor " + respuesta);


            //mostrar menu
            int opcionMenuPrincipal;
            int opcionMenuSecundario;
            String res;
            do {
                opcionMenuPrincipal = menus.menuPrincipal(scanner);
                switch (opcionMenuPrincipal) {
                    //registrar usuario
                    case 1:
                        out.writeObject(opcionMenuPrincipal);
                        usuario = menus.registrarUsuario(scanner);
                        out.writeObject(usuario);
                        out.flush();

                        res = in.readObject().toString();
                        GestorLogs.logger.log(Level.INFO, res);
                        System.out.println(res);

                        break;
                        // validar usuario
                    case 2:
                        String lista = "";
                        out.writeObject(opcionMenuPrincipal);
                        usuario = menus.iniciarSession(scanner);
                        byte[]password= usuario.getPassword().getBytes(StandardCharsets.UTF_8);
                        Cipher cifradoAes= Cipher.getInstance("AES"):
                        out.writeObject(usuario);
                        out.flush();

                        res = in.readObject().toString();
                        GestorLogs.logger.log(Level.INFO, res);
                        System.out.println(res);

                        boolean autentifiacado = (boolean) in.readObject();
                        if (autentifiacado) {
                            do {
                                opcionMenuSecundario = menus.menuSecundario(scanner);
                                out.writeObject(opcionMenuSecundario);
                                out.flush();
                                if (opcionMenuSecundario == 1) {
                                    lista = (String) in.readObject();
                                    System.out.println(lista);
                                } else if (opcionMenuSecundario == 2) {
                                    lista = (String) in.readObject();
                                    System.out.println(lista);
                                    // realizar puja
                                    Puja puja = menus.realziarPuja(scanner);
                                    out.writeObject(puja);

                                    //recibir respuesta
                                    respuesta = in.readObject().toString();
                                    System.out.println(respuesta);
                                    System.out.println(lista);


                                }
                            }while (opcionMenuSecundario !=0);
                        }
                        break;


                    case 0:
                        out.writeObject(opcionMenuPrincipal);
                        out.flush();
                        res = in.readObject().toString();
                        GestorLogs.logger.log(Level.INFO, res);
                        System.out.println(res);


                        break;
                }


            } while (opcionMenuPrincipal != 0);


            // Cerramos la conexión
            socket.close();

        } catch (IOException |
                 ClassNotFoundException e) {
            GestorLogs.logger.log(Level.SEVERE, "Error en el cliente", e);

        } catch (InvalidKeyException e) {
            throw new RuntimeException(e);
        } catch (IllegalBlockSizeException e) {
            throw new RuntimeException(e);
        } catch (BadPaddingException e) {
            throw new RuntimeException(e);
        } catch (NoSuchPaddingException e) {
            throw new RuntimeException(e);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}




