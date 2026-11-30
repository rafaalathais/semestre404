package com.grupo.semestre404.model;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity

public class SaveJogo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Jogador jogador;
    private JogadorAtributos jogadorAtributos;
    private int codigoEvento; // codigo do dialogo ou da carta
    private String codigoEscolha;

    @Enumerated(EnumType.STRING)
    private DificuldadeGrade dificuldadeGrade;
   
    public SaveJogo(Jogador jogador, JogadorAtributos jogadorAtributos, int codigoEvento, String codigoEscolha, DificuldadeGrade dificuldadeGrade) {
        this.jogador = jogador;
        this.jogadorAtributos = jogadorAtributos;
        this.codigoEscolha = codigoEscolha;
        this.codigoEvento = codigoEvento;
        this.dificuldadeGrade = dificuldadeGrade;
    }

    public Jogador getJogador() {
        return jogador;
    }

    public JogadorAtributos getJogadorAtributos() {
        return jogadorAtributos;
    }

    public int getCodigoEvento() {
        return codigoEvento;
    }

    public void setCodigoEvento(int codigoEvento) {
        this.codigoEvento = codigoEvento;
    }

    public String getCodigoEscolha() {
        return codigoEscolha;
    }

    public void setCodigoEscolha(String codigoEscolha) {
        this.codigoEscolha = codigoEscolha;
    }

    public DificuldadeGrade getDificuldadeGrade() {
        return dificuldadeGrade;
    }

    public void setDificuldadeGrade(DificuldadeGrade dificuldadeGrade) {
        this.dificuldadeGrade = dificuldadeGrade;
    }
}
