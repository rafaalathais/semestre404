package com.grupo.semestre404.model;

import com.grupo.semestre404.service.finalJogador.FinalJogador;
import jakarta.persistence.*;

/**
 * Representa o estado de um jogo salvo, incluindo informações sobre o jogador, atributos do jogador,
 * evento atual, escolha atual, capítulo atual e final alcançado.
 */
@Entity
public class SaveJogo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "jogador_id")
    private Jogador jogador;

    @Embedded
    private JogadorAtributos jogadorAtributos;

    private String codigoEvento; // codigo do dialogo ou da carta
    private String codigoEscolha;
    private String codigoCapitulo;
    private String tituloFinalAlcancado; // Salva o texto do final no MySQL

    // Grade escolhida pelo jogador (vem da branch-bianca)
    @Enumerated(EnumType.STRING)
    private DificuldadeGrade dificuldadeGrade;

    // @Transient avisa ao JPA para não tentar criar coluna para a classe abstrata no MySQL
    @Transient
    private FinalJogador finalJogador;

    protected SaveJogo() {} // Obrigatório para o JPA
   
    public SaveJogo(Jogador jogador) {

        this.jogador = jogador;
        this.jogadorAtributos = JogadorAtributos.inicial();
        this.codigoEvento = "dialogo_01";
        this.codigoCapitulo = "cena_01";
        this.codigoEscolha = null;
        this.finalJogador = null;
        this.dificuldadeGrade = DificuldadeGrade.FACIL;
    }
    
    /**
    * Define o final alcançado pelo jogador e atualiza o título do final.
    * @param finalAlcancado o final alcançado pelo jogador
    * @return void
    * @throws Nenhuma exceção é lançada por este método.
    */

    public void definirFinal(FinalJogador finalAlcancado) {
        this.finalJogador = finalAlcancado;
        if (finalAlcancado != null) {
            this.tituloFinalAlcancado = finalAlcancado.getTitulo();
        }
    }

    public Long getId() { return id; }
    public Jogador getJogador() { return jogador; }
    public JogadorAtributos getAtributos() { return jogadorAtributos; }

    // Mesmo método com o nome usado nas classes da Bianca
    public JogadorAtributos getJogadorAtributos() { return jogadorAtributos; }

    public String getCapituloAtual() { return codigoCapitulo; }
    public void setCapituloAtual(String capituloAtual) { this.codigoCapitulo = capituloAtual; }

    public String getCodigoEscolha() { return codigoEscolha; }
    public void setCodigoEscolha(String escolhaAtual) { this.codigoEscolha = escolhaAtual; }

    public String getDialogoAtual() { return codigoEvento; }
    public void setDialogoAtual(String dialogoAtual) { this.codigoEvento = dialogoAtual; }

    public DificuldadeGrade getDificuldadeGrade() { return dificuldadeGrade; }
    public void setDificuldadeGrade(DificuldadeGrade dificuldadeGrade) { this.dificuldadeGrade = dificuldadeGrade; }

    public String getTituloFinalAlcancado() { return tituloFinalAlcancado; }
    public FinalJogador getFinalJogador() { return finalJogador; }
}