package com.retoensena.hackaton_platform.repositories;

import com.retoensena.hackaton_platform.entities.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface EquipoRepository extends JpaRepository<Equipo, Long> {
    // Buscador para que los alumnos se unan usando el código
    Equipo findByCodigoInvitacion(String codigoInvitacion);

    long count();

    // 2. Cuenta cuántos equipos tienen el campo proyectoNombre relleno
    long countByProyectoNombreIsNotNull();

    // 3. Calcula la nota media (usamos una consulta JPQL personalizada)
    @Query("SELECT AVG(e.puntuacion) FROM Equipo e WHERE e.puntuacion IS NOT NULL")
    Double obtenerNotaMediaGlobal();

    Equipo findByNombre(String nombre);
}