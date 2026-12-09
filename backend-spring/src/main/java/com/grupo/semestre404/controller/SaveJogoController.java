package com.grupo.semestre404.controller;

import com.grupo.semestre404.dto.EventoRequestDTO;
import com.grupo.semestre404.exception.RegraJogoException;
import com.grupo.semestre404.model.SaveJogo;
import com.grupo.semestre404.service.SaveJogoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/save-jogo")
@CrossOrigin(origins = "*")
public class SaveJogoController {

    private final SaveJogoService saveJogoService;

    @Autowired
    public SaveJogoController(SaveJogoService saveJogoService) {
        this.saveJogoService = saveJogoService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciais) {
        try {
            SaveJogo save = saveJogoService.loginOuCadastrar(
                    credenciais.get("username"),
                    credenciais.get("senha")
            );
            return ResponseEntity.ok(save);
        } catch (RegraJogoException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }

    @PostMapping("/jogada")
    public ResponseEntity<?> processarJogada(@RequestBody EventoRequestDTO dto) {
        try {
            SaveJogo saveAtualizado = saveJogoService.processarJogada(dto);
            return ResponseEntity.ok(saveAtualizado);
        } catch (RegraJogoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/finalizar")
    public ResponseEntity<?> finalizarPartida(@PathVariable Long id, @RequestParam(defaultValue = "true") boolean ultimaCena) {
        try {
            return ResponseEntity.ok(saveJogoService.finalizarPartida(id, ultimaCena));
        } catch (RegraJogoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
