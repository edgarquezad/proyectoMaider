package Controlador;

import Modelo.Articulo;
import Modelo.Puja;
import Modelo.Usuario;

import java.util.concurrent.Semaphore;

public class GestorDePujas {

    private GestorDeArticulos gestorArticulos;

    public GestorDePujas(GestorDeArticulos articulos) {
        this.gestorArticulos = articulos;
    }

    public boolean realizarPuja(Puja puja ,String usuarioAutentificado) {

        Semaphore controlCatalogo = gestorArticulos.getControlCatalogo();
        boolean permisoAdquirido = false;
        try {
            controlCatalogo.acquire();
           permisoAdquirido= true;

            if (puja == null) {
                return false;
            }
            //ARTICULO EXISTE
            Articulo articulo = gestorArticulos.buscarPorId(puja.getId_Articulo());
            if (articulo == null) {
                return false;
            }
            // IMPORTE NUEVO MAYOR Q EL OTRO
            if (puja.getImporte() <= articulo.getPrecioActual()) {
                return false;
            }
            articulo.setPrecioActual(puja.getImporte());
            articulo.setMejorPostor(usuarioAutentificado);

            return true;

        } catch (InterruptedException e) {
           Thread.currentThread().interrupt();
           return false;
        }finally {
            if (permisoAdquirido){
                controlCatalogo.release();
            }
        }


    }

}
