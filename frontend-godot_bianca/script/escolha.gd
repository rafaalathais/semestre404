extends Control

@export_file("*.json") var arquivo_escolha: String
@export_file("*.tscn") var proxima_cena: String

const CENA_MENU := "res://menu_principal.tscn"

enum Estado { SITUACAO, ESCOLHENDO, CONSEQUENCIA }

@onready var caixa = $CaixaDialogo
@onready var hud = $HudAtributos
@onready var opcoes: VBoxContainer = $Opcoes
@onready var botoes: Array = [$Opcoes/Opcao1, $Opcoes/Opcao2, $Opcoes/Opcao3]

var estado: Estado = Estado.SITUACAO
var dados: Dictionary = {}

func _ready() -> void:
	dados = carregar_dados(arquivo_escolha)
	if dados.is_empty():
		push_error("Nenhum dado carregado. Confira o arquivo_escolha no Inspetor.")
		return
	opcoes.visible = false
	hud.visible = true
	atualizar_hud()
	configurar_opcoes()
	caixa.mostrar_fala(dados.get("narrador", "Narrador"), dados["texto"])

func carregar_dados(caminho: String) -> Dictionary:
	if caminho == "" or not FileAccess.file_exists(caminho):
		return {}
	var arquivo = FileAccess.open(caminho, FileAccess.READ)
	var resultado = JSON.parse_string(arquivo.get_as_text())
	if resultado == null or not resultado.has("texto"):
		return {}
	return resultado

func configurar_opcoes() -> void:
	var lista: Array = dados.get("opcoes", [])
	for i in botoes.size():
		var botao: TextureButton = botoes[i]
		if i >= lista.size():
			botao.visible = false
			continue
		var op: Dictionary = lista[i]
		var liberada: bool = requisito_ok(op)
		botao.disabled = not liberada
		var texto: String = op["texto"]
		if not liberada:
			texto = op.get("texto_bloqueado", texto)
		botao.get_node("Texto").text = texto
		botao.pressed.connect(_on_opcao.bind(op))

func requisito_ok(op: Dictionary) -> bool:
	var req: Dictionary = op.get("requer", {})
	if req.has("tempo_min") and Jogo.tempo < req["tempo_min"]:
		return false
	return true

func _process(_delta: float) -> void:
	# Quando o texto da situação termina de digitar, mostra as opções
	if estado == Estado.SITUACAO and not caixa.digitando:
		estado = Estado.ESCOLHENDO
		opcoes.visible = true

func _input(event: InputEvent) -> void:
	var clicou: bool = event is InputEventMouseButton and event.pressed and event.button_index == MOUSE_BUTTON_LEFT
	if not (clicou or event.is_action_pressed("ui_accept")):
		return
	match estado:
		Estado.SITUACAO:
			if caixa.digitando:
				get_viewport().set_input_as_handled()
				caixa.completar()
		Estado.CONSEQUENCIA:
			get_viewport().set_input_as_handled()
			if caixa.digitando:
				caixa.completar()
			else:
				avancar()

func _on_opcao(op: Dictionary) -> void:
	if estado != Estado.ESCOLHENDO:
		return
	Jogo.aplicar_efeito(op.get("efeito", {}))
	if op.has("flag"):
		Jogo.set(op["flag"], true)
	atualizar_hud()
	opcoes.visible = false
	estado = Estado.CONSEQUENCIA
	caixa.mostrar_fala(dados.get("narrador", "Narrador"), op["consequencia"])

func atualizar_hud() -> void:
	hud.atualizar(Jogo.sanidade, Jogo.notas, Jogo.tempo, Jogo.dinheiro)

func avancar() -> void:
	if Jogo.atingiu_limite_minimo():
		push_warning("Final brusco: cena de final ainda não existe.")
	if proxima_cena != "":
		get_tree().change_scene_to_file(proxima_cena)
	else:
		get_tree().change_scene_to_file(CENA_MENU)
