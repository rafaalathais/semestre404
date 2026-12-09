package com.grupo.semestre404.service.finalJogador;

import com.grupo.semestre404.model.JogadorAtributos;

public class FinalJogadorAcademico extends FinalJogador {

    private static final double NOTA_MINIMA_EXIGIDA = 65.0;

    public FinalJogadorAcademico() {
        super("Acadêmico", "Seu desempenho abriu portas para mestrado e pesquisa.");
    }

    @Override
    public boolean verificarElegibilidade(JogadorAtributos attr) {
        return attr.getIndiceNotas() > NOTA_MINIMA_EXIGIDA;
    }
}
