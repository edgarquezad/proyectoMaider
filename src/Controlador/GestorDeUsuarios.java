package Controlador;

import Modelo.Usuario;
import Utils.GestorLogs;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.logging.Level;


public class GestorDeUsuarios {
    private final List<Usuario> listUsuariosExistentes = new ArrayList<>();
    private final SecureRandom secureRandom = new SecureRandom();
    private Usuario usuarioLogueado;


    public synchronized boolean registrarUsuario(Usuario usuario) {
        if (usuario == null
                || usuario.getUsuario() == null
                || usuario.getPassword() == null
                || usuario.getPassword().isEmpty()
                || usuario.getUsuario().isEmpty()) {
            return false;
        }

        for (Usuario u : listUsuariosExistentes) {
            if (u.getUsuario().equalsIgnoreCase(usuario.getUsuario())) {
                return false;
            }
        }

        boolean hashGenerado = generarHash(usuario, usuario.getPassword());
        if (!hashGenerado) {
            return false;
        }

        listUsuariosExistentes.add(usuario);
        usuario.setPassword(null);
        return true;

    }

    private boolean generarHash(Usuario usuario, String password) {

        try {
            //generamos el salt
            byte[] saltBytes = new byte[16];
            secureRandom.nextBytes(saltBytes);
            String salt = HexFormat.of().withUpperCase().formatHex(saltBytes); // para poder almcenarlo en usuario

            // generar hash
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), // contraseña introducida
                    saltBytes,
                    600000, //interaciones
                    256); // resultado en bits
            try {
                byte[] hasConSalt = factory.generateSecret(spec).getEncoded();
                String hash = HexFormat.of().withUpperCase().formatHex(hasConSalt);
                usuario.setSalt(salt);
                usuario.setHash(hash);
                return true;

            } finally {
                spec.clearPassword(); // borramos despues de crear el hash
            }


        } catch (Exception e) {
            String mensaje = "algoritmo no disponible ";
            GestorLogs.logger.log(Level.SEVERE, mensaje, e);
            return false;
        }

    }

    public synchronized boolean validarUsuario(String usuario, String password) throws NoSuchAlgorithmException, InvalidKeySpecException {
        if (usuario == null || usuario.isEmpty() || password == null || password.isEmpty()) {
            return false;
        }

        for (Usuario user : listUsuariosExistentes) {
            if (user.getUsuario().equalsIgnoreCase(usuario)) {
                // recuperamos el salt
                byte[] salt = HexFormat.of().parseHex(user.getSalt());
                //generamos un nuevo hash con este salt
                SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
                PBEKeySpec spec = new PBEKeySpec(password.toCharArray(),
                        salt, 600000,
                        256);
                //generamos el nuevo hash
                try {
                    byte[] hasConSalt = factory.generateSecret(spec).getEncoded();
                    String hash = HexFormat.of().withUpperCase().formatHex(hasConSalt);

                    //lo camparamos con el has almacenado
                    return MessageDigest.isEqual(
                            HexFormat.of().parseHex(user.getHash()),
                            HexFormat.of().parseHex(hash));
                } finally {
                    spec.clearPassword();
                }
            }
        }
        return false;
    }
}