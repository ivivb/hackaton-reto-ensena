package com.retoensena.hackaton_platform.services;

import com.retoensena.hackaton_platform.entities.Equipo;
import com.retoensena.hackaton_platform.entities.Usuario;
import com.retoensena.hackaton_platform.repositories.EquipoRepository;
import com.retoensena.hackaton_platform.repositories.MensajeRepository;
import com.retoensena.hackaton_platform.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    @Autowired
    private EquipoRepository equipoRepository;
    @Autowired
    private MensajeRepository mensajeRepository;

    /**
     * Guarda un nuevo usuario en la base de datos.
     * Encripta la contraseña del usuario antes de enviarla a base de datos
     */
    public void guardarUsuario(Usuario usuario) {
        // Encriptamos la contraseña (importante tener BCrypt activo)
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        // Si por algún motivo el rol llega vacío, ponemos ALUMNO por seguridad
        if (usuario.getRol() == null || usuario.getRol().isEmpty()) {
            usuario.setRol("ALUMNO");
        }

        usuarioRepository.save(usuario);
    }

    /**
     * Elimina un usuario por completo de la plataforma.
     * Si el usuario es el líder de un equipo, disuelve el equipo para sus integrantes.
     * Si es un miembro común, simplemente lo desvincula antes de borrarlo.
     */
    @Transactional
    public void eliminarUsuarioDePlataforma(Usuario usuario) {
        if (usuario == null) {
            return;
        }

        Equipo equipo = usuario.getEquipo();

        if (equipo != null) {
            // REGLA DE NEGOCIO: Si el usuario que se da de baja es el Líder/Creador
            if (equipo.getCreador() != null && equipo.getCreador().getId().equals(usuario.getId())) {

                mensajeRepository.deleteAll(mensajeRepository.findByEquipoIdOrderByFechaEnvioAsc(equipo.getId()));
                // Liberamos a todos los integrantes pasándolos a null antes de destruir el contenedor
                for (Usuario miembro : equipo.getIntegrantes()) {
                    miembro.setEquipo(null);
                    usuarioRepository.save(miembro);
                }

                // Borramos el registro del equipo de la base de datos
                equipoRepository.delete(equipo);

            } else {

                mensajeRepository.deleteAll(mensajeRepository.findByUsuarioId(usuario.getId()));
                // Si es un participante común, rompemos su relación con el equipo primero
                usuario.setEquipo(null);
                usuarioRepository.save(usuario);
            }
        }else {
            mensajeRepository.deleteAll(mensajeRepository.findByUsuarioId(usuario.getId()));
        }

        // Una vez limpio el árbol de relaciones físicas, eliminamos al usuario
        usuarioRepository.delete(usuario);
    }

}