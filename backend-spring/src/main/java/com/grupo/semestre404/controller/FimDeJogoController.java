package com.grupo.semestre404.controller;

import com.grupo.semestre404.dto.FimDeJogoDTO;
import com.grupo.semestre404.model.SaveJogo;
import com.grupo.semestre404.repository.SaveJogoRepository;
import com.grupo.semestre404.service.FimDeJogoService;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/save-jogo")
@CrossOrigin(origins = "*")
public class FimDeJogoController {

    private final SaveJogoRepository saveJogoRepository;
    private final FimDeJogoService fimDeJogoService;

    public FimDeJogoController(SaveJogoRepository saveJogoRepository,
                              FimDeJogoService fimDeJogoService) {
        this.saveJogoRepository = saveJogoRepository;
        this.fimDeJogoService = fimDeJogoService;
    }

    @PostMapping("/finalizar")
    @Transactional
    public FimDeJogoDTO finalizar(@RequestBody Map<String, Long> dados) {
        Long saveId = dados.get("saveId");
        if (saveId == null || saveId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "saveId inválido");
        }

        SaveJogo save = saveJogoRepository.findById(saveId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Save não encontrado"));

        FimDeJogoDTO fim = fimDeJogoService.verificarFimDeJogo(save, true)
                .orElseThrow();

        saveJogoRepository.save(save);
        return fim;
    }
}
