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

@Service
public class SaveJogoService {

    private final SaveJogoRepository saveJogoRepository;
    private final JogadorRepository jogadorRepository;
    private final EventoEscolhaFactory eventoEscolhaFactory;

    @Autowired
    public SaveJogoService(
            SaveJogoRepository saveJogoRepository,
            JogadorRepository jogadorRepository,
            EventoEscolhaFactory eventoEscolhaFactory) {
        this.saveJogoRepository = saveJogoRepository;
        this.jogadorRepository = jogadorRepository;
        this.eventoEscolhaFactory = eventoEscolhaFactory;
    }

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

    public SaveJogo processarJogada(EventoRequestDTO dto) throws RegraJogoException {
        SaveJogo save = saveJogoRepository.findById(dto.getSaveId())
                .orElseThrow(() -> new RegraJogoException("Save não encontrado para o ID: " + dto.getSaveId()));

        try {
            EventoEscolha evento = eventoEscolhaFactory.criarEventoEscolha(dto);
            evento.executarEventoEscolha(save);
        } catch (IllegalArgumentException e) {
            throw new RegraJogoException(e.getMessage());
        }

        if (dto.getDeltaCodigoCapitulo() != null && !dto.getDeltaCodigoCapitulo().isBlank()) {
            save.setCapituloAtual(dto.getDeltaCodigoCapitulo());
        }
        // Na carta sorteada, o próprio EventoEscolhaCarta já preencheu o codigoEscolha no save!
        if (!"CARTA".equalsIgnoreCase(dto.getTipoEvento()) && dto.getDeltaCodigoEscolha() != null) {
            save.setCodigoEscolha(dto.getDeltaCodigoEscolha());
        }
        if (dto.getDeltaCodigoEvento() != null && !dto.getDeltaCodigoEvento().isBlank()) {
            save.setDialogoAtual(dto.getDeltaCodigoEvento());
        }

        return saveJogoRepository.save(save);
    }
}
