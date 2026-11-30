extends Control

@onready var label_sanidade: Label = $LabelSanidade
@onready var label_notas: Label = $LabelNotas
@onready var label_tempo: Label = $LabelTempo
@onready var label_dinheiro: Label = $LabelDinheiro

func _ready() -> void:
	atualizar(Jogo.sanidade, Jogo.notas, Jogo.tempo, Jogo.dinheiro)

func atualizar(sanidade: int, notas: float, tempo: int, dinheiro: float) -> void:
	label_sanidade.text = "Sanidade: %d/100" % sanidade
	label_notas.text = "Notas: %d/100" % int(notas)
	label_tempo.text = "Tempo: %d/100" % tempo
	label_dinheiro.text = "R$ %.2f" % dinheiro
