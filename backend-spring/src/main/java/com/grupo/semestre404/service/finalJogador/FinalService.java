package com.grupo.semestre404.service.finalJogador;

import com.grupo.semestre404.model.SaveJogo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FinalService {

    // Bruscos: encerram o jogo na hora. Ordem = prioridade se mais de um for elegível.
    private final List<FinalJogador> finaisBruscos = List.of(
            new FinalJogadorBurnout(),
            new FinalJogadorJubilado(),
            new FinalJogadorEndividado()
    );

    // Avaliados só no fim do 4º período (último). FormadoComum é o fallback (sempre elegível).
    private final List<FinalJogador> finaisNormais = List.of(
            new FinalJogadorEmpreendedor(),
            new FinalJogadorAcademico(),
            new FinalJogadorFormadoComum()
    );

    /** Chamar depois de aplicar o efeito de cada carta/escolha. Se retornar um final, o jogo acabou. */
    public Optional<FinalJogador> verificarFinalBrusco(SaveJogo save) {
        Optional<FinalJogador> final_ = finaisBruscos.stream()
                .filter(f -> f.verificarElegibilidade(save.getAtributos()))
                .findFirst();
        final_.ifPresent(save::definirFinal);
        return final_;
    }

    /** Chamar ao terminar o 4º período sem final brusco. */
    public FinalJogador definirFinalNormal(SaveJogo save) {
        FinalJogador escolhido = finaisNormais.stream()
                .filter(f -> f.verificarElegibilidade(save.getAtributos()))
                .findFirst()
                .orElseThrow(); // nunca acontece: FormadoComum sempre é elegível
        save.definirFinal(escolhido);
        return escolhido;
    }

    /** Atalho para o fim do período final: brusco tem prioridade, senão o final normal. */
    public FinalJogador definirFinalDaPartida(SaveJogo save) {
        return verificarFinalBrusco(save).orElseGet(() -> definirFinalNormal(save));
    }
}
