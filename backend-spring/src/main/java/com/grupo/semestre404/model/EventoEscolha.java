package com.grupo.semestre404.model;

import com.grupo.semestre404.dto.EventoRequestDTO;

public abstract class EventoEscolha { 
    protected EventoRequestDTO dto;
    
    public EventoEscolha(EventoRequestDTO dto) {
        this.dto = dto;
    }

    // É abstract para que cada eventoEscolha tenha sua própria implementação de execução
    public abstract void executarEventoEscolha(SaveJogo save);

    public boolean eventoValidavel() {
        return dto.getDeltaCodigoEscolha() != null; 
    }

    // Converte os deltas recebidos do Godot em um Efeito
    protected Efeito efeitoDoDto() {
        return new Efeito(dto.getDeltaSanidade(), dto.getDeltaTempo(),
                          dto.getDeltaNotas(), dto.getDeltaDinheiro());
    }
}