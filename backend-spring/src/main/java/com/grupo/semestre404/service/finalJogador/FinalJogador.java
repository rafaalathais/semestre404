package com.grupo.semestre404.service.finalJogador;
import com.grupo.semestre404.model.JogadorAtributos;

public abstract class FinalJogador {
    protected final String titulo;
    private final String descricao;

    public FinalJogador(String titulo, String descricao) {
        this.titulo = titulo;
        this.descricao = descricao;
    }

    /**
     * Verifica se o jogador é elegível para alcançar este final com base em seus atributos.
     *
     * @param atributos Os atributos do jogador.
     * @return true se o jogador for elegível para este final, false caso contrário.
     */
    public abstract boolean verificarElegibilidade(JogadorAtributos atributos);
    
    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }
}