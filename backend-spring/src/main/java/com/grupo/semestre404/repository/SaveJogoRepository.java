package com.grupo.semestre404.repository;
import com.grupo.semestre404.model.SaveJogo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.grupo.semestre404.model.Jogador;

public interface SaveJogoRepository extends JpaRepository<SaveJogo, Long> {
    Optional<SaveJogo> findByJogador(Jogador jogador);
}
