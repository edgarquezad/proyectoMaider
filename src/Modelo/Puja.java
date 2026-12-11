package Modelo;

import java.io.Serial;
import java.io.Serializable;

public class Puja implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int id_Articulo;
    private String usuario;
    private Double importe ;

    public Puja(int id_Articulo, String usuario, Double importe) {
        this.id_Articulo = id_Articulo;
        this.usuario = usuario;
        this.importe = importe;
    }

    public int getId_Articulo() {
        return id_Articulo;
    }

    public void setId_Articulo(int id_Articulo) {
        this.id_Articulo = id_Articulo;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public Double getImporte() {
        return importe;
    }

    public void setImporte(Double importe) {
        this.importe = importe;
    }
}
