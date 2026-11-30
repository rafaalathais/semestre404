extends Control

class_name CenaVisualNovel

@export_file("*.json") var arquivo_dialogo: String
@export var id_inicial: String = "dialogo_01"
@export_file("*.tscn") var proxima_cena: String
@export var mostrar_barra_status: bool = true # Desmarque no Inspetor apenas na Cena 1!

const CENA_MENU := "res://scenes/tela_inicial.tscn"

@onready var personagem: TextureRect = $Personagem
@onready var caixa = $CaixaDialogo
@onready var barra_status = $CaixaDialogo/BarraStatus

var roteiro: Dictionary = {}
var id_atual: String = ""

func _ready() -> void:
	if barra_status:
		barra_status.visible = mostrar_barra_status
	
	caixa.escolha_feita.connect(_on_escolha_feita)
	carregar_roteiro(arquivo_dialogo)
	exibir_no(id_inicial)

func carregar_roteiro(caminho: String) -> void:
	if caminho == "" or not FileAccess.file_exists(caminho):
		push_error("Arquivo JSON não encontrado: " + caminho)
		return
	var arquivo = FileAccess.open(caminho, FileAccess.READ)
	roteiro = JSON.parse_string(arquivo.get_as_text())

func exibir_no(id: String) -> void:
	if id == "fim" or not roteiro.has(id):
		fim_dos_dialogos()
		return

	id_atual = id
	var dados: Dictionary = roteiro[id]

	# Atualiza o sprite do personagem usando o padrão da sua amiga
	var sprite: String = dados.get("sprite", "")
	if sprite != "":
		personagem.texture = load(sprite)
		personagem.visible = true
	else:
		personagem.visible = false

	# Mostra texto com efeito de digitação + cria botões se tiver "choices"
	caixa.mostrar_fala(dados)

func _input(event: InputEvent) -> void:
	if roteiro.is_empty() or caixa.aguardando_escolha:
		return
	var clicou: bool = event is InputEventMouseButton and event.pressed and event.button_index == MOUSE_BUTTON_LEFT
	if clicou or event.is_action_pressed("ui_accept"):
		get_viewport().set_input_as_handled()
		avancar()

func avancar() -> void:
	var dados_atuais: Dictionary = roteiro[id_atual]
	if caixa.digitando:
		caixa.completar(dados_atuais)
		return
	
	exibir_no(dados_atuais.get("next", "fim"))

func _on_escolha_feita(escolha: Dictionary) -> void:
	var dados_atuais: Dictionary = roteiro[id_atual]
	var tipo = dados_atuais.get("tipo", "DIALOGO")
	
	# Envia a jogada com o "code" da escolha para o Spring Boot!
	GameManager.registrar_jogada_backend(tipo, id_atual, escolha, name)
	
	exibir_no(escolha.get("next", "fim"))

func fim_dos_dialogos() -> void:
	if proxima_cena != "":
		get_tree().change_scene_to_file(proxima_cena)
	else:
		get_tree().change_scene_to_file(CENA_MENU)
