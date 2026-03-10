package med.voll.api.principal;

import med.voll.api.entity.Autor;
import med.voll.api.entity.Libro;
import med.voll.api.service.AutorService;
import med.voll.api.service.LibroService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class Principal {

    private final LibroService libroService;
    private final AutorService autorService;
    private final Scanner scanner = new Scanner(System.in);

    public Principal(LibroService libroService, AutorService autorService) {
        this.libroService = libroService;
        this.autorService = autorService;
    }

    public void mostrarMenu() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("""
                    
                    ╔══════════════════════════════╗
                    ║         L I T E R A L U R A  ║
                    ╚══════════════════════════════╝
                    1 - Buscar libro por título
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un año
                    5 - Listar libros por idioma
                    0 - Salir
                    """);
            System.out.print("Selecciona una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Opción inválida. Ingresa un número.");
                continue;
            }

            switch (opcion) {
                case 1 -> buscarLibroPorTitulo();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivosEnAnio();
                case 5 -> listarLibrosPorIdioma();
                case 0 -> System.out.println("\n¡Hasta luego!");
                default -> System.out.println("Opción no válida. Intenta de nuevo.");
            }
        }
    }

    private void buscarLibroPorTitulo() {
        System.out.print("\nIngresa el título del libro: ");
        String titulo = scanner.nextLine().trim();

        if (titulo.isBlank()) {
            System.out.println("⚠ El título no puede estar vacío.");
            return;
        }

        System.out.println("\nBuscando en Gutendex...");
        try {
            Optional<Libro> libroOpt = libroService.buscarYGuardarLibro(titulo);
            if (libroOpt.isPresent()) {
                System.out.println("\n✔ Libro encontrado:");
                System.out.println(libroOpt.get());
            } else {
                System.out.println("\n✘ Libro no encontrado.");
            }
        } catch (Exception e) {
            System.out.println("✘ Error al buscar el libro: " + e.getMessage());
        }
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroService.listarTodos();
        if (libros.isEmpty()) {
            System.out.println("\nNo hay libros registrados aún.");
            return;
        }
        System.out.println("\n══════ LIBROS REGISTRADOS ══════");
        libros.forEach(System.out::println);
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorService.listarTodos();
        if (autores.isEmpty()) {
            System.out.println("\nNo hay autores registrados aún.");
            return;
        }
        System.out.println("\n══════ AUTORES REGISTRADOS ══════");
        autores.forEach(System.out::println);
    }

    private void listarAutoresVivosEnAnio() {
        System.out.print("\nIngresa el año: ");
        try {
            int anio = Integer.parseInt(scanner.nextLine().trim());
            List<Autor> autores = autorService.listarVivosEnAnio(anio);
            if (autores.isEmpty()) {
                System.out.println("\nNo se encontraron autores vivos en el año " + anio + ".");
                return;
            }
            System.out.println("\n══════ AUTORES VIVOS EN " + anio + " ══════");
            autores.forEach(System.out::println);
        } catch (NumberFormatException e) {
            System.out.println("⚠ Año inválido. Ingresa un número entero.");
        }
    }

    private void listarLibrosPorIdioma() {
        System.out.println("""
                
                Idiomas disponibles:
                  ES - Español
                  EN - Inglés
                  FR - Francés
                  PT - Portugués
                """);
        System.out.print("Ingresa el código del idioma: ");
        String idioma = scanner.nextLine().trim().toLowerCase();

        if (!List.of("es", "en", "fr", "pt").contains(idioma)) {
            System.out.println("Idioma no válido. Usa: ES, EN, FR o PT.");
            return;
        }

        List<Libro> libros = libroService.listarPorIdioma(idioma);
        if (libros.isEmpty()) {
            System.out.println("\nNo hay libros registrados en el idioma: " + idioma.toUpperCase());
            return;
        }
        System.out.println("\n══════ LIBROS EN " + idioma.toUpperCase() + " ══════");
        libros.forEach(System.out::println);
    }
}
