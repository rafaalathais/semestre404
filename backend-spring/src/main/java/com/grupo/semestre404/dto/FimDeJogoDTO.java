package com.grupo.semestre404.dto;

import java.util.List;

/** Resposta enviada ao Godot quando a partida termina. */
public record FimDeJogoDTO(
        String tituloFinal,
        String descricaoFinal,
        boolean brusco,
        List<String> conquistas
) {}
