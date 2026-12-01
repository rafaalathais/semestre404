package com.grupo.semestre404.dto;

import java.util.List;
/**
 * DTO (Data Transfer Object) para representar uma requisição de evento no jogo.
 * Contém informações sobre o evento, alterações nos atributos do jogador e a escolha feita pelo jogador.
 */
public class EventoRequestDTO {

    private Long saveId;

    // GRADE, CARTA ou DIALOGO
    private String tipoEvento;          

    private int deltaSanidade;
    private int deltaTempo;
    private double deltaNotas;
    private double deltaDinheiro;

    // Escolha feita pelo jogador
    private String deltaCodigoEvento; 
    private String deltaCodigoEscolha; 
    private String deltaCodigoCapitulo; 
    private String dificuldadeGrade;

    private java.util.List<String> cartasVistas;

    public EventoRequestDTO() { }

    public Long getSaveId() { 
        return saveId; 
    }

    public java.util.List<String> getCartasVistas() {
        return cartasVistas;
    }

    public void setCartasVistas(java.util.List<String> cartasVistas) {
        this.cartasVistas = cartasVistas;
    }

    public void setSaveId(Long saveId) { 
        this.saveId = saveId; 
    }

    public String getTipoEvento() { 
        return tipoEvento; 
    }

    public void setDeltaCodigoEvento(String deltaCodigoEvento) { 
        this.deltaCodigoEvento = deltaCodigoEvento; 
    }

    public String getDeltaCodigoEvento() { 
        return deltaCodigoEvento; 
    }

    public void setTipoEvento(String tipoEvento) { 
        this.tipoEvento = tipoEvento; 
    }

    public int getDeltaSanidade() { 
        return deltaSanidade; 
    }
    public void setDeltaSanidade(int deltaSanidade) { 
        this.deltaSanidade = deltaSanidade; 
    }

    public int getDeltaTempo() { 
        return deltaTempo; 
    }
    public void setDeltaTempo(int deltaTempo) { 
        this.deltaTempo = deltaTempo; 
    }

    public double getDeltaNotas() { 
        return deltaNotas; 
    }
    public void setDeltaNotas(double deltaNotas) { 
        this.deltaNotas = deltaNotas; 
    }

    public double getDeltaDinheiro() { 
        return deltaDinheiro; 
    }
    public void setDeltaDinheiro(double deltaDinheiro) { 
        this.deltaDinheiro = deltaDinheiro; 
    }

    public String getDeltaCodigoEscolha() { 
        return deltaCodigoEscolha; 
    }
    public void setDeltaCodigoEscolha(String v) { 
        this.deltaCodigoEscolha = v; 
    }
    
    public String getDeltaCodigoCapitulo() { 
        return deltaCodigoCapitulo; 
    }
    
    public void setDeltaCodigoCapitulo(String v) { 
        this.deltaCodigoCapitulo = v;

    }

    public String getDificuldadeGrade() {
        return dificuldadeGrade;
    }

    public void setDificuldadeGrade(String dificuldadeGrade) {
        this.dificuldadeGrade = dificuldadeGrade;
    }


}