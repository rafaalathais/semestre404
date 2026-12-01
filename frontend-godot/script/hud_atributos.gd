extends Control

@onready var label_sanidade: Label = $LabelSanidade
@onready var label_notas: Label = $LabelNotas
@onready var label_tempo: Label = $LabelTempo
@onready var label_dinheiro: Label = $LabelDinheiro

func _ready() -> void:

	Jogo.atributos_atualizados.connect(_on_atributos_atualizados)
	_on_atributos_atualizados()

func _on_atributos_atualizados() -> void:
	atualizar(Jogo.sanidade, Jogo.notas, Jogo.tempo, Jogo.dinheiro)

func atualizar(sanidade: int, notas: float, tempo: int, dinheiro: float) -> void:
	if label_sanidade:
		label_sanidade.text = str(sanidade) + "%"
	if label_tempo:
		label_tempo.text = str(tempo) + "h"
	if label_notas:
		label_notas.text = "%.1f" % notas
	if label_dinheiro:
		label_dinheiro.text = "R$ %.2f" % dinheiro

