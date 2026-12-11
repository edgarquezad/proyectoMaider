
package Menu;

import Modelo.Usuario;
import java.util.Scanner;

public class Menus {

    public Usuario registrarUsuario(Scanner scanner) {

        System.out.println("--- REGISTRO ---");

        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();

        System.out.print("Apellido: ");
        String apellido = scanner.nextLine();

        System.out.print("Edad: ");
        int edad = Integer.parseInt(scanner.nextLine());

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Nombre de usuario: ");
        String nombreUsuario = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        return new Usuario(nombre, apellido, edad, email,
                nombreUsuario, password);
    }

    public Usuario iniciarSession(Scanner scanner) {
        System.out.println("--- INICIO DE SESION ---");

        System.out.print("Usuario: ");
        String usuario = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();
        return new  Usuario(null,null,0,null,usuario,password);

    }
}
