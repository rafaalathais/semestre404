package com.grupo.semestre404.service.conquista;

import com.grupo.semestre404.model.SaveJogo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConquistaService {

    private final List<Conquista> conquistas = List.of(
            new ConquistaMenteSa(),
            new ConquistaMilionario()
    );

    /** Chamar uma vez, no fim da partida (junto com o final). */
    public List<Conquista> verificarConquistas(SaveJogo save) {
        return conquistas.stream()
                .filter(c -> c.foiAlcancada(save))
                .toList();
    }
}
