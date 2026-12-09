package com.grupo.semestre404.service.finalJogador;

import com.grupo.semestre404.model.JogadorAtributos;

public class FinalJogadorEmpreendedor extends FinalJogador {

    private static final double DINHEIRO_MINIMO_EXIGIDO = 150.0;

    public FinalJogadorEmpreendedor() {
        super("Empreendedor", "Você montou seu próprio negócio antes mesmo de se formar.");
    }

    @Override
    public boolean verificarElegibilidade(JogadorAtributos attr) {
        return attr.getDinheiro() > DINHEIRO_MINIMO_EXIGIDO;
    }
}
