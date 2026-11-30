package com.grupo.semestre404.service.evento;

import com.grupo.semestre404.dto.EventoRequestDTO;
import com.grupo.semestre404.model.Efeito;
import com.grupo.semestre404.model.SaveJogo;

public class EventoEscolhaGrade extends EventoEscolha {
    public EventoEscolhaGrade(EventoRequestDTO dto) {
        super(dto);
    }

    @Override 
    public void executarEventoEscolha(SaveJogo save) {
        // Aplica os efeitos do evento ao jogador
        Efeito efeitoIntensificado = criarEfeitoDoDTO().MULTIPLICAR(1.2);
        save.getAtributos().aplicar(efeitoIntensificado);

        save.getAtributos().aplicar(efeitoIntensificado);
    }
}
