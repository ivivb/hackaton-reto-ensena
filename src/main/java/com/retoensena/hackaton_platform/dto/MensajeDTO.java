package com.retoensena.hackaton_platform.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class MensajeDTO {
    private String contenido;
    private Long usuarioId;
    private String remitenteNombre;
    private String fechaFormateada;
}