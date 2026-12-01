package com.grupo.semestre404.service.evento;

import com.grupo.semestre404.dto.EventoRequestDTO;
import com.grupo.semestre404.model.DificuldadeGrade;
import com.grupo.semestre404.model.Efeito;
import com.grupo.semestre404.model.SaveJogo;

import java.util.List;
import java.util.Random;

public class EventoEscolhaCarta extends EventoEscolha {

    private record Carta(String codigo, String tipo, Efeito efeito) {}

    private static final Random SORTEIO = new Random();

    private static final List<Carta> CARTAS = List.of(
        new Carta("SORTE_AULACANCELADA", "SORTE", new Efeito(10, 20, 0, 0)),
        new Carta("SORTE_XEROXSALVADORA", "SORTE", new Efeito(0, 10, 10, 0)),
        new Carta("SORTE_RUVAZIO", "SORTE", new Efeito(10, 10, 0, 0)),
        new Carta("SORTE_PRAZOESTENDIDO", "SORTE", new Efeito(10, 20, 0, 0)),
        new Carta("SORTE_PROVAESTUDADA", "SORTE", new Efeito(0, 0, 20, 0)),
        new Carta("SORTE_WIFI", "SORTE", new Efeito(10, 10, 0, 0)),
        new Carta("SORTE_PONTOEXTRA", "SORTE", new Efeito(0, 0, 10, 0)),
        new Carta("SORTE_GRUPOTRABALHA", "SORTE", new Efeito(10, 10, 10, 0)),
        new Carta("SORTE_ACHOUSALA", "SORTE", new Efeito(10, 10, 0, 0)),
        new Carta("SORTE_CAFEGRATIS", "SORTE", new Efeito(10, 0, 0, 5)),
        new Carta("AZAR_ONIBUS", "AZAR", new Efeito(0, -20, -10, 0)),
        new Carta("AZAR_PROVASURPRESA", "AZAR", new Efeito(-10, 0, -20, 0)),
        new Carta("AZAR_BATERIA", "AZAR", new Efeito(0, -10, -10, 0)),
        new Carta("AZAR_RUCHEIO", "AZAR", new Efeito(-10, -10, 0, 0)),
        new Carta("AZAR_GRUPOFANTASMA", "AZAR", new Efeito(-20, 0, -10, 0)),
        new Carta("AZAR_TRABALHOPERDIDO", "AZAR", new Efeito(-10, -20, 0, 0)),
        new Carta("AZAR_SALAERRADA", "AZAR", new Efeito(-10, -10, 0, 0)),
        new Carta("AZAR_CHUVA", "AZAR", new Efeito(-10, 0, 0, -20)),
        new Carta("AZAR_ASSUNTOERRADO", "AZAR", new Efeito(0, -10, -20, 0)),
        new Carta("AZAR_REUNIAOGRUPO", "AZAR", new Efeito(-10, -10, 0, 0))
    );

    public EventoEscolhaCarta(EventoRequestDTO dto) {
        super(dto);
    }

    @Override
    public void executarEventoEscolha(SaveJogo save) {
        String tipo = dto.getDeltaCodigoEscolha();
        if (!"SORTE".equals(tipo) && !"AZAR".equals(tipo)) {
            throw new IllegalArgumentException("Categoria de carta inválida");
        }

        List<String> vistas = dto.getCartasVistas();
        List<Carta> doTipo = CARTAS.stream()
                .filter(c -> c.tipo().equals(tipo))
                .toList();
        List<Carta> candidatas = doTipo.stream()
                .filter(c -> vistas == null || !vistas.contains(c.codigo()))
                .toList();

        if (candidatas.isEmpty()) {
            candidatas = doTipo;
        }

        Carta carta = candidatas.get(SORTEIO.nextInt(candidatas.size()));
        DificuldadeGrade dificuldade = save.getDificuldadeGrade();
        double fator = dificuldade == null ? 1.0 : dificuldade.getFator();

        save.getAtributos().aplicar(carta.efeito().multiplicar(fator));
        save.setCodigoEscolha(carta.codigo());
    }

    @Override
    public boolean eventoValidavel() {
        return true;
    }
}
