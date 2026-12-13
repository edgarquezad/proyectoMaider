package Servidor;

import Controlador.GestorDeArticulos;
import Controlador.GestorDePujas;
import Controlador.GestorDeUsuarios;
import Utils.GestorLogs;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;

import java.util.logging.Level;

public class Servidor {

    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(8888);
            KeyPairGenerator key = KeyPairGenerator.getInstance("RSA");
            key.initialize(2048);
            KeyPair parClaves = key.generateKeyPair();
            PublicKey publicKey = parClaves.getPublic();
            PrivateKey privateKey = parClaves.getPrivate();

            GestorLogs.logger.log(Level.INFO, "Servidor.Servidor Conectado" + " Esperando Clientes .. ");
            GestorDeUsuarios gestorDeUsuarios = new GestorDeUsuarios();
            GestorDeArticulos gestorDeArticulos= new GestorDeArticulos();
            GestorDePujas gestorDePujas= new GestorDePujas(gestorDeArticulos);



            while (true) {

                Socket cliente = serverSocket.accept();
                GestorLogs.logger.log(Level.INFO,"Nuevo cliente conectado");
                HiloCliente hiloCliente = new HiloCliente(cliente, publicKey, privateKey,gestorDeUsuarios,gestorDeArticulos,gestorDePujas);
                Thread thread = new Thread(hiloCliente);
                thread.start();
            }

        } catch (Exception e) {
            GestorLogs.logger.log(Level.SEVERE,"No se ha pdido establecer la conexion ");

        }


    }
}
