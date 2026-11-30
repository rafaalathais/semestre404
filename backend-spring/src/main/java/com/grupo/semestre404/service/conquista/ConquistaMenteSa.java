package com.grupo.semestre404.service.conquista;

import com.grupo.semestre404.model.SaveJogo;

public class ConquistaMenteSa implements Conquista {

    private static final int SANIDADE_MINIMA = 80;

    @Override
    public boolean foiAlcancada(SaveJogo save) {
        return save.getAtributos().getSanidade() > SANIDADE_MINIMA;
    }

    @Override
    public String getTitulo() { return "Mente Sã"; }
}
