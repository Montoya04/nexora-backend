package com.inversiones.app.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.inversiones.app.model.Usuario;
import com.inversiones.app.repository.UsuarioRepository;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repo;

    // GUARDAR USUARIO
    public Usuario guardar(Usuario usuario) {
        return repo.save(usuario);
    }

    // LISTAR USUARIOS
    public List<Usuario> listar() {
        return repo.findAll();
    }

    // BUSCAR POR EMAIL
    public Usuario buscarPorEmail(String email) {

        return repo.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    // BUSCAR POR ID
    public Usuario buscarPorId(Long id) {

        return repo.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    // SUMAR SALDO
    public Usuario actualizarSaldo(String email, double monto) {

        Usuario user = buscarPorEmail(email);

        user.setSaldo(user.getSaldo() + monto);

        return repo.save(user);
    }

    // DESCONTAR SALDO
    public Usuario descontarSaldo(String email, double monto) {

        Usuario user = buscarPorEmail(email);

        if (user.getSaldo() < monto) {
            throw new RuntimeException("Saldo insuficiente");
        }

        user.setSaldo(user.getSaldo() - monto);

        return repo.save(user);
    }
}