package com.retoensena.hackaton_platform.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker // Activa el servidor de mensajería WebSocket
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Este es el punto de conexión al que se unirá el frontend
        // Usamos setAllowedOriginPatterns("*") para evitar problemas de CORS al desplegar en Railway
        registry.addEndpoint("/ws-chat")
                .setAllowedOriginPatterns("*")
                .withSockJS(); // Permite compatibilidad si el navegador es antiguo
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Prefijo para las salas de chat (donde el cliente se SUSCRIBE para escuchar mensajes)
        // Los clientes escucharán en rutas como: /topic/equipo/5
        registry.enableSimpleBroker("/topic");

        // Prefijo para los mensajes que el cliente ENVÍA hacia el servidor
        // El cliente mandará los mensajes a rutas como: /app/chat.enviar
        registry.setApplicationDestinationPrefixes("/app");
    }
}