package Menu;
import Modelo.Usuario;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Menus {

    public Usuario registrarUsuario(Scanner scanner) {

        System.out.println("--- REGISTRO ---");
        ///NOMBRE
        Pattern patronNombre = Pattern.compile("[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+");
        System.out.print("Introduce nombre: ");
        while (!scanner.hasNext(patronNombre)) {
            System.out.println("formato incorrecto");
            scanner.next();
            System.out.print("Introduce nombre: ");
        }
        String nombre = scanner.next(patronNombre);

        ///APELLIDO

        Pattern patronApellido = Pattern.compile("[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]+");
        System.out.print("Introduce Apellido: ");
        while (!scanner.hasNext(patronApellido)) {
            System.out.println("formato incorrecto");
            scanner.next();
            System.out.print("Introduce Apellido: ");
        }
        String apellido = scanner.next(patronApellido);
        ///EDAD
        Pattern patronEdad = Pattern.compile("[0-9]{1,3}");
        System.out.print("Introduce la edad: ");
        while (!scanner.hasNext(patronEdad)) {
            System.out.println("formato incorrecto");
            scanner.next();
            System.out.print("Introduce la edad: ");
        }
        String edadTxt = scanner.next(patronEdad);
        int edad = Integer.parseInt(edadTxt);

        ////EMAIL
        Pattern patronEmail = Pattern.compile("[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}");
        System.out.print("Introduce emial (ejemple@example.com): ");
        while (!scanner.hasNext(patronEmail)) {
            System.out.println("Formato incorrecto.");
            scanner.next();
            System.out.print("Introduce emial (ejemple@example.com): ");
        }
        String email = scanner.next(patronEmail);

        ///NOMBRE DE USUARIO
        Pattern patronNombreUsuario = Pattern.compile("[a-zA-Z0-9_]{4,20}");
        System.out.print("Introduce Nombre de Usuario: ");
        while (!scanner.hasNext(patronNombreUsuario)) {
            System.out.println("Formato incorrecto minimo 4 caracteres maximo 20.");
            scanner.next();
            System.out.print("Introduce Nombre de Usuario: ");
        }
        String user = scanner.next(patronNombreUsuario);

        ///PASSWORD
        Pattern patronPassword = Pattern.compile("(?=.*[a-zA-Z])(?=.*[0-9]).{8,}");
        System.out.print("Introduce password: ");
        while (!scanner.hasNext(patronNombreUsuario)) {
            System.out.println("Password incorrecto (mínimo 8 caracteres, una letra y un número");
            scanner.next();
            System.out.print("Introduce password: ");
        }
        String password = scanner.next(patronNombreUsuario);



        return new Usuario(nombre, apellido, edad, email, user, password);

    }

    public Usuario iniciarSession(Scanner scanner) {
        System.out.println("--- INICIO DE SESION ---");

        System.out.print("Usuario: ");
        String usuario = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();
        return new Usuario(null, null, 0, null, usuario, password);

    }

}
