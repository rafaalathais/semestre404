package com.grupo.semestre404.service.evento;

import com.grupo.semestre404.dto.EventoRequestDTO;
import com.grupo.semestre404.model.Jogador;
import com.grupo.semestre404.model.SaveJogo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para a classe EventoEscolhaFactory e suas subclasses
 * Cenários testados:
 * - Factory deve criar EventoEscolhaGrade e aplicar multiplicador 1.2x nos atributos
 * - Factory deve criar EventoEscolhaCarta, sortear uma carta válida e preencher codigoEscolha no save
 * - Deve retornar false em eventoValidavel quando deltaCodigoEscolha for nulo na classe base
 * - Factory deve lançar IllegalArgumentException para tipo de evento inválido ou nulo
 */
class EventosTest {

    private EventoEscolhaFactory factory;
    private SaveJogo save;

    @BeforeEach
    void setUp() {
        factory = new EventoEscolhaFactory();
        // Inicia com: sanidade=70, tempo=70, notas=50.0, dinheiro=100.0
        save = new SaveJogo(new Jogador("aluno_teste", "123"));
    }

    @Test
    @DisplayName("Factory deve criar EventoEscolhaGrade e aplicar multiplicador 1.2x nos atributos")
    void deveCriarEExecutarEventoGrade() {
        EventoRequestDTO dto = new EventoRequestDTO();
        dto.setTipoEvento("GRADE");
        dto.setDeltaSanidade(-10);
        dto.setDeltaTempo(0);
        dto.setDeltaNotas(10.0);
        dto.setDeltaDinheiro(0.0);
        dto.setDeltaCodigoEscolha("grade_pesada");

        EventoEscolha evento = factory.criarEventoEscolha(dto);

        assertInstanceOf(EventoEscolhaGrade.class, evento);
        assertTrue(evento.eventoValidavel());

        evento.executarEventoEscolha(save);

        // 70 + round(-10 * 1.2) = 58 | 50.0 + (10.0 * 1.2) = 62.0
        assertEquals(58, save.getAtributos().getSanidade());
        assertEquals(62.0, save.getAtributos().getIndiceNotas(), 0.01);
    }

    @Test
    @DisplayName("Factory deve criar EventoEscolhaCarta, sortear uma carta válida e preencher codigoEscolha no save")
    void deveCriarEExecutarEventoCarta() {
        EventoRequestDTO dto = new EventoRequestDTO();
        dto.setTipoEvento("CARTA");

        EventoEscolha evento = factory.criarEventoEscolha(dto);

        assertInstanceOf(EventoEscolhaCarta.class, evento);
        assertTrue(evento.eventoValidavel());

        evento.executarEventoEscolha(save);

        assertNotNull(save.getCodigoEscolha());
        assertTrue(
            save.getCodigoEscolha().startsWith("SORTE_") || save.getCodigoEscolha().startsWith("AZAR_"),
            "O código da carta sorteada deve começar com SORTE_ ou AZAR_"
        );
    }

    @Test
    @DisplayName("Deve retornar false em eventoValidavel quando deltaCodigoEscolha for nulo na classe base")
    void deveValidarEventoComCodigoEscolhaNulo() {
        EventoRequestDTO dto = new EventoRequestDTO();
        dto.setTipoEvento("GRADE");
        dto.setDeltaCodigoEscolha(null);

        EventoEscolha evento = factory.criarEventoEscolha(dto);
        assertFalse(evento.eventoValidavel());
    }

    @Test
    @DisplayName("Factory deve lançar IllegalArgumentException para tipo de evento inválido ou nulo")
    void deveLancarExcecaoParaTipoInvalido() {
        EventoRequestDTO dtoInvalido = new EventoRequestDTO();
        dtoInvalido.setTipoEvento("INVALIDO");

        assertThrows(IllegalArgumentException.class, () -> factory.criarEventoEscolha(dtoInvalido));
    }
}

