package com.inversiones.app.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.inversiones.app.model.Factura;
import com.inversiones.app.service.FacturaService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/facturas")
@CrossOrigin(origins = "http://localhost:3000")
public class FacturaController {

    @Autowired
    private FacturaService service;

    // FACTURA MANUAL
    @PostMapping
    public ResponseEntity<?> crear(
            HttpServletRequest request,
            @RequestParam double valor,
            @RequestParam String descripcion,
            @RequestParam String categoria) {

        try {

            String email =
                    (String) request.getAttribute("email");

            if (email == null) {

                return ResponseEntity
                        .status(401)
                        .body("No autorizado");
            }

            Factura factura =
                    service.registrarFactura(
                            email,
                            valor,
                            descripcion,
                            categoria
                    );

            return ResponseEntity.ok(factura);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(500)
                    .body(e.getMessage());
        }
    }

    // SUBIR PDF
    @PostMapping(
            value = "/pdf",
            consumes = {"multipart/form-data"}
    )
    public ResponseEntity<?> subirFacturaPDF(
            HttpServletRequest request,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        try {

            String email =
                    (String) request.getAttribute("email");

            if (email == null) {

                return ResponseEntity
                        .status(401)
                        .body("No autorizado");
            }

            Factura factura =
                    service.procesarPDF(email, file);

            return ResponseEntity.ok(factura);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(500)
                    .body(e.getMessage());
        }
    }

    // ESCANEAR FACTURA
    @PostMapping(
            value = "/scan",
            consumes = {"multipart/form-data"}
    )
    public ResponseEntity<?> scanFactura(
            HttpServletRequest request,
            @RequestParam("file") MultipartFile file) {

        try {

            String email =
                    (String) request.getAttribute("email");

            if (email == null) {

                return ResponseEntity
                        .status(401)
                        .body("No autorizado");
            }

            Factura factura =
                    service.procesarImagen(email, file);

            return ResponseEntity.ok(factura);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(500)
                    .body(e.getMessage());
        }
    }

    // ✅ LISTAR FACTURAS
    @GetMapping
    public ResponseEntity<?> listar(
            HttpServletRequest request) {

        try {

            String email =
                    (String) request.getAttribute("email");

            if (email == null) {

                return ResponseEntity
                        .status(401)
                        .body("No autorizado");
            }

            List<Factura> facturas =
                    service.listarFacturas(email);

            return ResponseEntity.ok(facturas);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(500)
                    .body(e.getMessage());
        }
    }
}