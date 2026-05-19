package com.inversiones.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.inversiones.app.model.Factura;
import com.inversiones.app.model.Usuario;

public interface FacturaRepository extends JpaRepository<Factura, Long> {

    List<Factura> findByUsuario(Usuario usuario);
}