extends TextureRect

signal fala_concluida
signal clicada
signal escolha_feita(escolha: Dictionary)

@onready var nome_label: Label = $NomePersonagem
@onready var texto_label: RichTextLabel = $MarginContainer/VBoxContainer/Texto
@onready var container_escolhas: VBoxContainer = $Escolhas

@onready var label_dinheiro = get_node_or_null("BarraStatus/LabelDinheiro")
@onready var label_tempo = get_node_or_null("BarraStatus/LabelTempo")
@onready var label_sanidade = get_node_or_null("BarraStatus/LabelSanidade")
@onready var label_notas = get_node_or_null("BarraStatus/LabelNotas")

var digitando: bool = false
var tween: Tween
var aguardando_escolha: bool = false

func _ready() -> void:
	if GameManager:
		GameManager.status_atualizado.connect(atualizar_barra)
		atualizar_barra()

func atualizar_barra() -> void:
	if label_dinheiro == null:
		return
	var s = GameManager.status_jogador
	label_dinheiro.text = "Dinheiro: R$ " + str(s["dinheiro"])
	label_tempo.text = "Tempo: " + str(s["tempo"]) + "h"
	label_sanidade.text = "Sanidade: " + str(s["sanidade"]) + "%"
	label_notas.text = "Notas: " + str(s["indiceNotas"])

func mostrar_fala(fala: Dictionary, velocidade: float = 0.03) -> void:
	limpar_escolhas()
	aguardando_escolha = fala.has("choices") and not fala["choices"].is_empty()

	var nome: String = fala.get("character", "")
	var texto: String = fala.get("text", "")
	
	nome_label.text = nome
	texto_label.text = texto
	texto_label.visible_ratio = 0.0
	digitando = true

	if tween:
		tween.kill()
	tween = create_tween()
	tween.tween_property(texto_label, "visible_ratio", 1.0, texto.length() * velocidade)
	tween.finished.connect(func(): _terminou(fala))

func completar(fala: Dictionary) -> void:
	if tween:
		tween.kill()
	texto_label.visible_ratio = 1.0
	_terminou(fala)

func _terminou(fala: Dictionary) -> void:
	digitando = false
	# Quando o texto termina de digitar, se houver "choices", desenha os botões na tela
	if aguardando_escolha:
		for escolha in fala["choices"]:
			var btn = Button.new()
			btn.text = escolha["text"]
			btn.pressed.connect(func():
				aguardando_escolha = false
				limpar_escolhas()
				escolha_feita.emit(escolha)
			)
			container_escolhas.add_child(btn)
	fala_concluida.emit()

func limpar_escolhas() -> void:
	if container_escolhas == null:
		return
	for filho in container_escolhas.get_children():
		filho.queue_free()
		
func _gui_input(event: InputEvent) -> void:
	if not aguardando_escolha and event is InputEventMouseButton and event.pressed and event.button_index == MOUSE_BUTTON_LEFT:
		clicada.emit()
