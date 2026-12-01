package com.grupo.semestre404.repository;

import com.grupo.semestre404.model.Jogador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Interface de repositório para a entidade Jogador, fornecendo métodos para operações de persistência.
 */
public interface JogadorRepository extends JpaRepository<Jogador, Long> {
    Optional<Jogador> findByUsername(String username);
}