package Controlador;

import Modelo.Articulo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

public class GestorDeArticulos {

    private final List<Articulo> listArticulosCompartidos = new ArrayList<>();

    private Semaphore controlCatalogo;

    public GestorDeArticulos() {
        coleccionArticulos();
        this.controlCatalogo = new Semaphore(1);

    }

    private void coleccionArticulos() {
        listArticulosCompartidos.add(new Articulo(1, "PlayStation 5", 350.00, null));
        listArticulosCompartidos.add(new Articulo(2, "iPhone 15", 450.00, null));
        listArticulosCompartidos.add(new Articulo(3, "Portátil Lenovo ThinkPad", 520.00, null));
        listArticulosCompartidos.add(new Articulo(4, "Bicicleta de montaña", 280.00, null));
        listArticulosCompartidos.add(new Articulo(5, "Cámara Canon EOS", 600.00, null));
        listArticulosCompartidos.add(new Articulo(6, "Reloj Casio Vintage", 45.00, null));
        listArticulosCompartidos.add(new Articulo(7, "Guitarra eléctrica Fender", 390.00, null));
        listArticulosCompartidos.add(new Articulo(8, "Tablet Samsung Galaxy", 220.00, null));
        listArticulosCompartidos.add(new Articulo(9, "Monitor LG 27 pulgadas", 180.00, null));
        listArticulosCompartidos.add(new Articulo(10, "Nintendo Switch OLED", 250.00, null));
        listArticulosCompartidos.add(new Articulo(11, "Auriculares Sony WH-1000XM5", 270.00, null));
        listArticulosCompartidos.add(new Articulo(12, "Patinete eléctrico Xiaomi", 310.00, null));
        listArticulosCompartidos.add(new Articulo(13, "Smart TV Samsung 55 pulgadas", 480.00, null));
    }

    public String mostrarLista() {
        boolean permisoAdquirido= false;
        try {
            controlCatalogo.acquire();
            permisoAdquirido=true;
            String result = "";
            for (Articulo articulo : listArticulosCompartidos) {
                result += " ID:" + articulo.getiD_Articulo() +
                        " Nombre:" + articulo.getNombre() +
                        " Precio:" + articulo.getPrecioActual() +
                        " Mejor Postor:" + articulo.getMejorPostor() + "\n";


            }
            controlCatalogo.release();
            return result;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "";
        }finally {
            if (permisoAdquirido){
                controlCatalogo.release();
            }
        }

    }

    public synchronized Articulo buscarPorId(int id) {
        for (Articulo articulo : listArticulosCompartidos) {
            if (articulo.getiD_Articulo() == id) {
                return articulo;
            }
        }
        return null;
    }
    public Semaphore getControlCatalogo() {
        return controlCatalogo;
    }

}
