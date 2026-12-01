package com.grupo.semestre404.service.evento;

import com.grupo.semestre404.dto.EventoRequestDTO;
import com.grupo.semestre404.model.SaveJogo;
import com.grupo.semestre404.model.Efeito;
import com.grupo.semestre404.model.DificuldadeGrade;

public class EventoEscolhaGrade extends EventoEscolha {

    public EventoEscolhaGrade(EventoRequestDTO dto) {
        super(dto);
    }

    @Override
    public void executarEventoEscolha(SaveJogo save) {

        if (dto.getDificuldadeGrade() != null) {
            save.setDificuldadeGrade(
                DificuldadeGrade.valueOf(dto.getDificuldadeGrade())
            );
        }

        if (save.getDificuldadeGrade() == null) {
            save.setDificuldadeGrade(DificuldadeGrade.FACIL);
        }

        double fator = save.getDificuldadeGrade().getFator();

        Efeito efeito = efeitoDoDto().multiplicar(fator);

        save.getAtributos().aplicar(efeito);
        save.setCodigoEscolha(dto.getDeltaCodigoEscolha());
    }
}