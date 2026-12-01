package com.grupo.semestre404.service;

import com.grupo.semestre404.dto.EventoRequestDTO;
import com.grupo.semestre404.exception.RegraJogoException;
import com.grupo.semestre404.model.Jogador;
import com.grupo.semestre404.model.SaveJogo;
import com.grupo.semestre404.repository.JogadorRepository;
import com.grupo.semestre404.repository.SaveJogoRepository;
import com.grupo.semestre404.service.evento.EventoEscolhaFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes para a classe SaveJogoService
 * São testados os seguintes cenários:
 * 1. Cadastrar um novo jogador quando o usuário não existir.
 * 2. Lançar RegraJogoException quando a senha estiver incorreta.
 * 3. Lançar RegraJogoException quando username ou senha forem vazios.
 * 4. Processar jogada de DIALOGO, atualizar atributos e salvar no repositório.
 * 5. Lançar RegraJogoException quando o saveId não for encontrado.
 * 6. Converter IllegalArgumentException da Factory em RegraJogoException.
 */
@ExtendWith(MockitoExtension.class)
class SaveJogoServiceTest {

    //mockito é pra simular o comportamento de dependências externas, como o MySQL, sem precisar de um banco real. aqui, estamos simulando os repositórios para testar o SaveJogoService isoladamente.
    @Mock
    private SaveJogoRepository saveJogoRepository;

    @Mock
    private JogadorRepository jogadorRepository;

    private EventoEscolhaFactory eventoEscolhaFactory;
    private SaveJogoService saveJogoService;

    @BeforeEach
    void setUp() {
        // usa a Factory real para testar o polimorfismo junto com o Service
        eventoEscolhaFactory = new EventoEscolhaFactory();
        saveJogoService = new SaveJogoService(saveJogoRepository, jogadorRepository, eventoEscolhaFactory);
    }

    @Test
    // deve cadastrar um novo jogador e criar save inicial quando usuário não existir
    void CadastrarNovoJogadorQuandoNaoExistir() throws RegraJogoException {
        when(jogadorRepository.findByUsername("novo_aluno")).thenReturn(Optional.empty());
        when(jogadorRepository.save(any(Jogador.class))).thenAnswer(inv -> inv.getArgument(0));
        when(saveJogoRepository.save(any(SaveJogo.class))).thenAnswer(inv -> inv.getArgument(0));

        SaveJogo resultado = saveJogoService.loginOuCadastrar("novo_aluno", "1234");

        assertNotNull(resultado);
        assertEquals("novo_aluno", resultado.getJogador().getUsername());
        assertEquals(70, resultado.getAtributos().getSanidade());
        verify(jogadorRepository, times(1)).save(any(Jogador.class));
        verify(saveJogoRepository, times(1)).save(any(SaveJogo.class));
    }

    @Test
    // deve lançar RegraJogoException quando a senha estiver incorreta
    void LancarExcecaoSenhaIncorreta() {
        Jogador jogadorExistente = new Jogador("joana", "senha_certa");
        when(jogadorRepository.findByUsername("joana")).thenReturn(Optional.of(jogadorExistente));

        RegraJogoException excecao = assertThrows(RegraJogoException.class, () -> {
            saveJogoService.loginOuCadastrar("joana", "senha_errada");
        });

        assertEquals("Senha incorreta!", excecao.getMessage());
        verify(saveJogoRepository, never()).save(any());
    }

    @Test
    //deve lançar RegraJogoException quando username ou senha forem vazios
    void deveLancarExcecaoQuandoCredenciaisForemVazias() {
        assertThrows(RegraJogoException.class, () -> saveJogoService.loginOuCadastrar("", "123"));
        assertThrows(RegraJogoException.class, () -> saveJogoService.loginOuCadastrar("user", "   "));
    }

    @Test
    // deve processar jogada de DIALOGO, atualizar atributos e salvar no repositório
    void deveProcessarJogadaDialogoComSucesso() throws RegraJogoException {
        Jogador jogador = new Jogador("maria", "123");
        SaveJogo save = new SaveJogo(jogador); // Inicia: sanidade=70, tempo=70, notas=50, dinheiro=100

        EventoRequestDTO dto = new EventoRequestDTO();
        dto.setSaveId(1L);
        dto.setTipoEvento("GRADE");
        dto.setDeltaSanidade(-10);
        dto.setDeltaTempo(-5);
        dto.setDeltaNotas(15.0);
        dto.setDeltaDinheiro(0.0);
        dto.setDeltaCodigoCapitulo("periodo_4");
        dto.setDeltaCodigoEvento("evento_ru");
        dto.setDeltaCodigoEscolha("estudar_biblioteca");

        when(saveJogoRepository.findById(1L)).thenReturn(Optional.of(save));
        when(saveJogoRepository.save(any(SaveJogo.class))).thenAnswer(inv -> inv.getArgument(0));

        SaveJogo saveAtualizado = saveJogoService.processarJogada(dto);

        assertEquals(58, saveAtualizado.getAtributos().getSanidade());
        assertEquals(64, saveAtualizado.getAtributos().getTempo());
        assertEquals(68.0, saveAtualizado.getAtributos().getIndiceNotas(), 0.01);
        assertEquals("periodo_4", saveAtualizado.getCapituloAtual());
        assertEquals("evento_ru", saveAtualizado.getDialogoAtual());
        assertEquals("estudar_biblioteca", saveAtualizado.getCodigoEscolha());
    }

    @Test
    // deve lançar RegraJogoException quando o saveId não for encontrado
    void deveLancarExcecaoQuandoSaveNaoExistir() {
        EventoRequestDTO dto = new EventoRequestDTO();
        dto.setSaveId(999L);

        when(saveJogoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RegraJogoException.class, () -> saveJogoService.processarJogada(dto));
    }

    @Test
    // deve converter IllegalArgumentException da Factory em RegraJogoException
    void deveLancarRegraJogoExceptionQuandoTipoEventoForInvalido() {
        SaveJogo save = new SaveJogo(new Jogador("maria", "123"));
        EventoRequestDTO dto = new EventoRequestDTO();
        dto.setSaveId(1L);
        dto.setTipoEvento("EVENTO_DESCONHECIDO");

        when(saveJogoRepository.findById(1L)).thenReturn(Optional.of(save));

        assertThrows(RegraJogoException.class, () -> saveJogoService.processarJogada(dto));
    }
}
