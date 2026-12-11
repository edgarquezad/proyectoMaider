package Servidor;

import Modelo.GestorDeUsuarios;
import Modelo.HiloCliente;
import Modelo.Usuario;
import Utils.GestorLogs;

import java.net.ServerSocket;
import java.net.Socket;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public class Servidor {

    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(8888);
            KeyPairGenerator key = KeyPairGenerator.getInstance("RSA");
            key.initialize(1024);
            KeyPair parClaves = key.generateKeyPair();
            PublicKey publicKey = parClaves.getPublic();
            PrivateKey privateKey = parClaves.getPrivate();

            GestorLogs.logger.log(Level.INFO, "Servidor.Servidor Conectado" + " Esperando Clientes .. ");
            GestorDeUsuarios gestorDeUsuarios = new GestorDeUsuarios();



            while (true) {

                Socket cliente = serverSocket.accept();
                GestorLogs.logger.log(Level.ALL,"Nuevo cliente conectado");
                HiloCliente hiloCliente = new HiloCliente(cliente, publicKey, privateKey,gestorDeUsuarios);
                Thread thread = new Thread(hiloCliente);
                thread.start();
            }

        } catch (Exception e) {
            GestorLogs.logger.log(Level.SEVERE,"No se ha pdido establecer la conexion ");

        }


    }
}
