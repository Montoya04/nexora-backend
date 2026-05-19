package com.inversiones.app.model;

public class Inversion {

    private String tipo;
    private double monto;
    private double rendimiento;

    public Inversion(String tipo, double monto, double rendimiento) {
        this.tipo = tipo;
        this.monto = monto;
        this.rendimiento = rendimiento;
    }

    public String getTipo() { return tipo; }
    public double getMonto() { return monto; }
    public double getRendimiento() { return rendimiento; }
}