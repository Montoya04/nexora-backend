package com.inversiones.app.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.inversiones.app.model.Usuario;
import com.inversiones.app.repository.UsuarioRepository;
import com.inversiones.app.security.JwtUtil;
import com.inversiones.app.service.EmailService;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private EmailService emailService;

    // LOGIN
    @PostMapping("/login")
    public Map<String, Object> login(
            @RequestParam String email,
            @RequestParam String password) {

        Usuario usuario = usuarioRepo.findByEmail(email).orElse(null);

        if (usuario == null || !usuario.getPassword().equals(password)) {
            throw new RuntimeException("Credenciales incorrectas");
        }

        String token = jwtUtil.generateToken(email);

        Map<String, Object> response = new HashMap<>();

        response.put("token", token);
        response.put("usuario", usuario);

        return response;
    }

    // REGISTER
    @PostMapping("/register")
    public Usuario register(
            @RequestParam String nombre,
            @RequestParam String email,
            @RequestParam String password) {

        // VALIDAR SI YA EXISTE
        if (usuarioRepo.findByEmail(email).isPresent()) {
            throw new RuntimeException("El correo ya está registrado");
        }

        Usuario usuario = new Usuario();

        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPassword(password);

        // SALDO INICIAL
        usuario.setSaldo(0.0);

        // GUARDAR USUARIO
        Usuario guardado = usuarioRepo.save(usuario);

        // ENVIAR CORREO DE BIENVENIDA
        emailService.enviarBienvenida(
                guardado.getEmail(),
                guardado.getNombre()
        );

        return guardado;
    }
}