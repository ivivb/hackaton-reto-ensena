package com.retoensena.hackaton_platform.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "usuarios")
@Data
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    private String nombre;

    private String rol; // Ejemplo: "ALUMNO", "MENTOR", "ADMIN"

    @ManyToOne
    @JoinColumn(name = "equipo_id")
    private Equipo equipo;
}