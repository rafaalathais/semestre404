package com.grupo.semestre404.service.finalJogador;

import com.grupo.semestre404.model.JogadorAtributos;

public class FinalJogadorEndividado extends FinalJogador {

    public FinalJogadorEndividado() {
        super("Endividado", "As dívidas se acumularam e você não teve como continuar na faculdade.");
    }

    @Override
    public boolean verificarElegibilidade(JogadorAtributos attr) {
        return attr.getDinheiro() <= JogadorAtributos.DINHEIRO_MIN;
    }
}
