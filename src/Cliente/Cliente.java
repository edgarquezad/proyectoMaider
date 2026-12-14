package Cliente;

import Modelo.Puja;
import Modelo.ResultadoPuja;
import Modelo.Usuario;
import Utils.GestorLogs;
import Vistas.Menus;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Scanner;
import java.util.logging.Level;

public class Cliente {
    private static final Menus menus = new Menus();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Usuario usuario;
        String respuesta;
        int opcionMenuPrincipal;
        int opcionMenuSecundario;

        try {
            //generacion de clave publica privada cliente
            KeyPair keyPair = GeneracionClaves.generatorKeys();
            PrivateKey clientePrivateKey = keyPair.getPrivate();
            PublicKey clientePublicKey = keyPair.getPublic();

            // Conectamos con el servidor
            Socket socket = new Socket("localhost", 8888);
            GestorLogs.logger.log(Level.INFO, "Conectado al servidor de subastas");

            // Flujo para enviar información
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            // recibimos la clave publica RSA SERVIDOR
            PublicKey servidorPublicKey = (PublicKey) in.readObject();

            //Enviamos la clava publica AES
            SecretKey claveAES = GeneracionClaves.generarAES(); // generamos con el metodo GeneracionClaves
            Cipher cifradoRSA = Cipher.getInstance("RSA");
            cifradoRSA.init(Cipher.ENCRYPT_MODE, servidorPublicKey);
            byte[] claveCifrada = cifradoRSA.doFinal(claveAES.getEncoded());
            out.writeObject(claveCifrada);
            out.flush();
            //eviamos la clave publica del cleinte -> servidor
            out.writeObject(cifrar(clientePublicKey, claveAES));
            out.flush();
            //RECIBIR RESPUTA DE CONECCION
            respuesta = in.readObject().toString();
            GestorLogs.logger.log(Level.INFO, "Respuesta del servidor " + respuesta);


            //mostrar menu -- ---------------------


            String lista = "";
            do {
                opcionMenuPrincipal = menus.menuPrincipal(scanner);
                out.writeObject(cifrar(opcionMenuPrincipal, claveAES));
                out.flush();

                switch (opcionMenuPrincipal) {
                    //registrar usuario
                    case 1:
                        usuario = menus.registrarUsuario(scanner);
                        out.writeObject(cifrar(usuario, claveAES));
                        out.flush();

                        respuesta = (String) descifrar((byte[]) in.readObject(), claveAES);
                        GestorLogs.logger.log(Level.INFO, respuesta);
                        System.out.println(respuesta);

                        break;

                    case 2:
                        // validar usuario
                        usuario = menus.iniciarSession(scanner);
                        out.writeObject(cifrar(usuario, claveAES));
                        out.flush();

                        respuesta = (String) descifrar((byte[]) in.readObject(), claveAES);
                        GestorLogs.logger.log(Level.INFO, respuesta);
                        System.out.println(respuesta);

                        boolean autentifiacado = (boolean) descifrar((byte[]) in.readObject(), claveAES);
                        if (autentifiacado) {
                            do {
                                opcionMenuSecundario = menus.menuSecundario(scanner);
                                out.writeObject(cifrar(opcionMenuSecundario, claveAES));
                                out.flush();
                                if (opcionMenuSecundario == 1) {
                                    //recibimos la lista de articulos
                                    lista = (String) descifrar((byte[]) in.readObject(), claveAES);
                                    System.out.println(lista);
                                } else if (opcionMenuSecundario == 2) {
                                    lista = (String) descifrar((byte[]) in.readObject(), claveAES);
                                    System.out.println(lista);
                                    // realizar puja
                                    Puja puja = menus.realziarPuja(scanner);

                                    //firma
                                    Signature firmaDigital = Signature.getInstance("SHA256withRSA");
                                    firmaDigital.initSign(clientePrivateKey);
                                    String datos = puja.getId_Articulo() + "|" + puja.getImporte();
                                    firmaDigital.update(datos.getBytes(StandardCharsets.UTF_8));
                                    byte[] firma = firmaDigital.sign();

                                    //envio de puja y firma
                                    out.writeObject(cifrar(puja, claveAES));
                                    out.writeObject(cifrar(firma, claveAES));
                                    out.flush();

                                    //recibir respuesta
                                    ResultadoPuja resultado = (ResultadoPuja) descifrar((byte[]) in.readObject(), claveAES);
                                    System.out.println("Código de transacción: " + resultado.getCodigoTransaccion());
                                    System.out.println("Estado de la puja: " + resultado.getEstadoPuja());
                                    System.out.println("Mensaje: " + resultado.getMensaje());


                                }
                            } while (opcionMenuSecundario != 0);
                        }
                        break;


                    case 0:
                        respuesta = (String) descifrar((byte[]) in.readObject(), claveAES);
                        GestorLogs.logger.log(Level.INFO, respuesta);
                        System.out.println(respuesta);
                        break;
                }


            } while (opcionMenuPrincipal != 0);


            // Cerramos la conexión
            socket.close();


        } catch (Exception e) {
            GestorLogs.logger.log(Level.SEVERE, "Error en el cliente", e);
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




