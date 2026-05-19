package com.inversiones.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void enviarBienvenida(String destino, String nombre) {

        SimpleMailMessage mensaje = new SimpleMailMessage();

        mensaje.setTo(destino);

        mensaje.setSubject("🎉 Bienvenido a Velora");

        mensaje.setText(
                "Hola " + nombre + ",\n\n" +
                "Tu cuenta en Nexora fue creada correctamente.\n\n" +
                "Ya puedes comenzar a gestionar tu dinero, inversiones y facturas.\n\n" +
                "Gracias por usar Nexora 💙"
        );

        mailSender.send(mensaje);
    }
}