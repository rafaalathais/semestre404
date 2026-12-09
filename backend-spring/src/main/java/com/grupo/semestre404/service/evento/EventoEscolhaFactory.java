package com.grupo.semestre404.service.evento;

import com.grupo.semestre404.dto.EventoRequestDTO;

import org.springframework.stereotype.Component;

@Component
public class EventoEscolhaFactory {

    public EventoEscolha criarEventoEscolha(EventoRequestDTO dto) {

        // Usei equalsIgnoreCase para caso o godot mande de outro jeito. 

        String tipo = dto.getTipoEvento();
        if ("GRADE".equalsIgnoreCase(tipo)) {
            return new EventoEscolhaGrade(dto);
        } else if ("CARTA".equalsIgnoreCase(tipo)) {
            return new EventoEscolhaCarta(dto);
        } else if ("DIALOGO".equalsIgnoreCase(tipo)) {
            return new EventoEscolhaDialogo(dto);
        } else {
            throw new IllegalArgumentException("Tipo inválido: " + tipo);
        }      
    }
}
