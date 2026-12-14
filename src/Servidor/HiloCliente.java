package Servidor;

import Controlador.GestorDeArticulos;
import Controlador.GestorDePujas;
import Controlador.GestorDeUsuarios;
import Modelo.Puja;
import Modelo.Usuario;
import Utils.GestorLogs;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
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
    private GestorDeArticulos gestorDeArticulos;
    private GestorDePujas gestorDePujas;
    private boolean autentificado = false;
    private Usuario usuarioAutentificado;

    public HiloCliente(Socket cliente, PublicKey publicKey, PrivateKey privateKey, GestorDeUsuarios gestorDeUsuarios, GestorDeArticulos gestorDeArticulos, GestorDePujas gestorDePujas) {
        this.cliente = cliente;
        this.publicKey = publicKey;
        this.privateKey = privateKey;
        this.gestorDeUsuarios = gestorDeUsuarios;
        this.gestorDeArticulos = gestorDeArticulos;
        this.gestorDePujas = gestorDePujas;
    }

    @Override
    public void run() {

        try {
            // Flujo para enviar información
            ObjectOutputStream out = new ObjectOutputStream(cliente.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(cliente.getInputStream());

            //ENVIAMOS LA CLAVE PUBLICA RSA
            out.writeObject(publicKey);
            out.flush();

            // Recibimos la clave AES cifrada
            byte[] clavecifrada = (byte[]) in.readObject();

            //desciframos
            Cipher rsa = Cipher.getInstance("RSA");
            rsa.init(Cipher.DECRYPT_MODE, privateKey);
            byte[] claveDescifrada = rsa.doFinal(clavecifrada);
            SecretKey claveAES = new SecretKeySpec(claveDescifrada, "AES");


            // Enviamos una respuesta
            out.writeObject("Bienvenido al servidor de subastas");
            out.flush();

            // si se registra o inicia session
            while (!cliente.isClosed()) {

                int opciones = (int) descifrar((byte[]) in.readObject(), claveAES);
                if (opciones == 1) {
                    Usuario usuario = (Usuario) descifrar((byte[]) in.readObject(), claveAES);
                    boolean ok = gestorDeUsuarios.registrarUsuario(usuario);
                    if (ok) {
                        out.writeObject(cifrar("Usuario registrado con exito", claveAES));


                    } else {
                        out.writeObject(cifrar("Usuario no se ha podido registrar", claveAES));

                    }
                    out.flush();


                } else if (opciones == 2) {

                    Usuario usuario = (Usuario) descifrar((byte[]) in.readObject(), claveAES);
                    autentificado = gestorDeUsuarios.validarUsuario(usuario.getUsuario(), usuario.getPassword());

                    if (autentificado) {
                        usuarioAutentificado = usuario;
                        out.writeObject(cifrar("Bienvenido: " + usuario.getUsuario() + " Usuario autentificado correctamente", claveAES));
                        out.flush();

                    } else {
                        out.writeObject(cifrar("Usuario o contraseña no existen o no son correctos", claveAES));
                        out.flush();
                    }
                    out.writeObject(cifrar(autentificado, claveAES));
                    out.flush();

                    if (autentificado) {
                        int opcion;
                        do {
                            try {
                                opcion = (int) descifrar((byte[]) in.readObject(), claveAES);
                            } catch (Exception e) {
                                GestorLogs.logger.log(Level.WARNING, "CIERRE DE cliente INESPERADO", e);
                                break;
                            }
                            if (opcion == 1) {
                                out.writeObject(cifrar(gestorDeArticulos.mostrarLista(), claveAES));
                                out.flush();
                            } else if (opcion == 2) {
                                // enviamos la lista de articulos
                                out.writeObject(cifrar(gestorDeArticulos.mostrarLista(), claveAES));
                                out.flush();
                                //recibir puja

                                Puja pujaRecibida = (Puja) descifrar((byte[]) in.readObject(), claveAES);

                                boolean realizarPuja = gestorDePujas.realizarPuja(pujaRecibida, usuarioAutentificado.getUsuario());

                                if (realizarPuja) {
                                    out.writeObject(cifrar("puja realizada correctamente", claveAES));
                                } else {
                                    out.writeObject(cifrar("nos e ha podido realziar la puja", claveAES));
                                }
                                out.flush();


                            }
                        } while (opcion != 0);
                    }


                } else if (opciones == 0) {
                    out.writeObject(cifrar("conexion con el servidor cerrada", claveAES));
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
