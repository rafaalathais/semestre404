package com.grupo.semestre404.model;

import com.grupo.semestre404.dto.EventoRequestDTO;

public class EventoEscolhaDialogo extends EventoEscolha {

    public EventoEscolhaDialogo(EventoRequestDTO dto) {
        super(dto);
    }

    @Override
    public void executarEventoEscolha(SaveJogo save) {
        save.getJogadorAtributos().aplicar(efeitoDoDto());
        save.setCodigoEscolha(dto.getDeltaCodigoEscolha());
    }
}