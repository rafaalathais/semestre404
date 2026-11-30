package com.grupo.semestre404.model;

import com.grupo.semestre404.dto.EventoRequestDTO;

public class EventoEscolhaGrade extends EventoEscolha {

    public EventoEscolhaGrade(EventoRequestDTO dto) {
        super(dto);
    }

    @Override
    public void executarEventoEscolha(SaveJogo save) {
        
        double fator = save.getDificuldadeGrade().getFator();

        // Deltas enviados pelo Godot, intensificados pela dificuldade da grade
        Efeito efeito = efeitoDoDto().multiplicar(fator);

        save.getJogadorAtributos().aplicar(efeito);
        save.setCodigoEscolha(dto.getDeltaCodigoEscolha());
    }
}