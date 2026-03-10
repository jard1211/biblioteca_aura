package med.voll.api.repository;

import med.voll.api.entity.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AutorRepository extends JpaRepository<Autor, Long> {

    Optional<Autor> findByNombreIgnoreCase(String nombre);

    @Query("""
           SELECT a FROM Autor a
           WHERE (:anio IS NULL
               OR (a.fechaNacimiento IS NOT NULL AND a.fechaNacimiento <= :anio
               AND (a.fechaMuerte IS NULL OR a.fechaMuerte >= :anio)))
           ORDER BY a.nombre ASC
           """)
    List<Autor> findAutoresVivosEnAnio(@Param("anio") Integer anio);

    @Query("SELECT a FROM Autor a LEFT JOIN FETCH a.libros ORDER BY a.nombre ASC")
    List<Autor> findAllWithLibros();
}
