package com.inversiones.app.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.inversiones.app.exception.SaldoInsuficienteException;
import com.inversiones.app.model.InversionReal;
import com.inversiones.app.model.Usuario;
import com.inversiones.app.repository.InversionRealRepository;
import com.inversiones.app.repository.UsuarioRepository;

@Service
public class InversionRealService {

    @Autowired
    private InversionRealRepository repo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    public InversionReal invertir(String email, double monto, String tipo) {

        Usuario usuario = usuarioRepo.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (monto <= 0) {
            throw new RuntimeException("Monto inválido");
        }

        if (usuario.getSaldo() < monto) {
            throw new SaldoInsuficienteException("Saldo insuficiente");
        }

        usuario.setSaldo(usuario.getSaldo() - monto);
        usuarioRepo.save(usuario);

        InversionReal inv = new InversionReal();
        inv.setMonto(monto);
        inv.setTipo(tipo);
        inv.setUsuario(usuario);

        return repo.save(inv);
    }

    public List<InversionReal> listarPorEmail(String email) {

        Usuario usuario = usuarioRepo.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return repo.findByUsuarioId(usuario.getId());
    }
}