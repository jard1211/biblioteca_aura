package med.voll.api.service;

import med.voll.api.entity.Autor;
import med.voll.api.repository.AutorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AutorService {

    private final AutorRepository autorRepository;

    public AutorService(AutorRepository autorRepository) {
        this.autorRepository = autorRepository;
    }

    @Transactional(readOnly = true)
    public List<Autor> listarTodos() {
        return autorRepository.findAllWithLibros();
    }

    @Transactional(readOnly = true)
    public List<Autor> listarVivosEnAnio(Integer anio) {
        return autorRepository.findAutoresVivosEnAnio(anio);
    }

    @Transactional(readOnly = true)
    public Optional<Autor> buscarPorNombre(String nombre) {
        return autorRepository.findByNombreIgnoreCase(nombre);
    }

    @Transactional
    public Autor guardar(Autor autor) {
        return autorRepository.save(autor);
    }
}
