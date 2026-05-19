package com.inversiones.app.service;

import java.io.File;
import java.io.IOException;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

@Service
public class OcrService {

    public String leerImagen(MultipartFile file) {

        try {

            // CREAR ARCHIVO TEMPORAL
            File tempFile = File.createTempFile("ocr-", file.getOriginalFilename());

            file.transferTo(tempFile);

            // CONFIGURAR TESSERACT
            Tesseract tesseract = new Tesseract();

            // RUTA TESSDATA
            tesseract.setDatapath("src/main/resources/tessdata");

            // IDIOMA
            tesseract.setLanguage("spa");

            // LEER TEXTO
            String texto = tesseract.doOCR(tempFile);

            // BORRAR TEMP
            tempFile.delete();

            return texto;

        } catch (IOException | TesseractException e) {

            throw new RuntimeException("Error leyendo imagen");
        }
    }
}