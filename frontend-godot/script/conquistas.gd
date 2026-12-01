extends Control

const CENA_MENU := "res://scenes/menu_principal.tscn"

@onready var botao_menu: BaseButton = $BotaoMenu
@onready var cartas := {
	"Mente Sã": $Cartas/CartaMenteSa,
	"Milionário": $Cartas/CartaMilionario,
}

func _ready() -> void:
	$Cartas/CartaMenteSa.texture = load("res://assets/caixa de dialogo/conquistamentesa.png")
	botao_menu.pressed.connect(_on_menu)
	await get_tree().process_frame  # espera o container calcular os tamanhos
	var titulos: Array = []
	if Jogo.has_meta("resultado_final"):
		var resultado: Dictionary = Jogo.get_meta("resultado_final")
		titulos = resultado.get("conquistas", [])
	elif Jogo.save_id == -1:
		# Pré-visualização com F6, sem consultar o servidor.
		for c in FinalLogic.calcular_conquistas(_atributos()):
			if c["alcancada"]:
				titulos.append(c["titulo"])
	else:
		push_warning("Resultado final ausente. Abra a cena final antes das conquistas.")

	for titulo in cartas:
		var carta: TextureRect = cartas[titulo]
		if titulos.has(titulo):
			_revelar(carta)
		else:
			carta.modulate = Color(0.25, 0.25, 0.25, 1.0)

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
	if Jogo.has_meta("resultado_final"):
		Jogo.remove_meta("resultado_final")
	Jogo.reiniciar()
	var caminho := CENA_MENU
	if not ResourceLoader.exists(caminho):
		caminho = "res://menu_principal.tscn"
	var erro := get_tree().change_scene_to_file(caminho)
	if erro != OK:
		push_error("Não foi possível abrir o menu: " + str(erro))
