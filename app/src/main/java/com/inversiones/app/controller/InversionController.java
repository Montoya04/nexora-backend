package com.inversiones.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.inversiones.app.model.InversionReal;
import com.inversiones.app.service.InversionRealService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/inversiones")
public class InversionController {

    @Autowired
    private InversionRealService service;

    @PostMapping
    public ResponseEntity<?> invertir(
            HttpServletRequest request,
            @RequestParam double monto,
            @RequestParam String tipo) {

        String email = (String) request.getAttribute("email");

        if (email == null) {
            return ResponseEntity.status(401).body("No autorizado");
        }

        return ResponseEntity.ok(service.invertir(email, monto, tipo));
    }

    @GetMapping
    public ResponseEntity<?> listar(HttpServletRequest request) {

        String email = (String) request.getAttribute("email");

        if (email == null) {
            return ResponseEntity.status(401).body("No autorizado");
        }

        List<InversionReal> lista = service.listarPorEmail(email);
        return ResponseEntity.ok(lista);
    }
}