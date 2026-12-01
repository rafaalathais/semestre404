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
        Efeito efeitoIntensificado = efeitoDoDto().multiplicar(1.2);
        save.getAtributos().aplicar(efeitoIntensificado);
    }
}
