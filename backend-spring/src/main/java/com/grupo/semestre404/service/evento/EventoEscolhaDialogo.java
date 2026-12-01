
package com.grupo.semestre404.service.evento;

import com.grupo.semestre404.dto.EventoRequestDTO;
import com.grupo.semestre404.model.SaveJogo;

public class EventoEscolhaDialogo extends EventoEscolha {

    public EventoEscolhaDialogo(EventoRequestDTO dto) {
        super(dto);
    }

    @Override
    public void executarEventoEscolha(SaveJogo save) {
        save.getAtributos().aplicar(efeitoDoDto());
        save.setCodigoEscolha(dto.getDeltaCodigoEscolha());
    }
}
