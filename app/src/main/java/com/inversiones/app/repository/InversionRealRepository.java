package com.inversiones.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.inversiones.app.model.InversionReal;

public interface InversionRealRepository extends JpaRepository<InversionReal, Long> {

    List<InversionReal> findByUsuarioId(Long usuarioId);

}