package com.grupo.semestre404.service.conquista;

import com.grupo.semestre404.model.SaveJogo;

public class ConquistaMilionario implements Conquista {

    private static final double DINHEIRO_MINIMO = 250.0;

    @Override
    public boolean foiAlcancada(SaveJogo save) {
        return save.getAtributos().getDinheiro() > DINHEIRO_MINIMO;
    }

    @Override
    public String getTitulo() { return "Milionário"; }
}
