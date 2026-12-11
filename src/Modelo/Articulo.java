package Modelo;

import java.io.Serial;
import java.io.Serializable;

public class Articulo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int iD_Articulo;
    private String nombre;
    private double PrecioActual;
    private String MejorPostor;


    public Articulo(int iD_Articulo, String nombre, double precioActual, String mejorPostor) {
        this.iD_Articulo = iD_Articulo;
        this.nombre = nombre;
        PrecioActual = precioActual;
        MejorPostor = mejorPostor;
    }

    public int getiD_Articulo() {
        return iD_Articulo;
    }

    public void setiD_Articulo(int iD_Articulo) {
        this.iD_Articulo = iD_Articulo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecioActual() {
        return PrecioActual;
    }

    public void setPrecioActual(double precioActual) {
        PrecioActual = precioActual;
    }

    public String getMejorPostor() {
        return MejorPostor;
    }

    public void setMejorPostor(String mejorPostor) {
        MejorPostor = mejorPostor;
    }
}
