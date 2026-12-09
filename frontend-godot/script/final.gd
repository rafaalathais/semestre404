extends Control

const CENA_CONQUISTAS := "res://scenes/conquistas.tscn"

const FUNDOS := {
	"Esgotamento Total (Burnout)": "res://assets/cenariosfinais/bornout.png",
	"Jubilado": "res://assets/cenariosfinais/jubilado.png",
	"Endividado": "res://assets/cenariosfinais/endividado.png",
	"Empreendedor": "res://assets/cenariosfinais/empreendedor.png",
	"Acadêmico": "res://assets/cenariosfinais/academico.png",
}

@onready var caixa = $CaixaDialogo
@onready var fundo: TextureRect = $Fundo
@onready var botao_conquistas: BaseButton = $BotaoConquistas

var fim: Dictionary = {}

func _ready() -> void:
	botao_conquistas.visible = false
	botao_conquistas.pressed.connect(_on_conquistas)
	if has_node("HudAtributos"):
		$HudAtributos.visible = true
		$HudAtributos.atualizar(Jogo.sanidade, Jogo.notas, Jogo.tempo, Jogo.dinheiro)

	fim = FinalLogic.calcular_final(_atributos())
	Jogo.registrar_fim_no_backend(not fim["brusco"]) # Grava titulo_final_alcancado no MySQL!


	# Fundo do final (o "Formado comum" mantém o fundo que já está na cena)
	var caminho: String = FUNDOS.get(fim["titulo"], "")
	if caminho != "" and ResourceLoader.exists(caminho):
		fundo.texture = load(caminho)

	var etiqueta: String = "Final brusco" if fim["brusco"] else "Final"
	caixa.mostrar_fala(etiqueta, "%s\n\n%s" % [fim["titulo"], fim["descricao"]])

func _atributos() -> Dictionary:
	return {
		"sanidade": Jogo.sanidade,
		"tempo": Jogo.tempo,
		"notas": Jogo.notas,
		"dinheiro": Jogo.dinheiro,
	}

func _input(event: InputEvent) -> void:
	var clicou: bool = event is InputEventMouseButton and event.pressed and event.button_index == MOUSE_BUTTON_LEFT
	if not (clicou or event.is_action_pressed("ui_accept")):
		return
	if caixa.digitando:
		get_viewport().set_input_as_handled()
		caixa.completar()
		return
	if botao_conquistas.visible:
		return
	botao_conquistas.visible = true

func _on_conquistas() -> void:
	get_tree().change_scene_to_file(CENA_CONQUISTAS)
