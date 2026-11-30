extends Control

# Escolhidos no Inspetor, para cada cena
@export_file("*.json") var arquivo_dialogo: String
@export_file("*.tscn") var proxima_cena: String

<<<<<<< HEAD
const CENA_MENU := "res://scenes/tela_inicial.tscn"
=======
const CENA_MENU := "res://menu_principal.tscn"
>>>>>>> origin/branch-julio

@onready var personagem: TextureRect = $Personagem
@onready var caixa = $CaixaDialogo

var falas: Array = []
var indice: int = 0

func _ready() -> void:
	falas = carregar_falas(arquivo_dialogo)
	if falas.is_empty():
		push_error("Nenhuma fala carregada. Confira o arquivo_dialogo no Inspetor.")
		return
	mostrar_fala()

func carregar_falas(caminho: String) -> Array:
	if caminho == "" or not FileAccess.file_exists(caminho):
		return []
	var arquivo = FileAccess.open(caminho, FileAccess.READ)
	var dados = JSON.parse_string(arquivo.get_as_text())
	if dados == null or not dados.has("falas"):
		return []
	return dados["falas"]

func mostrar_fala() -> void:
	var fala = falas[indice]
	caixa.mostrar_fala(fala["nome"], fala["texto"])

	var sprite: String = fala.get("sprite", "")
	if sprite != "":
		personagem.texture = load(sprite)
		personagem.visible = true
	else:
		personagem.visible = false
<<<<<<< HEAD
=======
		
	if fala.get("mostrar_hud", false) and has_node("HudAtributos"):
		$HudAtributos.visible = true
>>>>>>> origin/branch-julio

func _input(event: InputEvent) -> void:
	if falas.is_empty():
		return
	var clicou: bool = event is InputEventMouseButton and event.pressed and event.button_index == MOUSE_BUTTON_LEFT
	if clicou or event.is_action_pressed("ui_accept"):
		get_viewport().set_input_as_handled()
		avancar()

func avancar() -> void:
	if caixa.digitando:
		caixa.completar()
		return

	indice += 1
	if indice < falas.size():
		mostrar_fala()
	else:
		fim_dos_dialogos()

func fim_dos_dialogos() -> void:
	if proxima_cena != "":
		get_tree().change_scene_to_file(proxima_cena)
	else:
		get_tree().change_scene_to_file(CENA_MENU)
