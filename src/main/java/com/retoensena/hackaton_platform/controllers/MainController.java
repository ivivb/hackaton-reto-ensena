package com.retoensena.hackaton_platform.controllers;

import com.retoensena.hackaton_platform.entities.Equipo;
import com.retoensena.hackaton_platform.entities.Usuario;
import com.retoensena.hackaton_platform.repositories.EquipoRepository;
import com.retoensena.hackaton_platform.repositories.MensajeRepository;
import com.retoensena.hackaton_platform.repositories.UsuarioRepository;
import com.retoensena.hackaton_platform.services.EquipoService;
import com.retoensena.hackaton_platform.services.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
public class MainController {

    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private EquipoService equipoService;
    @Autowired
    private EquipoRepository equipoRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private MensajeRepository mensajeRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        // 1. Buscamos al usuario que ha hecho login
        Usuario usuario = usuarioRepository.findByEmail(principal.getName());
        // 2. Si es mentor, lo redirigimos fuera de aquí
        if ("MENTOR".equals(usuario.getRol())) {
            return "redirect:/admin/equipos";
        }
        // Metemos el objeto usuario en el modelo para que el HTML lo vea
        model.addAttribute("usuario", usuario);

        if (usuario.getEquipo() != null) {
            // Buscamos los mensajes en MySQL de Railway ordenados por fecha
            Long equipoId = usuario.getEquipo().getId();
            java.util.List<com.retoensena.hackaton_platform.entities.Mensaje> historial =
                    mensajeRepository.findByEquipoIdOrderByFechaEnvioAsc(equipoId);

            model.addAttribute("historialChat", historial);
        } else {
            // Si no tiene equipo, mandamos una lista vacía para evitar valores null en Thymeleaf
            model.addAttribute("historialChat", new java.util.ArrayList<>());
        }

        return "dashboard-alumno";
    }

    @GetMapping("/")
    public String inicio() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "registro"; // Nueva ruta para ver el formulario
    }

    @PostMapping("/registrar")
    public String registrar(@ModelAttribute Usuario usuario) {
        // 1. REGLA DE NEGOCIO: Comprobar si el correo electrónico ya está en uso
        Usuario usuarioExistente = usuarioRepository.findByEmail(usuario.getEmail());
        if (usuarioExistente != null) {
            return "redirect:/registro?error_email_duplicado";
        }

        // 2. Si el correo está libre, procedemos a encriptar contraseña, asignar rol y guardar
        // (Ajusta estas líneas si tu lógica interna cambia los nombres de los métodos)
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setRol("ALUMNO"); // O el rol por defecto que le estés metiendo

        usuarioRepository.save(usuario);

        // Redirigimos al login avisando de que el registro fue un éxito
        return "redirect:/login?registrado";
    }

    @PostMapping("/unirse-equipo")
    public String unirseAEquipo(@RequestParam String codigo, Principal principal) {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName());

        // Si el código está vacío
        if (codigo == null || codigo.trim().isEmpty()) {
            return "redirect:/dashboard?error_vacio";
        }

        boolean exito = equipoService.unirseAEquipo(codigo.toUpperCase().trim(), usuario);

        if (exito) {
            return "redirect:/dashboard?exito_unir";
        } else {
            return "redirect:/dashboard?error_codigo"; // Código no existe o equipo lleno
        }
    }

    @PostMapping("/crear-equipo")
    public String crearEquipo(@RequestParam String nombreEquipo, Principal principal) {
        // 1. Validación de campo vacío o espacios en blanco
        if (nombreEquipo == null || nombreEquipo.trim().isEmpty()) {
            return "redirect:/dashboard?error_nombre";
        }

        // 2. REGLA DE NEGOCIO: Evitar que existan dos equipos con el mismo nombre
        Equipo equipoExistente = equipoRepository.findByNombre(nombreEquipo.trim());
        if (equipoExistente != null) {
            return "redirect:/dashboard?error_equipo_duplicado";
        }

        // 3. Si todo está correcto, recuperamos al usuario en sesión y creamos el grupo
        Usuario creador = usuarioRepository.findByEmail(principal.getName());
        equipoService.crearEquipo(nombreEquipo.trim(), creador);

        return "redirect:/dashboard?exito_crear";
    }

    @GetMapping("/admin/equipos")
    public String listarEquipos(Model model) {
        // Listado de equipos para la tabla
        model.addAttribute("equipos", equipoRepository.findAll());

        // Cálculos para los widgets informativos
        long totalEquipos = equipoRepository.count();
        long entregados = equipoRepository.countByProyectoNombreIsNotNull();
        Double notaMediaRaw = equipoRepository.obtenerNotaMediaGlobal();

        // Si no hay notas puestas, la media sería null; controlamos que devuelva 0
        double notaMedia = (notaMediaRaw != null) ? Math.round(notaMediaRaw * 10.0) / 10.0 : 0.0;

        // Enviamos los datos agregados a la vista
        model.addAttribute("totalEquipos", totalEquipos);
        model.addAttribute("proyectosEntregados", entregados);
        model.addAttribute("notaMedia", notaMedia);

        return "admin-equipos";
    }

    @GetMapping("/admin/equipo/{id}")
    public String verDetalleEquipo(@PathVariable Long id, Model model, Principal principal) {
        Equipo equipo = equipoRepository.findById(id).orElse(null);
        if (equipo == null) {
            return "redirect:/admin/equipos";
        }
        model.addAttribute("equipo", equipo);

        model.addAttribute("historialChat", mensajeRepository.findByEquipoIdOrderByFechaEnvioAsc(id));

        Usuario mentorLogueado = usuarioRepository.findByEmail(principal.getName());
        model.addAttribute("usuario", mentorLogueado);

        return "admin-detalle-equipo";
    }

    @PostMapping("/salir-equipo")
    public String salirEquipo(Principal principal) {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName());
        equipoService.salirDeEquipo(usuario);
        return "redirect:/dashboard";
    }

    @PostMapping("/eliminar-equipo")
    public String eliminarEquipo(Principal principal) {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName());
        if (usuario.getEquipo() != null) {
            equipoService.eliminarEquipo(usuario.getEquipo());
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/guardar-proyecto")
    public String guardarProyecto(@RequestParam String nombre,
                                  @RequestParam String descripcion,
                                  @RequestParam String url,
                                  Principal principal) {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName());
        Equipo equipo = usuario.getEquipo();

        if (equipo != null) {
            // Validación básica: Si introducen URL, debe contener un punto o empezar por http
            if (url != null && !url.trim().isEmpty() && !url.contains(".")) {
                return "redirect:/dashboard?error_url"; // Redirige con bandera de error
            }

            equipo.setProyectoNombre(nombre);
            equipo.setProyectoDescripcion(descripcion);
            equipo.setProyectoUrl(url.trim());
            equipoRepository.save(equipo);
        }

        return "redirect:/dashboard?guardado";
    }

    @PostMapping("/admin/puntuar")
    public String puntuarEquipo(@RequestParam Long equipoId, @RequestParam Integer nota) {
        Equipo equipo = equipoRepository.findById(equipoId).orElse(null);
        if (equipo != null) {
            equipo.setPuntuacion(nota);
            equipoRepository.save(equipo);
        }
        return "redirect:/admin/equipo/" + equipoId + "?puntuado";
    }

    // Acción del Mentor: Disolver el equipo completo
    @PostMapping("/admin/equipos/disolver/{id}")
    public String adminDisolverEquipo(@PathVariable Long id) {
        equipoService.disolverEquipo(id);
        return "redirect:/admin/equipos?disuelto";
    }

    @PostMapping("/equipos/expulsar/{id}")
    public String expulsarMiembro(@PathVariable Long id, Principal principal) {
        equipoService.expulsarMiembro(id, principal.getName());
        return "redirect:/dashboard?miembro_expulsado";
    }

    @PostMapping("/admin/equipos/expulsar/{id}")
    public String adminExpulsarMiembro(@PathVariable Long id) {
        // 1. Buscamos al usuario que se quiere expulsar
        Usuario miembro = usuarioRepository.findById(id).orElse(null);
        if (miembro == null) {
            return "redirect:/admin/equipos";
        }

        // 2. Guardamos el ID del equipo antes de vaciarlo
        Long equipoId = (miembro.getEquipo() != null) ? miembro.getEquipo().getId() : null;

        // 3. Como eres el Mentor (Administrador), saltamos la comprobación del servicio
        // y lo sacamos directamente de forma segura
        if (miembro.getEquipo() != null) {
            Equipo equipo = miembro.getEquipo();

            // Si el mentor expulsa al creador/líder, disolvemos el equipo entero
            if (equipo.getCreador() != null && equipo.getCreador().getId().equals(miembro.getId())) {
                for (Usuario u : equipo.getIntegrantes()) {
                    u.setEquipo(null);
                    usuarioRepository.save(u);
                }
                equipoRepository.delete(equipo);
                return "redirect:/admin/equipos?disuelto";
            } else {
                // Si es un participante común, lo desvinculamos de forma normal
                miembro.setEquipo(null);
                usuarioRepository.save(miembro);
            }
        }

        // 4. Redirección forzada al detalle exacto del equipo
        if (equipoId != null && equipoRepository.existsById(equipoId)) {
            return "redirect:/admin/equipo/" + equipoId;
        }

        return "redirect:/admin/equipos";
    }

    @GetMapping("/perfil")
    public String verPerfil(java.security.Principal principal, org.springframework.ui.Model model) {
        // Buscamos al usuario que tiene la sesión abierta por su email
        Usuario usuario = usuarioRepository.findByEmail(principal.getName());

        // Pasamos el objeto usuario al HTML de Thymeleaf
        model.addAttribute("usuario", usuario);

        // Buscará el archivo 'perfil.html' en src/main/resources/templates/
        return "perfil";
    }

    @PostMapping("/perfil/eliminar")
    public String eliminarCuenta(java.security.Principal principal, jakarta.servlet.http.HttpServletRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(principal.getName());

        if (usuario != null) {
            // Ejecutamos la baja con las reglas que pusimos en tu UsuarioService
            usuarioService.eliminarUsuarioDePlataforma(usuario);

            // Deslogueamos al usuario e invalidamos su sesión de Spring Security
            try {
                request.logout();
            } catch (jakarta.servlet.ServletException e) {
                // Control silencioso
            }
        }

        // Redirige al login avisando de que la cuenta ya no existe
        return "redirect:/login?cuenta_eliminada";
    }
}