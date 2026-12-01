package com.grupo.semestre404.model;

public enum DificuldadeGrade {

    FACIL(1.0),
    MEDIANA(1.25),
    DIFICIL(1.5);

    private final double fator;

    DificuldadeGrade(double fator) {
        this.fator = fator;
    }

    public double getFator() {
        return fator;
    }
}