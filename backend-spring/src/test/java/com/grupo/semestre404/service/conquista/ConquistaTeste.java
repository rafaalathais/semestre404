package com.grupo.semestre404.service.conquista;

import com.grupo.semestre404.model.Efeito;
import com.grupo.semestre404.model.Jogador;
import com.grupo.semestre404.model.SaveJogo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para a classe ConquistaService
 * Cenários testados:
 * - Não deve desbloquear nenhuma conquista com os atributos iniciais
 * - Deve desbloquear ConquistaMenteSa quando sanidade > 80
 * - Deve desbloquear ConquistaMilionario quando dinheiro > 250.0
 * - Deve desbloquear múltiplas conquistas polimorficamente quando ambas metas forem batidas
 */
class ConquistaServiceTest {

    private ConquistaService conquistaService;
    private SaveJogo save;

    @BeforeEach
    void setUp() {
        conquistaService = new ConquistaService();
        // Inicia com: sanidade=70, tempo=70, notas=50.0, dinheiro=100.0
        save = new SaveJogo(new Jogador("aluno_teste", "123"));
    }

    @Test
    @DisplayName("Não deve desbloquear nenhuma conquista com os atributos iniciais")
    void naoDeveDesbloquearConquistasComValoresIniciais() {
        List<Conquista> alcancadas = conquistaService.verificarConquistas(save);
        assertTrue(alcancadas.isEmpty());
    }

    @Test
    @DisplayName("Deve desbloquear ConquistaMenteSa quando sanidade > 80")
    void deveDesbloquearConquistaMenteSa() {
        save.getAtributos().aplicar(new Efeito(15, 0, 0, 0)); // Sanidade vai para 85

        List<Conquista> alcancadas = conquistaService.verificarConquistas(save);

        assertEquals(1, alcancadas.size());
        assertInstanceOf(ConquistaMenteSa.class, alcancadas.get(0));
        assertEquals("Mente Sã", alcancadas.get(0).getTitulo());
    }

    @Test
    @DisplayName("Deve desbloquear ConquistaMilionario quando dinheiro > 250.0")
    void deveDesbloquearConquistaMilionario() {
        save.getAtributos().aplicar(new Efeito(0, 0, 0, 200.0)); // Dinheiro vai para 300.0

        List<Conquista> alcancadas = conquistaService.verificarConquistas(save);

        assertEquals(1, alcancadas.size());
        assertInstanceOf(ConquistaMilionario.class, alcancadas.get(0));
        assertEquals("Milionário", alcancadas.get(0).getTitulo());
    }

    @Test
    @DisplayName("Deve desbloquear múltiplas conquistas polimorficamente quando ambas metas forem batidas")
    void deveDesbloquearMultiplasConquistasSimultaneamente() {
        save.getAtributos().aplicar(new Efeito(20, 0, 0, 200.0)); // Sanidade=90, Dinheiro=300.0

        List<Conquista> alcancadas = conquistaService.verificarConquistas(save);

        assertEquals(2, alcancadas.size());
        List<String> titulos = alcancadas.stream().map(Conquista::getTitulo).toList();
        assertTrue(titulos.contains("Mente Sã"));
        assertTrue(titulos.contains("Milionário"));
    }
}

