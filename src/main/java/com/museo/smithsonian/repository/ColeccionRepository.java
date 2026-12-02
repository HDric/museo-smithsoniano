
package com.museo.smithsonian.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.museo.smithsonian.entity.Coleccion;

@Repository
public interface ColeccionRepository extends JpaRepository<Coleccion, Long> {

    List<Coleccion> findByActivaTrue();

    Optional<Coleccion> findByIdAndActivaTrue(Long id);

    boolean existsByNombre(String nombre);

    List<Coleccion> findByCategoriaIgnoreCase(String categoria);

    List<Coleccion> findByNombreContainingIgnoreCase(String nombre);

}
