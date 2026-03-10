package med.voll.api.repository;

import med.voll.api.entity.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {

    Optional<Libro> findByTituloIgnoreCase(String titulo);

    boolean existsByTituloIgnoreCase(String titulo);

    @Query("""
           SELECT l FROM Libro l
           WHERE LOWER(l.idioma) = LOWER(:idioma)
           ORDER BY l.titulo ASC
           """)
    List<Libro> findByIdioma(@Param("idioma") String idioma);

    @Query("SELECT l FROM Libro l JOIN FETCH l.autor ORDER BY l.titulo ASC")
    List<Libro> findAllWithAutor();
}
