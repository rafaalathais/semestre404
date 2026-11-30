package com.grupo.semestre404.service.conquista;

import com.grupo.semestre404.model.SaveJogo;

public interface Conquista {
    boolean foiAlcancada(SaveJogo save);
    String getTitulo();
}
