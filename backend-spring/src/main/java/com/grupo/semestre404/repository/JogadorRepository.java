package com.grupo.semestre404.repository;

import com.grupo.semestre404.model.Jogador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface JogadorRepository extends JpaRepository<Jogador, Long> {
    Optional<Jogador> findByUsername(String username);
}