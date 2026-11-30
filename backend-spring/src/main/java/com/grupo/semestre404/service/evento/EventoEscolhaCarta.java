package com.grupo.semestre404.service.evento;

import com.grupo.semestre404.dto.EventoRequestDTO;
import com.grupo.semestre404.model.Efeito;
import com.grupo.semestre404.model.SaveJogo;

import java.util.List;
import java.util.Random;

public class EventoEscolhaCarta extends EventoEscolha {

    private static class Carta {

        private final String codigo;
        private final Efeito efeito;

        Carta(String codigo, Efeito efeito) {

            this.codigo = codigo;
            this.efeito = efeito;
        }

        String getCodigo() { 
            return codigo; 
        }

        Efeito getEfeito() { 
            return efeito; 
        }
    }

    private static Random SORTEIO = new Random();

    // Ordem: Sanidade, tempo, notas, dinheiro 
    private static List<Carta> CARTAS = List.of(
        
        new Carta("SORTE_AULACANCELADA", new Efeito(10, 20, 0, 0)),
        new Carta("SORTE_XEROXSALVADORA", new Efeito(0, 10, 10, 0)),
        new Carta("SORTE_RUVAZIO", new Efeito(10, 10, 0, 0)),
        new Carta("SORTE_PRAZOESTENDIDO", new Efeito(10, 20, 0, 0)),
        new Carta("SORTE_CAFEGRATIS", new Efeito(10, 0, 0, 10)),
        new Carta("AZAR_RENATAO", new Efeito(0, 0, -10, -15)),
        new Carta("AZAR_RUCHEIO", new Efeito(-10, -10, 0, 0)),
        new Carta("AZAR_ASSUNTOERRADO", new Efeito(0, -10, -20, 0)),
        new Carta("AZAR_REUNIAOGRUPO", new Efeito(-10, -10, 0, 0)),
        new Carta("AZAR_TRABALHOPERDIDO", new Efeito(-10, -20, 0, 0))
    );
    

    public EventoEscolhaCarta(EventoRequestDTO dto) {
         super(dto); 
    }

    @Override
    public void executarEventoEscolha(SaveJogo save) {
        Carta cartaSorteada = CARTAS.get(SORTEIO.nextInt(CARTAS.size()));

        save.getAtributos().aplicar(cartaSorteada.getEfeito());

        // Essa é a parte lida pelo godot, que vai mostrar a carta sorteada para o jogador. 
        save.setCodigoEscolha(cartaSorteada.getCodigo());   
    }

    @Override
    public boolean eventoValidavel() {
        return true;   // a carta não depende de uma escolha do jogador
    }
}