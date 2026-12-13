
package Modelo;


import Controlador.GestorDeArticulos;

import java.util.List;

public class prueba{

    public static void main(String[] args) {

        GestorDeArticulos gestor = new GestorDeArticulos();

        gestor.mostrarLista();

        System.out.println("Número de artículos: " + gestor);

        // Eliminamos el primer artículo


        System.out.println("Artículos después de eliminar: "
                + gestor);

        // Volvemos a consultar el catálogo
        System.out.println(gestor.mostrarLista());
    }
}
