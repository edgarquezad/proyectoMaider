package Cliente;

import Utils.GestorLogs;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.logging.Level;

public class GeneracionClaves {

    public static KeyPair generatorKeys(){
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(2048);
            return keyPairGenerator.generateKeyPair();

        }catch (Exception e){
            GestorLogs.logger.log(Level.WARNING,"ERROR AL GENERAL EL PAR DE CLAVES RSA",e);
            throw new RuntimeException("e");

        }


    }


    public static SecretKey generarAES(){
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(128);

            return keyGenerator.generateKey();

        }catch (Exception e){
            GestorLogs.logger.log(Level.WARNING,"ERROR AL GENERAL EL PAR DE CLAVES AES");
            throw  new RuntimeException(e);

        }
    }


}
