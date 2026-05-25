package com.retoensena.hackaton_platform.config;

import com.retoensena.hackaton_platform.entities.Usuario;
import com.retoensena.hackaton_platform.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSetup implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Si no existe ningún mentor en la base de datos, creamos el administrador por defecto
        if (usuarioRepository.findByEmail("mentor@hackaton.com") == null) {
            Usuario mentor = new Usuario();
            mentor.setNombre("Mentor");
            mentor.setEmail("mentor@hackaton.com");
            // Se encripta de forma segura antes de ir a MySQL
            mentor.setPassword(passwordEncoder.encode("AdminReto2026*"));
            mentor.setRol("MENTOR");

            usuarioRepository.save(mentor);
            System.out.println("🚀 [INFO] Cuenta del Mentor inicial creada con éxito.");
        }
    }
}