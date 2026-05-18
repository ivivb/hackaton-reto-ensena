package com.retoensena.hackaton_platform.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Table(name = "equipos")
@Data
public class Equipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    private String codigoInvitacion;

    @OneToMany(mappedBy = "equipo")
    private List<Usuario> integrantes;

    @ManyToOne
    @JoinColumn(name = "creador_id")
    private Usuario creador;

    private String proyectoNombre;
    private String proyectoDescripcion;
    private String proyectoUrl;

    private Integer puntuacion;

}