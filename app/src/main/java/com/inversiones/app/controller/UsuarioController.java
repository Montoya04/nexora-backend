package com.inversiones.app.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.inversiones.app.model.Usuario;
import com.inversiones.app.repository.UsuarioRepository;
import com.inversiones.app.security.JwtUtil;
import com.inversiones.app.service.UsuarioService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/usuarios")
@CrossOrigin(origins = "http://localhost:3000")
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UsuarioService service;

    // OBTENER USUARIO + TOKEN
    @GetMapping("/me")
    public ResponseEntity<?> getUser(@RequestParam String email) {

        Usuario user = usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String token = jwtUtil.generateToken(email);

        return ResponseEntity.ok(Map.of(
            "usuario", user,
            "token", token
        ));
    }

    // RECARGAR SALDO
    @PostMapping("/recargar")
    public ResponseEntity<?> recargar(HttpServletRequest request,
                                      @RequestParam double monto) {

        String email = (String) request.getAttribute("email");

        if (email == null) {
            return ResponseEntity.status(401).body("No autorizado");
        }

        Usuario user = usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        user.setSaldo(user.getSaldo() + monto);

        usuarioRepository.save(user);

        return ResponseEntity.ok(user);
    }

    // OBTENER USUARIO POR ID
    @GetMapping("/{id}")
    public Usuario obtener(@PathVariable Long id) {
        return service.buscarPorId(id);
    }
}