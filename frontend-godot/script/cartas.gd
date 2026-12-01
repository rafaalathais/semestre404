extends Control

@export_file("*.json") var arquivo_cartas: String
@export_file("*.tscn") var proxima_cena: String
@export var verso: Texture2D
@export var frente: Texture2D

const CENA_RU := "res://scenes/cenaRU.tscn"
const CENA_MENU := "res://menu_principal.tscn"
const CENA_FINAL := "res://scenes/final.tscn"
const COR_SORTE := Color("ffffffff")
const COR_AZAR := Color("fffefeff")

@onready var caixa = $CaixaDialogo
@onready var hud = $HudAtributos
@onready var botoes: Array = [$Cartas/Carta1, $Cartas/Carta2]

var cartas: Array = []
var tipos: Array = ["SORTE", "AZAR"]
var indice_pendente: int = -1
var aguardando: bool = false
var escolhido: bool = false
var esperando_fim: bool = false

func _ready() -> void:
	var todas: Array = carregar(arquivo_cartas)
	if todas.is_empty():
		push_error("Nenhuma carta carregada. Confira arquivo_cartas no Inspetor.")
		return
	cartas = todas
	tipos.shuffle()
	Jogo.jogada_processada.connect(_on_jogada_processada)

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

func _on_virar(i: int) -> void:
	if escolhido or aguardando or Jogo.requisicao_em_andamento:
		return
	aguardando = true
	indice_pendente = i
	Jogo.enviar_jogada(
		"CARTA",
		"periodo_" + str(Jogo.periodo),
		"evento_carta",
		{"codigoEscolha": tipos[i]}
	)

func _on_jogada_processada(sucesso: bool, mensagem: String) -> void:
	if not aguardando:
		return
	aguardando = false
	if not sucesso:
		push_error(mensagem)
		return

	escolhido = true
	var c: Dictionary = {}
	for carta in cartas:
		if carta.get("codigo") == Jogo.codigo_escolha:
			c = carta
			break

	if c.is_empty():
		push_error("Carta retornada pelo Java não existe no JSON: " + Jogo.codigo_escolha)
		caixa.mostrar_fala("Narrador", "Carta processada, mas não encontrada no baralho.")
		esperando_fim = true
		return

	# Se a carta já foi vista, o servidor iniciou um novo ciclo deste tipo.
	if Jogo.cartas_vistas.has(c["codigo"]):
		for carta in cartas:
			if carta["tipo"] == c["tipo"]:
				Jogo.cartas_vistas.erase(carta["codigo"])
	Jogo.cartas_vistas.append(c["codigo"])
	_revelar_carta(indice_pendente, c)

func _revelar_carta(i: int, c: Dictionary) -> void:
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

	atualizar_hud()
	caixa.mostrar_fala("Narrador", c["texto"])
	esperando_fim = true

func atualizar_hud() -> void:
	hud.atualizar(Jogo.sanidade, Jogo.notas, Jogo.tempo, Jogo.dinheiro)

func carregar_cena(caminho: String) -> void:

	print("Tentando carregar: ", caminho)

	var cena = load(caminho)

	if not cena is PackedScene:
		push_error("Não foi possível carregar: " + caminho)
		return

	var erro = get_tree().change_scene_to_packed(cena)

	if erro != OK:
		push_error("Erro na transição: " + str(erro))
	else:
		print("Transição solicitada com sucesso")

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

	if Jogo.atingiu_limite_minimo():
		print("Final brusco atingido")
		carregar_cena(CENA_FINAL)
		return

	carregar_cena(CENA_RU)
