package Cliente;

import Modelo.Puja;
import Modelo.Usuario;
import Utils.GestorLogs;
import Vistas.Menus;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.io.*;
import java.net.Socket;
import java.security.PublicKey;
import java.util.Scanner;
import java.util.logging.Level;

public class Cliente {
    private static final Menus menus = new Menus();

    public static void main(String[] args) {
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
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(128);
            SecretKey secretKeyCliente = keyGenerator.generateKey();

            Cipher rsaCifrada = Cipher.getInstance("RSA");
            rsaCifrada.init(Cipher.ENCRYPT_MODE, publicKey);
            byte[] claveCifrada = rsaCifrada.doFinal(secretKeyCliente.getEncoded());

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

                out.writeObject(cifrar(opcionMenuPrincipal, secretKeyCliente));
                out.flush();


                switch (opcionMenuPrincipal) {
                    //registrar usuario
                    case 1:
                        usuario = menus.registrarUsuario(scanner);
                        out.writeObject(cifrar(usuario, secretKeyCliente));
                        out.flush();

                        res = (String) descifrar((byte[]) in.readObject(), secretKeyCliente);
                        GestorLogs.logger.log(Level.INFO, res);
                        System.out.println(res);

                        break;
                    // validar usuario
                    case 2:
                        String lista = "";

                        usuario = menus.iniciarSession(scanner);
                        out.writeObject(cifrar(usuario, secretKeyCliente));
                        out.flush();

                        res = (String) descifrar((byte[]) in.readObject(), secretKeyCliente);
                        GestorLogs.logger.log(Level.INFO, res);
                        System.out.println(res);

                        boolean autentifiacado = (boolean) descifrar((byte[]) in.readObject(), secretKeyCliente);
                        if (autentifiacado) {
                            do {
                                opcionMenuSecundario = menus.menuSecundario(scanner);
                                out.writeObject(cifrar(opcionMenuSecundario, secretKeyCliente));
                                out.flush();
                                if (opcionMenuSecundario == 1) {
                                    lista = (String) descifrar((byte[]) in.readObject(), secretKeyCliente);
                                    System.out.println(lista);
                                } else if (opcionMenuSecundario == 2) {
                                    lista = (String) descifrar((byte[]) in.readObject(), secretKeyCliente);
                                    System.out.println(lista);
                                    // realizar puja
                                    Puja puja = menus.realziarPuja(scanner);
                                    out.writeObject(cifrar(puja, secretKeyCliente));
                                    out.flush();

                                    //recibir respuesta
                                    respuesta = (String) descifrar((byte[]) in.readObject(), secretKeyCliente);
                                    System.out.println(respuesta);


                                }
                            } while (opcionMenuSecundario != 0);
                        }
                        break;


                    case 0:
                        res = (String) descifrar((byte[]) in.readObject(), secretKeyCliente);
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

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static byte[] cifrar(Object datos, SecretKey clave) throws Exception {
        ByteArrayOutputStream flujoBytes = new ByteArrayOutputStream();
        ObjectOutputStream flujoObjetos = new ObjectOutputStream(flujoBytes);

        flujoObjetos.writeObject(datos);
        flujoObjetos.flush();

        Cipher aesCifrado = Cipher.getInstance("AES");
        aesCifrado.init(Cipher.ENCRYPT_MODE, clave);

        return aesCifrado.doFinal(flujoBytes.toByteArray());
    }

    public static Object descifrar(byte[] datosCifrados, SecretKey clave) throws Exception {

        Cipher aesDescifrado = Cipher.getInstance("AES");
        aesDescifrado.init(Cipher.DECRYPT_MODE, clave);

        byte[] datosRecuperados = aesDescifrado.doFinal(datosCifrados);

        ByteArrayInputStream flujoBytes = new ByteArrayInputStream(datosRecuperados);
        ObjectInputStream flujoObjetos = new ObjectInputStream(flujoBytes);

        return flujoObjetos.readObject();
    }


}




