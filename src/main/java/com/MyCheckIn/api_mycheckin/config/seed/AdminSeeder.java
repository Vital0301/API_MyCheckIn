package com.MyCheckIn.api_mycheckin.config.seed;

import com.MyCheckIn.api_mycheckin.model.usuario.Role;
import com.MyCheckIn.api_mycheckin.model.usuario.Usuario;
import com.MyCheckIn.api_mycheckin.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminSeeder {

    @Bean
    public CommandLineRunner criarAdminInicial(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            String emailAdmin = "admin@mycheckin.com";

            if (!usuarioRepository.existsByEmail(emailAdmin)) {
                Usuario admin = new Usuario();
                admin.setNome("Administrador");
                admin.setEmail(emailAdmin);
                admin.setSenha(passwordEncoder.encode("123456"));
                admin.setAtivo(true);
                admin.setRole(Role.ADMIN);

                usuarioRepository.save(admin);
            }
        };
    }
}