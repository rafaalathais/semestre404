package com.grupo.semestre404.service.finalJogador;
import com.grupo.semestre404.model.JogadorAtributos;

public abstract class FinalJogador {
    protected final String titulo;
    private final String descricao;

    public FinalJogador(String titulo, String descricao) {
        this.titulo = titulo;
        this.descricao = descricao;
    }

    public abstract boolean verificarElegibilidade(JogadorAtributos atributos);
    
    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }
}