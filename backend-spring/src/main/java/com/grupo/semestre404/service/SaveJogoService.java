package com.grupo.semestre404.service;

import com.grupo.semestre404.dto.EventoRequestDTO;
import com.grupo.semestre404.exception.RegraJogoException;
import com.grupo.semestre404.model.Jogador;
import com.grupo.semestre404.model.SaveJogo;
import com.grupo.semestre404.repository.JogadorRepository;
import com.grupo.semestre404.repository.SaveJogoRepository;
import com.grupo.semestre404.service.evento.EventoEscolha;
import com.grupo.semestre404.service.evento.EventoEscolhaFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Serviço responsável por gerenciar o ciclo de vida do save,
 * autenticação de jogadores e aplicação polimórfica de eventos e finais.
 */
@Service
public class SaveJogoService {

    private final SaveJogoRepository saveJogoRepository;
    private final JogadorRepository jogadorRepository;
    private final EventoEscolhaFactory eventoEscolhaFactory;
    private final FimDeJogoService fimDeJogoService;

    @Autowired
    public SaveJogoService(
            SaveJogoRepository saveJogoRepository,
            JogadorRepository jogadorRepository,
            EventoEscolhaFactory eventoEscolhaFactory, FimDeJogoService fimDeJogoService) {
        this.saveJogoRepository = saveJogoRepository;
        this.jogadorRepository = jogadorRepository;
        this.eventoEscolhaFactory = eventoEscolhaFactory;
        this.fimDeJogoService = fimDeJogoService;
    }

    /**
     * Realiza o login ou cadastro de um jogador com base no username e senha fornecidos.
     *
     * @param username O nome de usuário do jogador.
     * @param senha    A senha do jogador.
     * @return O objeto SaveJogo correspondente ao jogador autenticado ou recém-cadastrado.
     * @throws RegraJogoException Se ocorrer algum erro durante o processo de login ou cadastro.
     */
    public SaveJogo loginOuCadastrar(String username, String senha) throws RegraJogoException {
        if (username == null || username.isBlank() || senha == null || senha.isBlank()) {
            throw new RegraJogoException("Usuário e senha são obrigatórios!");
        }

        Optional<Jogador> jogadorExistente = jogadorRepository.findByUsername(username);

        if (jogadorExistente.isPresent()) {
            Jogador jogador = jogadorExistente.get();
            if (!jogador.getSenha().equals(senha)) {
                throw new RegraJogoException("Senha incorreta!");
            }
            return saveJogoRepository.findByJogador(jogador)
                    .orElseGet(() -> saveJogoRepository.save(new SaveJogo(jogador)));
        }

        Jogador novoJogador = jogadorRepository.save(new Jogador(username, senha));
        SaveJogo novoSave = new SaveJogo(novoJogador);
        return saveJogoRepository.save(novoSave);
    }

    /**
     * Processa uma jogada enviada pelo front-end Godot, aplicando efeitos
     * e avaliando conquistas e finais elegíveis.
     *
     * @param dto Objeto contendo os detalhes do evento e do save.
     * @return O objeto SaveJogo atualizado após a execução do evento.
     * @throws RegraJogoException Se ocorrer algum erro durante o processamento da jogada.
     */
    public SaveJogo processarJogada(EventoRequestDTO dto) throws RegraJogoException {
        SaveJogo save = saveJogoRepository.findById(dto.getSaveId())
                .orElseThrow(() -> new RegraJogoException("Save não encontrado para o ID: " + dto.getSaveId()));

        try {
            EventoEscolha evento = eventoEscolhaFactory.criarEventoEscolha(dto);
            evento.executarEventoEscolha(save);
        } catch (IllegalArgumentException e) {
            throw new RegraJogoException(e.getMessage());
        }


        // Na carta sorteada, o próprio EventoEscolhaCarta já preencheu o codigoEscolha no save!
        if (!"CARTA".equalsIgnoreCase(dto.getTipoEvento()) && dto.getDeltaCodigoEscolha() != null) {
            save.setCodigoEscolha(dto.getDeltaCodigoEscolha());
        }
        if (dto.getDeltaCodigoEvento() != null && !dto.getDeltaCodigoEvento().isBlank()) {
            save.setEventoAtual(dto.getDeltaCodigoEvento());
        }

        return saveJogoRepository.save(save);
    }


    public SaveJogo finalizarPartida(Long saveId, boolean ultimaCenaConcluida) throws RegraJogoException {
        SaveJogo save = saveJogoRepository.findById(saveId)
                .orElseThrow(() -> new RegraJogoException("Save não encontrado!"));

        // Avalia polimorficamente os finais (bruscos ou normais) e as conquistas, preenchendo save.definirFinal(...)
        fimDeJogoService.verificarFimDeJogo(save, ultimaCenaConcluida);

        return saveJogoRepository.save(save); // Salva tituloFinalAlcancado no MySQL!
    }


}
