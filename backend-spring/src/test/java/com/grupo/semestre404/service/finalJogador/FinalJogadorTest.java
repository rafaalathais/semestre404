package com.grupo.semestre404.service.finalJogador;

import com.grupo.semestre404.model.Efeito;
import com.grupo.semestre404.model.Jogador;
import com.grupo.semestre404.model.SaveJogo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para a classe FinalService
 * Cenários testados:
 * - Deve retornar vazio quando nenhum atributo atingiu limite crítico
 * - Deve acionar FinalJogadorBurnout quando sanidade ou tempo chegarem a zero
 * - Deve acionar FinalJogadorJubilado quando índice de notas chegar a zero
 * - Deve acionar FinalJogadorEndividado quando dinheiro atingir o limite mínimo (-50.0)
 * - Deve definir FinalJogadorEmpreendedor no fim normal se dinheiro > 200.0
 * - Deve definir FinalJogadorAcademico no fim normal se notas > 80.0
 * - Deve definir FinalJogadorFormadoComum como fallback quando não atingir metas especiais
 */
class FinalServiceTest {

    private FinalService finalService;
    private SaveJogo save;

    @BeforeEach
    void setUp() {
        finalService = new FinalService();
        // save inicial: sanidade=70, tempo=70, notas=50.0, dinheiro=100.0
        save = new SaveJogo(new Jogador("aluno_teste", "123"));
    }

    @Test
    //deve retornar vazio quando nenhum atributo atingiu limite crítico
    void deveRetornarVazioQuandoNaoHouverFinalBrusco() {
        Optional<FinalJogador> resultado = finalService.verificarFinalBrusco(save);
        assertTrue(resultado.isEmpty());
        assertNull(save.getFinalJogador());
    }

    @Test
  //deve acionar FinalJogadorBurnout quando sanidade ou tempo chegarem a zero
    void deveAcionarFinalBurnout() {
        save.getAtributos().aplicar(new Efeito(-70, 0, 0, 0)); // Sanidade vai para 0

        Optional<FinalJogador> resultado = finalService.verificarFinalBrusco(save);

        assertTrue(resultado.isPresent());
        assertInstanceOf(FinalJogadorBurnout.class, resultado.get());
        assertEquals("Esgotamento Total (Burnout)", save.getTituloFinalAlcancado());
    }

    @Test
    //deve acionar FinalJogadorJubilado quando índice de notas chegar a zero
    void deveAcionarFinalJubilado() {
        save.getAtributos().aplicar(new Efeito(0, 0, -50.0, 0)); // Notas vão para 0.0

        Optional<FinalJogador> resultado = finalService.verificarFinalBrusco(save);

        assertTrue(resultado.isPresent());
        assertInstanceOf(FinalJogadorJubilado.class, resultado.get());
        assertEquals("Jubilado", save.getTituloFinalAlcancado());
    }

    @Test
    //deve acionar FinalJogadorEndividado quando dinheiro atingir o limite mínimo (-50.0)
    void deveAcionarFinalEndividado() {
        save.getAtributos().aplicar(new Efeito(0, 0, 0, -150.0)); // Dinheiro vai para -50.0

        Optional<FinalJogador> resultado = finalService.verificarFinalBrusco(save);

        assertTrue(resultado.isPresent());
        assertInstanceOf(FinalJogadorEndividado.class, resultado.get());
        assertEquals("Endividado", save.getTituloFinalAlcancado());
    }

    @Test
    //deve definir FinalJogadorEmpreendedor no fim normal se dinheiro > 200.0
    void deveDefinirFinalEmpreendedor() {
        save.getAtributos().aplicar(new Efeito(0, 0, 0, 150.0)); // Dinheiro vai para 250.0

        FinalJogador resultado = finalService.definirFinalNormal(save);

        assertInstanceOf(FinalJogadorEmpreendedor.class, resultado);
        assertEquals("Empreendedor", save.getTituloFinalAlcancado());
    }

    @Test
    //deve definir FinalJogadorAcademico no fim normal se notas > 80.0
    void deveDefinirFinalAcademico() {
        save.getAtributos().aplicar(new Efeito(0, 0, 35.0, 0)); // Notas vão para 85.0

        FinalJogador resultado = finalService.definirFinalNormal(save);

        assertInstanceOf(FinalJogadorAcademico.class, resultado);
        assertEquals("Acadêmico", save.getTituloFinalAlcancado());
    }

    @Test
    //deve definir FinalJogadorFormadoComum como fallback quando não atingir metas especiais
    void deveDefinirFinalFormadoComumComoFallback() {
        // Mantém valores iniciais (dinheiro=100, notas=50)
        FinalJogador resultado = finalService.definirFinalNormal(save);

        assertInstanceOf(FinalJogadorFormadoComum.class, resultado);
        assertEquals("Formado comum", save.getTituloFinalAlcancado());
    }
}
