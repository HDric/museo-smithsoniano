package com.museo.smithsonian.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.museo.smithsonian.entity.Exposicion;

@Repository
public interface ExposicionRepository extends JpaRepository<Exposicion, Long> {

    List<Exposicion> findByActivaTrue();

    Optional<Exposicion> findByIdAndActivaTrue(Long id);

    boolean existsByTitulo(String titulo);

    List<Exposicion> findByTituloContainingIgnoreCase(String titulo);

}
