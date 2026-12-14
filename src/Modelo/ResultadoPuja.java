package Modelo;

import java.io.Serial;
import java.io.Serializable;

public class ResultadoPuja implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int codigoTransaccion;
    private Estados EstadoPuja;
    private String mensaje;

    public int getCodigoTransaccion() {
        return codigoTransaccion;
    }

    public Estados getEstadoPuja() {
        return EstadoPuja;
    }

    public String getMensaje() {
        return mensaje;
    }

    public ResultadoPuja(int codigoTransaccion, Estados estadoPuja, String mensaje) {

        this.codigoTransaccion = codigoTransaccion;
        EstadoPuja = estadoPuja;
        this.mensaje = mensaje;
    }
}
