package com.grupo.semestre404.service.finalJogador;

import com.grupo.semestre404.model.JogadorAtributos;

public class FinalJogadorJubilado extends FinalJogador {

    public FinalJogadorJubilado() {
        super("Jubilado", "Suas notas ficaram baixas demais e a universidade te desligou.");
    }

    @Override
    public boolean verificarElegibilidade(JogadorAtributos attr) {
        return attr.getIndiceNotas() <= JogadorAtributos.NOTAS_MIN;
    }
}
