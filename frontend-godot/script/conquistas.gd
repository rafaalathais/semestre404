extends Control

const CENA_MENU := "res://scenes/menu_principal.tscn"

@onready var botao_menu: BaseButton = $BotaoMenu
@onready var cartas := {
	"Mente Sã": $Cartas/CartaMenteSa,
	"Milionário": $Cartas/CartaMilionario,
}

func _ready() -> void:
	botao_menu.pressed.connect(_on_menu)
	await get_tree().process_frame  # espera o container calcular os tamanhos
	for c in FinalLogic.calcular_conquistas(_atributos()):
		var carta: TextureRect = cartas.get(c["titulo"])
		if carta == null:
			continue
		if c["alcancada"]:
			_revelar(carta)
		else:
			carta.modulate = Color(0.25, 0.25, 0.25, 1.0)  # bloqueada: escura

func _revelar(carta: TextureRect) -> void:
	carta.pivot_offset = carta.size / 2.0
	carta.scale = Vector2(0.8, 0.8)
	var t := create_tween()
	t.tween_property(carta, "scale", Vector2.ONE, 0.35).set_trans(Tween.TRANS_BACK).set_ease(Tween.EASE_OUT)

func _atributos() -> Dictionary:
	return {
		"sanidade": Jogo.sanidade,
		"tempo": Jogo.tempo,
		"notas": Jogo.notas,
		"dinheiro": Jogo.dinheiro,
	}

func _on_menu() -> void:
	Jogo.reiniciar()
	get_tree().change_scene_to_file(CENA_MENU)
