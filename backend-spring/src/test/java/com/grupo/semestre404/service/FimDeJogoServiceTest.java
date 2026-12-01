package com.grupo.semestre404.service;

import com.grupo.semestre404.dto.FimDeJogoDTO;
import com.grupo.semestre404.model.Efeito;
import com.grupo.semestre404.model.Jogador;
import com.grupo.semestre404.model.SaveJogo;
import com.grupo.semestre404.service.conquista.Conquista;
import com.grupo.semestre404.service.conquista.ConquistaService;
import com.grupo.semestre404.service.finalJogador.FinalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Testes para a classe FimDeJogoService
 * Cenários testados:
 * - Deve retornar Optional.empty quando a partida continua e não é a última cena
 * - Deve encerrar imediatamente como final brusco mesmo antes da última cena
 * - Deve retornar final normal e listar títulos das conquistas ao concluir última cena
 * - Deve identificar corretamente se o save está no capítulo da última cena
 */
@ExtendWith(MockitoExtension.class)
class FimDeJogoServiceTest {

    @Mock
    private ConquistaService conquistaService;

    private FimDeJogoService fimDeJogoService;
    private SaveJogo save;

    @BeforeEach
    void setUp() {
        FinalService finalService = new FinalService();
        fimDeJogoService = new FimDeJogoService(finalService, conquistaService);
        save = new SaveJogo(new Jogador("aluno_teste", "123"));
    }

    @Test
    // Deve retornar Optional.empty quando a partida continua e não é a última cena
    void deveRetornarVazioQuandoPartidaContinua() {
        Optional<FimDeJogoDTO> resultado = fimDeJogoService.verificarFimDeJogo(save, false);

        assertTrue(resultado.isEmpty());
        verifyNoInteractions(conquistaService);
    }

     @Test
    // Deve encerrar imediatamente como final brusco mesmo antes da última cena
    void deveRetornarFimBruscoAntesDaUltimaCena() {
        save.getAtributos().aplicar(new Efeito(-100, 0, 0, 0)); // zera sanidade
        when(conquistaService.verificarConquistas(save)).thenReturn(List.of());

        Optional<FimDeJogoDTO> resultado = fimDeJogoService.verificarFimDeJogo(save, false);

        assertTrue(resultado.isPresent());
        assertTrue(resultado.get().brusco());
        assertEquals("Esgotamento Total (Burnout)", resultado.get().tituloFinal()); 
    }

    @Test
    // deve retornar final normal e listar títulos das conquistas ao concluir última cena
    void deveRetornarFinalNormalComConquistasNaUltimaCena() {
        save.getAtributos().aplicar(new Efeito(0, 0, 35.0, 0)); // Notas vão para 85.0 -> Acadêmico

        Conquista conquistaMock = mock(Conquista.class);
        when(conquistaMock.getTitulo()).thenReturn("Nerd da Turma");
        when(conquistaService.verificarConquistas(save)).thenReturn(List.of(conquistaMock));

        Optional<FimDeJogoDTO> resultado = fimDeJogoService.verificarFimDeJogo(save, true);

        assertTrue(resultado.isPresent());
        assertFalse(resultado.get().brusco());
        assertEquals("Acadêmico", resultado.get().tituloFinal()); 
        assertEquals(List.of("Nerd da Turma"), resultado.get().conquistas());
    }

    @Test
    // Deve identificar corretamente se o save está no capítulo da última cena
    void deveVerificarSeEstaNaUltimaCena() {
        save.setCapituloAtual("periodo_4");
        assertFalse(fimDeJogoService.estaNaUltimaCena(save));

        save.setCapituloAtual(FimDeJogoService.CAPITULO_ULTIMA_CENA);
        assertTrue(fimDeJogoService.estaNaUltimaCena(save));
    }
}
