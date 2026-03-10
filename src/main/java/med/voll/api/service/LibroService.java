package med.voll.api.service;

import med.voll.api.dto.DatosAutor;
import med.voll.api.dto.DatosLibro;
import med.voll.api.dto.DatosRespuestaGutendex;
import med.voll.api.entity.Autor;
import med.voll.api.entity.Libro;
import med.voll.api.repository.LibroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class LibroService {

    private static final String GUTENDEX_URL = "https://gutendex.com/books/?search=";

    private final LibroRepository libroRepository;
    private final AutorService autorService;
    private final ConsumoApiService consumoApiService;

    public LibroService(LibroRepository libroRepository,
                        AutorService autorService,
                        ConsumoApiService consumoApiService) {
        this.libroRepository = libroRepository;
        this.autorService = autorService;
        this.consumoApiService = consumoApiService;
    }

    @Transactional
    public Optional<Libro> buscarYGuardarLibro(String titulo) {
        String url = GUTENDEX_URL + titulo.replace(" ", "%20");
        String json = consumoApiService.obtenerDatos(url);
        DatosRespuestaGutendex respuesta = consumoApiService.convertirDatos(json, DatosRespuestaGutendex.class);

        if (respuesta.resultados() == null || respuesta.resultados().isEmpty()) {
            return Optional.empty();
        }

        DatosLibro datosLibro = respuesta.resultados().get(0);

        if (libroRepository.existsByTituloIgnoreCase(datosLibro.titulo())) {
            System.out.println("\nEl libro ya se encuentra registrado en la base de datos.");
            return libroRepository.findByTituloIgnoreCase(datosLibro.titulo());
        }

        Autor autor = resolverAutor(datosLibro);

        String idioma = (datosLibro.idiomas() != null && !datosLibro.idiomas().isEmpty())
                ? datosLibro.idiomas().get(0)
                : "desconocido";

        Libro libro = new Libro(
                datosLibro.titulo(),
                idioma,
                datosLibro.numeroDescargas(),
                autor
        );

        return Optional.of(libroRepository.save(libro));
    }

    private Autor resolverAutor(DatosLibro datosLibro) {
        if (datosLibro.autores() == null || datosLibro.autores().isEmpty()) {
            return autorService.buscarPorNombre("Desconocido")
                    .orElseGet(() -> autorService.guardar(new Autor("Desconocido", null, null)));
        }

        DatosAutor datosAutor = datosLibro.autores().get(0);
        return autorService.buscarPorNombre(datosAutor.nombre())
                .orElseGet(() -> autorService.guardar(
                        new Autor(datosAutor.nombre(), datosAutor.fechaNacimiento(), datosAutor.fechaMuerte())
                ));
    }

    @Transactional(readOnly = true)
    public List<Libro> listarTodos() {
        return libroRepository.findAllWithAutor();
    }

    @Transactional(readOnly = true)
    public List<Libro> listarPorIdioma(String idioma) {
        return libroRepository.findByIdioma(idioma);
    }
}
