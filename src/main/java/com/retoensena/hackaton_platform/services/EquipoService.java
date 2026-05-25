package com.retoensena.hackaton_platform.services;

import com.retoensena.hackaton_platform.entities.Equipo;
import com.retoensena.hackaton_platform.entities.Usuario;
import com.retoensena.hackaton_platform.repositories.EquipoRepository;
import com.retoensena.hackaton_platform.repositories.MensajeRepository;
import com.retoensena.hackaton_platform.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class EquipoService {

    @Autowired
    private EquipoRepository equipoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MensajeRepository mensajeRepository;

    @Transactional
    public void crearEquipo(String nombre, Usuario creador) {
        Equipo equipo = new Equipo();
        equipo.setNombre(nombre);
        equipo.setCodigoInvitacion(generarCodigoAleatorio());
        equipo.setCreador(creador);

        equipoRepository.save(equipo);

        creador.setEquipo(equipo);
        usuarioRepository.save(creador);
    }

    private String generarCodigoAleatorio() {
        return java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    @Transactional
    public boolean unirseAEquipo(String codigo, Usuario usuario) {
        Equipo equipo = equipoRepository.findByCodigoInvitacion(codigo);

        if (equipo != null) {
            // REGLA DE NEGOCIO: Validar que el equipo no esté lleno (Max 4 personas)
            if (equipo.getIntegrantes().size() >= 4) {
                return false; // Retorna false para que el controller muestre error
            }

            usuario.setEquipo(equipo);
            usuarioRepository.save(usuario);
            return true;
        }
        return false;
    }

    @Transactional
    public void salirDeEquipo(Usuario usuario) {
        Equipo equipo = usuario.getEquipo();
        if (equipo == null) return;

        // Desvinculamos al usuario de su equipo actual
        usuario.setEquipo(null);
        usuarioRepository.save(usuario);

        // REGLA DE NEGOCIO: Si el que se sale era el creador, disolvemos el equipo entero
        if (equipo.getCreador() != null && equipo.getCreador().getId().equals(usuario.getId())) {
            // Liberamos al resto de miembros si los hubiera
            for (Usuario miembro : equipo.getIntegrantes()) {
                miembro.setEquipo(null);
                usuarioRepository.save(miembro);
            }
            equipoRepository.delete(equipo);
        }
    }

    @Transactional
    public void eliminarEquipo(Equipo equipo) {
        // 1. Buscamos a todos los miembros de ese equipo
        List<Usuario> miembros = equipo.getIntegrantes();

        mensajeRepository.deleteAll(mensajeRepository.findByEquipoIdOrderByFechaEnvioAsc(equipo.getId()));

        // 2. Los liberamos (ponemos su equipo a null)
        for (Usuario miembro : miembros) {
            miembro.setEquipo(null);
            usuarioRepository.save(miembro);
        }

        // 3. Ahora que el equipo no tiene "dueños", lo borramos
        equipoRepository.delete(equipo);
    }

    @Transactional
    public void disolverEquipo(Long equipoId) {
        Equipo equipo = equipoRepository.findById(equipoId).orElse(null);
        if (equipo == null) return;

        mensajeRepository.deleteAll(mensajeRepository.findByEquipoIdOrderByFechaEnvioAsc(equipoId));
        // Desvinculamos a todos los integrantes antes de borrar el equipo
        for (Usuario miembro : equipo.getIntegrantes()) {
            miembro.setEquipo(null);
            usuarioRepository.save(miembro);
        }

        // Eliminamos el registro del equipo de la base de datos
        equipoRepository.delete(equipo);
    }

    @Transactional
    public void expulsarMiembro(Long usuarioId, String emailSolicitante) {
        Usuario miembro = usuarioRepository.findById(usuarioId).orElse(null);
        if (miembro == null || miembro.getEquipo() == null) return;

        Equipo equipo = miembro.getEquipo();
        Usuario solicitante = usuarioRepository.findByEmail(emailSolicitante);
        if (solicitante == null) return;

        boolean esMentor = "ROLE_MENTOR".equals(solicitante.getRol());
        boolean esLider = equipo.getCreador() != null && equipo.getCreador().getId().equals(solicitante.getId());

        // Si es el Mentor o el Líder del equipo, tiene permiso
        if (esMentor || esLider) {
            // Si el que se va (o al que echan) es el líder/creador, disolvemos el equipo entero
            if (equipo.getCreador() != null && equipo.getCreador().getId().equals(miembro.getId())) {
                // Desvinculamos a todos y borramos equipo
                for (Usuario u : equipo.getIntegrantes()) {
                    u.setEquipo(null);
                    usuarioRepository.save(u);
                }
                equipoRepository.delete(equipo);
            } else {
                // Si es un alumno normal, simplemente lo sacamos del equipo
                miembro.setEquipo(null);
                usuarioRepository.save(miembro);
            }
        }
    }
}