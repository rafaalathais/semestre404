package com.grupo.semestre404.service.finalJogador;

import com.grupo.semestre404.model.JogadorAtributos;

public class FinalJogadorBurnout extends FinalJogador {
    public FinalJogadorBurnout() {
        super("Esgotamento Total (Burnout)", "Sua sanidade chegou a zero e você precisou trancar o curso.");
    }
    @Override
    public boolean verificarElegibilidade(JogadorAtributos attr) {
        return attr.getSanidade() <= JogadorAtributos.SANIDADE_MIN;
    }
}
