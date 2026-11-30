package com.grupo.semestre404.service.finalJogador;

import com.grupo.semestre404.model.JogadorAtributos;

public class FinalJogadorFormadoComum extends FinalJogador {

    public FinalJogadorFormadoComum() {
        super("Formado comum", "Você se formou sem grandes feitos, mas inteiro. Já é uma vitória.");
    }

    @Override
    public boolean verificarElegibilidade(JogadorAtributos attr) {
        return true; // fallback: sempre elegível
    }
}
