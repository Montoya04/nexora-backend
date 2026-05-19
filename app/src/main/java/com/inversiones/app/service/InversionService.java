package com.inversiones.app.service;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

import com.inversiones.app.model.Inversion;

@Service
public class InversionService {

    public List<Inversion> generarOpciones(double saldo) {

        List<Inversion> opciones = new ArrayList<>();

        opciones.add(new Inversion("Conservador", saldo * 0.5, saldo * 0.05));
        opciones.add(new Inversion("Moderado", saldo * 0.3, saldo * 0.1));
        opciones.add(new Inversion("Alto Riesgo", saldo * 0.2, saldo * 0.2));

        return opciones;
    }
}