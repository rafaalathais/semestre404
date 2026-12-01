extends Control

@export_file("*.json") var arquivo_cartas: String
@export_file("*.tscn") var proxima_cena: String
@export var verso: Texture2D
@export var frente: Texture2D

const CENA_MENU := "res://menu_principal.tscn"
const CENA_FINAL := "res://scenes/final.tscn"
const COR_SORTE := Color("ffffffff")
const COR_AZAR := Color("fffefeff")

@onready var caixa = $CaixaDialogo
@onready var hud = $HudAtributos
@onready var botoes: Array = [$Cartas/Carta1, $Cartas/Carta2]

var cartas: Array = []
var escolhido: bool = false
var esperando_fim: bool = false

func _ready() -> void:
	var todas: Array = carregar(arquivo_cartas)
	if todas.is_empty():
		push_error("Nenhuma carta carregada. Confira arquivo_cartas no Inspetor.")
		return
	cartas = [sortear(todas, "sorte"), sortear(todas, "azar")]
	cartas.shuffle()  # o jogador não sabe qual é qual

	hud.visible = true
	atualizar_hud()
	for i in botoes.size():
		var b: TextureButton = botoes[i]
		b.texture_normal = verso
		b.get_node("Texto").text = ""
		b.pressed.connect(_on_virar.bind(i))
	caixa.mostrar_fala("Narrador", "Você achou na biblioteca duas cartas viradas. Uma é sorte, a outra é azar. Qual você escolhe?")

func carregar(caminho: String) -> Array:
	if caminho == "" or not FileAccess.file_exists(caminho):
		return []
	var arquivo = FileAccess.open(caminho, FileAccess.READ)
	var dados = JSON.parse_string(arquivo.get_as_text())
	if dados == null or not dados.has("cartas"):
		return []
	return dados["cartas"]

# Baralho com ciclo: só sorteia cartas ainda não vistas; quando acabam, zera o tipo.
func sortear(todas: Array, tipo: String) -> Dictionary:
	var do_tipo: Array = todas.filter(func(c): return c["tipo"] == tipo)
	var candidatas: Array = do_tipo.filter(func(c): return not Jogo.cartas_vistas.has(c["id"]))
	if candidatas.is_empty():
		for c in do_tipo:
			Jogo.cartas_vistas.erase(c["id"])
		candidatas = do_tipo
	return candidatas.pick_random()

func _on_virar(i: int) -> void:
	if escolhido:
		return
	escolhido = true
	var c: Dictionary = cartas[i]
	var b: TextureButton = botoes[i]
	b.pivot_offset = b.size / 2.0

	var t1 := create_tween()
	t1.tween_property(b, "scale:x", 0.0, 0.2)
	await t1.finished

	# Uma única frente: sorte e azar se diferenciam pelo texto e pela cor
	b.texture_normal = frente
	var label: Label = b.get_node("Texto")
	var eh_sorte: bool = c["tipo"] == "sorte"
	label.text = "%s\n\n%s" % ["SORTE" if eh_sorte else "AZAR", c["titulo"]]
	label.add_theme_color_override("font_color", COR_SORTE if eh_sorte else COR_AZAR)

	var t2 := create_tween()
	t2.tween_property(b, "scale:x", 1.0, 0.2)
	await t2.finished

	Jogo.cartas_vistas.append(c["id"])
	Jogo.aplicar_efeito(c["efeito"], Jogo.fator_grade)
	atualizar_hud()
	caixa.mostrar_fala("Narrador", c["texto"])
	esperando_fim = true

func atualizar_hud() -> void:
	hud.atualizar(Jogo.sanidade, Jogo.notas, Jogo.tempo, Jogo.dinheiro)

func _input(event: InputEvent) -> void:
	var clicou: bool = event is InputEventMouseButton and event.pressed and event.button_index == MOUSE_BUTTON_LEFT
	if not (clicou or event.is_action_pressed("ui_accept")):
		return
	if caixa.digitando:
		get_viewport().set_input_as_handled()
		caixa.completar()
		return
	if not esperando_fim:
		return
	get_viewport().set_input_as_handled()
	# Final brusco: algum atributo chegou no limite mínimo
	if Jogo.atingiu_limite_minimo():
		get_tree().change_scene_to_file(CENA_FINAL)
		return
	get_tree().change_scene_to_file(proxima_cena if proxima_cena != "" else CENA_MENU)
