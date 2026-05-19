package com.inversiones.app.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.inversiones.app.model.Factura;
import com.inversiones.app.model.Usuario;
import com.inversiones.app.repository.FacturaRepository;
import com.inversiones.app.repository.UsuarioRepository;

@Service
public class FacturaService {

    @Autowired
    private FacturaRepository facturaRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private OcrService ocrService;

    // =========================================================
    // REGISTRAR FACTURA
    // =========================================================
    public Factura registrarFactura(
            String email,
            double valor,
            String descripcion,
            String categoria
    ) {

        Usuario user = usuarioRepo.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado"));

        valor = redondear(valor);

        if (valor <= 0) {

            throw new RuntimeException(
                    "El valor debe ser mayor a 0");
        }

        if (user.getSaldo() < valor) {

            throw new RuntimeException(
                    "Saldo insuficiente. " +
                    "Saldo actual: " + redondear(user.getSaldo()) +
                    " | Valor factura: " + valor
            );
        }

        // DESCONTAR SALDO
        double nuevoSaldo =
                redondear(user.getSaldo() - valor);

        user.setSaldo(nuevoSaldo);

        usuarioRepo.save(user);

        // CREAR FACTURA
        Factura factura = new Factura();

        factura.setValor(valor);
        factura.setDescripcion(descripcion);
        factura.setCategoria(categoria);
        factura.setFecha(LocalDate.now());
        factura.setUsuario(user);

        return facturaRepo.save(factura);
    }

    // =========================================================
    // PROCESAR PDF
    // =========================================================
    public Factura procesarPDF(
            String email,
            MultipartFile file
    ) {

        try {

            PDDocument document =
                    Loader.loadPDF(file.getBytes());

            PDFTextStripper stripper =
                    new PDFTextStripper();

            String texto =
                    stripper.getText(document);

            document.close();

            System.out.println("========== TEXTO PDF ==========");
            System.out.println(texto);

            double valor =
                    extraerValor(texto);

            System.out.println("VALOR PDF => " + valor);

            if (valor <= 0) {

                throw new RuntimeException(
                        "No se encontró valor en el PDF");
            }

            String categoria =
                    detectarCategoria(texto);

            String descripcion =
                    generarDescripcion(texto);

            return registrarFactura(
                    email,
                    valor,
                    descripcion,
                    categoria
            );

        } catch (IOException e) {

            e.printStackTrace();

            throw new RuntimeException(
                    "Error leyendo PDF: " + e.getMessage());
        }
    }

    // =========================================================
    // PROCESAR IMAGEN OCR
    // =========================================================
    public Factura procesarImagen(
            String email,
            MultipartFile file
    ) {

        String texto =
                ocrService.leerImagen(file);

        System.out.println("========== TEXTO OCR ==========");
        System.out.println(texto);

        double valor =
                extraerValor(texto);

        System.out.println("VALOR OCR => " + valor);

        if (valor <= 0) {

            throw new RuntimeException(
                    "No se encontró valor en la imagen");
        }

        String categoria =
                detectarCategoria(texto);

        String descripcion =
                generarDescripcion(texto);

        return registrarFactura(
                email,
                valor,
                descripcion,
                categoria
        );
    }

    // =========================================================
    // EXTRAER VALOR REAL
    // =========================================================
    private double extraerValor(String texto) {

        texto = texto.toLowerCase();

        System.out.println("========== ANALIZANDO ==========");
        System.out.println(texto);

        double mejorValor = 0;

        // =========================================
        // BUSCAR TOTAL, SUBTOTAL Y EFECTIVO
        // =========================================
        Pattern pattern = Pattern.compile(
                "(total|subtotal|efectivo)\\s*[:\\-]?\\s*([\\d\\.,]+)"
        );

        Matcher matcher = pattern.matcher(texto);

        while (matcher.find()) {

            try {

                String tipo = matcher.group(1);
                String numero = matcher.group(2);

                System.out.println(tipo + " => " + numero);

                double valor =
                        limpiarNumeroOCR(numero);

                System.out.println("VALOR LIMPIO => " + valor);

                // IGNORAR VALORES BASURA
                if (valor < 1000) {
                    continue;
                }

                if (valor > 10000000) {
                    continue;
                }

                // GUARDAR EL MAYOR
                if (valor > mejorValor) {
                    mejorValor = valor;
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // =========================================
        // SI NO ENCUENTRA TOTAL
        // =========================================
        if (mejorValor == 0) {

            Pattern numeros = Pattern.compile(
                    "\\d{1,3}(,\\d{3})+"
            );

            Matcher m = numeros.matcher(texto);

            while (m.find()) {

                try {

                    String numero = m.group();

                    double valor =
                            limpiarNumeroOCR(numero);

                    System.out.println("NUMERO => " + valor);

                    // IGNORAR NIT
                    if (valor == 830048145) {
                        continue;
                    }

                    if (valor > mejorValor) {
                        mejorValor = valor;
                    }

                } catch (Exception ignored) {
                }
            }
        }

        // =========================================
        // VALIDAR
        // =========================================
        if (mejorValor <= 0) {

            throw new RuntimeException(
                    "No se encontró valor en la factura"
            );
        }

        System.out.println("VALOR FINAL => " + mejorValor);

        return redondear(mejorValor);
    }

    // =========================================================
    // LIMPIAR NUMEROS OCR
    // =========================================================
    private double limpiarNumeroOCR(String numero) {

        numero = numero.trim();

        // ELIMINAR BASURA
        numero = numero.replaceAll("[^\\d,.]", "");

        // =========================================
        // FORMATO COLOMBIANO
        // 110,000 -> 110000
        // 1,250,000 -> 1250000
        // =========================================
        if (numero.matches("\\d{1,3}(,\\d{3})+")) {

            numero = numero.replace(",", "");

            return Double.parseDouble(numero);
        }

        // =========================================
        // FORMATO EUROPEO
        // 110.000 -> 110000
        // =========================================
        if (numero.matches("\\d{1,3}(\\.\\d{3})+")) {

            numero = numero.replace(".", "");

            return Double.parseDouble(numero);
        }

        // =========================================
        // DECIMALES REALES
        // 25,50 -> 25.50
        // =========================================
        if (numero.matches("\\d+[,.]\\d{1,2}")) {

            numero = numero.replace(",", ".");

            return Double.parseDouble(numero);
        }

        // =========================================
        // OCR BASURA
        // 118,9888 -> 118
        // 1688,0868 -> 1688
        // =========================================
        if (numero.matches("\\d+[,.]\\d{4,}")) {

            String[] partes = numero.split("[,.]");

            return Double.parseDouble(partes[0]);
        }

        return Double.parseDouble(numero);
    }

    // =========================================================
    // REDONDEAR
    // =========================================================
    private double redondear(double valor) {

        return BigDecimal
                .valueOf(valor)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    // =========================================================
    // DETECTAR CATEGORIA
    // =========================================================
    private String detectarCategoria(String texto) {

        texto = texto.toLowerCase();

        // OCIO
        if (
                texto.contains("netflix") ||
                texto.contains("cine") ||
                texto.contains("spotify") ||
                texto.contains("restaurante") ||
                texto.contains("comida") ||
                texto.contains("bar")
        ) {
            return "OCIO";
        }

        // DEUDA
        if (
                texto.contains("credito") ||
                texto.contains("crédito") ||
                texto.contains("prestamo") ||
                texto.contains("préstamo") ||
                texto.contains("cuota") ||
                texto.contains("financiacion")
        ) {
            return "DEUDA";
        }

        // PAGOS
        if (
                texto.contains("arriendo") ||
                texto.contains("epm") ||
                texto.contains("agua") ||
                texto.contains("luz") ||
                texto.contains("internet") ||
                texto.contains("movistar") ||
                texto.contains("claro") ||
                texto.contains("servicio") ||
                texto.contains("seguridad social")
        ) {
            return "PAGO";
        }

        return "PAGO";
    }

    // =========================================================
    // GENERAR DESCRIPCION
    // =========================================================
    private String generarDescripcion(String texto) {

        texto = texto.toLowerCase();

        if (texto.contains("netflix")) {
            return "Pago Netflix";
        }

        if (texto.contains("spotify")) {
            return "Pago Spotify";
        }

        if (texto.contains("cine")) {
            return "Salida cine";
        }

        if (texto.contains("arriendo")) {
            return "Pago arriendo";
        }

        if (texto.contains("epm")) {
            return "Pago servicios EPM";
        }

        if (texto.contains("claro")) {
            return "Pago Claro";
        }

        if (texto.contains("movistar")) {
            return "Pago Movistar";
        }

        if (texto.contains("prestamo")) {
            return "Pago préstamo";
        }

        if (texto.contains("credito")) {
            return "Pago crédito";
        }

        if (texto.contains("siigo")) {
            return "Factura SIIGO";
        }

        return "Factura escaneada";
    }

    // =========================================================
    // LISTAR FACTURAS
    // =========================================================
    public List<Factura> listarFacturas(String email) {

        Usuario user = usuarioRepo.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Usuario no encontrado"));

        return facturaRepo.findByUsuario(user);
    }
}
