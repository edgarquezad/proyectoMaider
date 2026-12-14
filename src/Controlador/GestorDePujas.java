package Controlador;

import Modelo.Articulo;
import Modelo.Estados;
import Modelo.Puja;
import Modelo.ResultadoPuja;

import java.util.concurrent.Semaphore;

public class GestorDePujas {

    private final GestorDeArticulos gestorArticulos;
    private int contadorTransacciones = 0;

    public GestorDePujas(GestorDeArticulos articulos) {
        this.gestorArticulos = articulos;
    }

    public ResultadoPuja realizarPuja(Puja puja, String usuarioAutentificado, boolean firmaValida) {

        Semaphore controlCatalogo = gestorArticulos.getControlCatalogo();
        boolean permisoAdquirido = false;
        int codigoTransaccion = 0;

        try {
            controlCatalogo.acquire();
            permisoAdquirido = true;

            contadorTransacciones ++;
            codigoTransaccion = contadorTransacciones;


            if (!firmaValida) {
                return new ResultadoPuja(codigoTransaccion, Estados.RECHAZADA, "Firma no verificada");
            }

            if (puja == null) {
                return new ResultadoPuja(codigoTransaccion, Estados.RECHAZADA, "Datos no validos ");
            }

            Articulo articulo = gestorArticulos.buscarPorId(puja.getId_Articulo());
            if (articulo == null) {
                return new ResultadoPuja(codigoTransaccion, Estados.RECHAZADA, "");
            }
            // IMPORTE NUEVO MAYOR Q EL OTRO
            if (puja.getImporte() <= articulo.getPrecioActual()) {
                return new ResultadoPuja(codigoTransaccion, Estados.SUPERADA, "Inporte inferior o igual");
            }
            articulo.setPrecioActual(puja.getImporte());
            articulo.setMejorPostor(usuarioAutentificado);

            return new ResultadoPuja(codigoTransaccion, Estados.ACEPTADA, "Puja realizado con exito");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new ResultadoPuja(codigoTransaccion, Estados.RECHAZADA, "coneccion interrumpida");
        } finally {
            if (permisoAdquirido) {
                controlCatalogo.release();
            }
        }


    }

}
