package com.grupo.semestre404.service;

import com.grupo.semestre404.dto.FimDeJogoDTO;
import com.grupo.semestre404.model.SaveJogo;
import com.grupo.semestre404.service.conquista.Conquista;
import com.grupo.semestre404.service.conquista.ConquistaService;
import com.grupo.semestre404.service.finalJogador.FinalJogador;
import com.grupo.semestre404.service.finalJogador.FinalService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FimDeJogoService {

    /** Código da última cena no Godot. AJUSTAR para o nome exato usado no front. */
    public static final String CAPITULO_ULTIMA_CENA = "ultimacena";

    private final FinalService finalService;
    private final ConquistaService conquistaService;

    public FimDeJogoService(FinalService finalService, ConquistaService conquistaService) {
        this.finalService = finalService;
        this.conquistaService = conquistaService;
    }

    /**
     * Chamar depois de aplicar o efeito de cada jogada.
     * @param ultimaCenaConcluida true quando o jogador terminou as escolhas da última cena
     * @return o fim de jogo (final + conquistas) ou vazio se a partida continua
     */
    public Optional<FimDeJogoDTO> verificarFimDeJogo(SaveJogo save, boolean ultimaCenaConcluida) {
        Optional<FinalJogador> brusco = finalService.verificarFinalBrusco(save);
        if (brusco.isPresent()) {
            return Optional.of(montar(save, brusco.get(), true));
        }
        if (ultimaCenaConcluida) {
            FinalJogador normal = finalService.definirFinalNormal(save);
            return Optional.of(montar(save, normal, false));
        }
        return Optional.empty();
    }

    /** Atalho: true se o save está na última cena. */
    public boolean estaNaUltimaCena(SaveJogo save) {
        return CAPITULO_ULTIMA_CENA.equals(save.getCapituloAtual());
    }

    private FimDeJogoDTO montar(SaveJogo save, FinalJogador fim, boolean brusco) {
        List<String> titulos = conquistaService.verificarConquistas(save).stream()
                .map(Conquista::getTitulo)
                .toList();
        return new FimDeJogoDTO(fim.getTitulo(), fim.getDescricao(), brusco, titulos);
    }
}
