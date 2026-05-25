package com.retoensena.hackaton_platform.controllers; // Ajusta el paquete a tu proyecto

import com.retoensena.hackaton_platform.dto.MensajeDTO;
import com.retoensena.hackaton_platform.entities.Mensaje;
import com.retoensena.hackaton_platform.repositories.MensajeRepository;
import com.retoensena.hackaton_platform.repositories.EquipoRepository; // Asumo que tienes estos repositorios
import com.retoensena.hackaton_platform.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;

@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate; // Nos permite enviar mensajes a salas específicas desde código

    @Autowired
    private MensajeRepository mensajeRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EquipoRepository equipoRepository;

    /**
     * Escucha los mensajes enviados por el cliente a: /app/chat.enviar.{equipoId}
     */
    @MessageMapping("/chat.enviar.{equipoId}")
    public void enviarMensaje(@DestinationVariable Long equipoId, @Payload MensajeDTO mensajeDTO) {

        Mensaje mensaje = new Mensaje();
        mensaje.setContenido(mensajeDTO.getContenido());
        mensaje.setFechaEnvio(LocalDateTime.now()); // Hora exacta del servidor

        // Buscamos el usuario y el equipo en la base de datos para mapear las relaciones del objeto
        // Ajusta los métodos findById según tengas configurados tus repositorios opcionales
        mensaje.setUsuario(usuarioRepository.findById(mensajeDTO.getUsuarioId()).orElse(null));
        mensaje.setEquipo(equipoRepository.findById(equipoId).orElse(null));

        // 1. Guardamos el mensaje de forma persistente en MySQL de Railway
        if (mensaje.getUsuario() != null && mensaje.getEquipo() != null) {
            mensajeRepository.save(mensaje);
        }

        // 2. Preparamos el objeto final que enviaremos a la sala del equipo por WebSocket
        // Metemos el nombre del remitente para que el frontend sepa quién lo ha escrito
        assert mensaje.getUsuario() != null;
        mensajeDTO.setRemitenteNombre(mensaje.getUsuario().getNombre());
        mensajeDTO.setFechaFormateada(mensaje.getFechaEnvio().toString());

        // 3. Retransmitimos el mensaje en tiempo real a todos los suscritos a la sala del equipo:
        // Ruta destino: /topic/equipo/5
        messagingTemplate.convertAndSend("/topic/equipo/" + equipoId, mensajeDTO);
    }
}