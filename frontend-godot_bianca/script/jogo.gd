extends Node

const SANIDADE_MIN := 0
const SANIDADE_MAX := 100
const TEMPO_MIN := 0
const TEMPO_MAX := 100
const NOTAS_MIN := 0.0
const NOTAS_MAX := 100.0
const DINHEIRO_MIN := -50.0

var sanidade: int = 70
var tempo: int = 70
var notas: float = 50.0
var dinheiro: float = 100.0

# Flags de memória de escolha
var estagio: bool = false
var startup: bool = false

# Grade escolhida no período atual
var fator_grade: float = 1.0
var nome_grade: String = ""

var periodo: int = 4

func reiniciar() -> void:
	sanidade = 70
	tempo = 70
	notas = 50.0
	dinheiro = 100.0
	estagio = false
	startup = false
	fator_grade = 1.0
	nome_grade = ""
	periodo = 4

func aplicar_efeito(efeito: Dictionary, fator: float = 1.0) -> void:
	sanidade = clampi(sanidade + roundi(efeito.get("sanidade", 0) * fator), SANIDADE_MIN, SANIDADE_MAX)
	tempo = clampi(tempo + roundi(efeito.get("tempo", 0) * fator), TEMPO_MIN, TEMPO_MAX)
	notas = clampf(notas + efeito.get("notas", 0) * fator, NOTAS_MIN, NOTAS_MAX)
	dinheiro = maxf(dinheiro + efeito.get("dinheiro", 0) * fator, DINHEIRO_MIN)

func atingiu_limite_minimo() -> bool:
	return sanidade <= SANIDADE_MIN or tempo <= TEMPO_MIN or notas <= NOTAS_MIN or dinheiro <= DINHEIRO_MIN
