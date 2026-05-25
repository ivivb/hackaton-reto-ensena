package com.retoensena.hackaton_platform.repositories; // Ajusta el paquete

import com.retoensena.hackaton_platform.entities.Mensaje;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MensajeRepository extends JpaRepository<Mensaje, Long> {

    // Este método nos traerá el historial de mensajes de un equipo ordenados cronológicamente
    List<Mensaje> findByEquipoIdOrderByFechaEnvioAsc(Long equipoId);

    List<Mensaje> findByUsuarioId(Long usuarioId);
}