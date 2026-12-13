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
                    autentificado = gestorDeUsuarios.validarUsuario(usuario.getUsuario(), usuario.getPassword());


                    if (autentificado) {
                        usuarioAutentificado = usuario;
                        out.writeObject("Bienvenido: " + usuario.getUsuario() + "Usuario autentificado correctamente");
                        out.flush();

                    } else {
                        out.writeObject("Usuario o contraseña no existen o no son correctos");
                    }
                    out.writeObject(autentificado);
                    out.flush();

                    if (autentificado) {
                        int opcion;
                        do {
                            opcion = (int) in.readObject();
                            if (opcion == 1) {
                                out.writeObject(gestorDeArticulos.mostrarLista());
                                out.flush();
                            } else if (opcion == 2) {
                                out.writeObject(gestorDeArticulos.mostrarLista());
                                out.flush();
                                //recibir puja
                                Puja pujaRecibida = (Puja) in.readObject();
                                Puja puja = new Puja(pujaRecibida.getId_Articulo(),
                                        usuarioAutentificado.getUsuario(),
                                        pujaRecibida.getImporte());
                                boolean realizarPuja = gestorDePujas.realizarPuja(puja);
                                if (realizarPuja) {
                                    out.writeObject("puja realizada correctamente");
                                } else {
                                    out.writeObject("nos e ha podido realziar la puja");
                                }
                                out.flush();
                            }
                        } while (opcion != 0);
                    }
                    ;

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
