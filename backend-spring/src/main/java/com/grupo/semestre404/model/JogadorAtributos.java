package com.grupo.semestre404.model;
import jakarta.persistence.Embeddable;

@Embeddable // Para que o Hibernate consiga gravar os atributos
public class JogadorAtributos {

    public static final int SANIDADE_MIN = 0;
    public static final int SANIDADE_MAX = 100;
    public static final int TEMPO_MIN = 0;
    public static final int TEMPO_MAX = 100;
    public static final double NOTAS_MIN = 0.0;
    public static final double NOTAS_MAX = 100.0;
    public static final double DINHEIRO_MIN = -50.0;
    public static final double DINHEIRO_INICIAL = 100.0;

    private int sanidade;
    private int tempo;
    private double indiceNotas;
    private double dinheiro;

    // Construtor vazio obrigatório para o JPA/Hibernate reconstruir o objeto do MySQL
    protected JogadorAtributos() {}

    public JogadorAtributos(int sanidade, int tempo, double indiceNotas, double dinheiro) {
        this.sanidade = limitar(sanidade, SANIDADE_MIN, SANIDADE_MAX);
        this.tempo = limitar(tempo, TEMPO_MIN, TEMPO_MAX);
        this.indiceNotas = limitar(indiceNotas, NOTAS_MIN, NOTAS_MAX);
        this.dinheiro = Math.max(dinheiro, DINHEIRO_MIN);
    }

    /** valores iniciais da partida. */
    public static JogadorAtributos inicial() {
        return new JogadorAtributos(70, 70, 50.0, DINHEIRO_INICIAL);
    }

    public int getSanidade() { return sanidade; }
    public int getTempo() { return tempo; }
    public double getIndiceNotas() { return indiceNotas; }
    public double getDinheiro() { return dinheiro; }

    /**
     * Altera a sanidade do jogador, garantindo que o valor permaneça dentro dos limites definidos.
     * @param variacao A variação a ser aplicada à sanidade.
     */
    public void alterarSanidade(int variacao) {
        sanidade = limitar(sanidade + variacao, SANIDADE_MIN, SANIDADE_MAX);
    }

    /**
     * Altera o tempo do jogador, garantindo que o valor permaneça dentro dos limites definidos.
     * @param variacao A variação a ser aplicada ao tempo.
     */
    public void alterarTempo(int variacao) {
        tempo = limitar(tempo + variacao, TEMPO_MIN, TEMPO_MAX);
    }

    /**
     * Altera o índice de notas do jogador, garantindo que o valor permaneça dentro dos limites definidos.
     * @param variacao A variação a ser aplicada ao índice de notas.
     */
    public void alterarIndiceNotas(double variacao) {
        indiceNotas = limitar(indiceNotas + variacao, NOTAS_MIN, NOTAS_MAX);
    }

    /**
     * Altera o dinheiro do jogador, garantindo que o valor permaneça dentro dos limites definidos.
     * @param variacao A variação a ser aplicada ao dinheiro.
     */
    public void alterarDinheiro(double variacao) {
        dinheiro = Math.max(dinheiro + variacao, DINHEIRO_MIN);
    }

    /**
     * Aplica um efeito completo (carta, grade, escolha) aos atributos do jogador.
     * @param efeito O efeito a ser aplicado.
     */
    public void aplicar(Efeito efeito) {
        alterarSanidade(efeito.sanidade());
        alterarTempo(efeito.tempo());
        alterarIndiceNotas(efeito.notas());
        alterarDinheiro(efeito.dinheiro());
    }

    /**
     * Verifica se algum dos atributos do jogador atingiu o limite mínimo.
     * @return true se algum atributo atingiu o limite mínimo, false caso contrário.
     */
    public boolean atingiuLimiteMinimo() {
        return sanidade <= SANIDADE_MIN
            || tempo <= TEMPO_MIN
            || indiceNotas <= NOTAS_MIN
            || dinheiro <= DINHEIRO_MIN;
    }

    /**
     * Limita um valor entre um mínimo e um máximo.
     * @param valor O valor a ser limitado.
     * @param min O mínimo.
     * @param max O máximo.
     * @return O valor limitado.
     */
    private static int limitar(int valor, int min, int max) {
        return Math.max(min, Math.min(max, valor));
    }

    /**
     * Limita um valor entre um mínimo e um máximo.
     * @param valor O valor a ser limitado.
     * @param min O mínimo.
     * @param max O máximo.
     * @return O valor limitado.
     */
    private static double limitar(double valor, double min, double max) {
        return Math.max(min, Math.min(max, valor));
    }
}