package com.museo.smithsonian.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.museo.smithsonian.entity.Bitacora;

@Repository
public interface BitacoraRepository extends JpaRepository<Bitacora, Long> {

    List<Bitacora> findByAccionContainingIgnoreCase(String accion);

    List<Bitacora> findByUsuarioId(Long usuarioId);

}

