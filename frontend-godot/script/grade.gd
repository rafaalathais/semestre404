extends Control

@export_file("*.json") var arquivo_grades: String
@export_file("*.tscn") var proxima_cena: String
@export var tex_normal: Texture2D
@export var tex_hover: Texture2D
@export var fonte: Font

const TAMANHO_PAINEL := Vector2(560, 373)
const COR_NORMAL := Color("6b0f1a")
const COR_HOVER := Color("f8e3c4")

var dados_grade: Dictionary = {}

var aguardando: bool = false
var grade_pendente: Dictionary = {}

# Áreas dos slots em proporção da imagem (x, y, largura, altura)
const SLOTS := [
	Rect2(0.254, 0.034, 0.501, 0.152),  # dificuldade
	Rect2(0.124, 0.220, 0.752, 0.098),
	Rect2(0.124, 0.339, 0.752, 0.098),
	Rect2(0.124, 0.459, 0.752, 0.098),
	Rect2(0.124, 0.578, 0.752, 0.098),
	Rect2(0.124, 0.698, 0.752, 0.098),
	Rect2(0.124, 0.820, 0.752, 0.098),
]

@onready var paineis: HBoxContainer = $Paineis
@onready var hud = $HudAtributos

func _ready() -> void:

	Jogo.jogada_processada.connect(_on_jogada_processada)

	var grades: Array = carregar(arquivo_grades)
	if grades.is_empty():
		push_error("Nenhuma grade carregada. Confira arquivo_grades no Inspetor.")
		return
	for g in grades:
		paineis.add_child(criar_painel(g))

func carregar(caminho: String) -> Array:
	if caminho == "" or not FileAccess.file_exists(caminho):
		return []
	var arquivo = FileAccess.open(caminho, FileAccess.READ)
	var dados = JSON.parse_string(arquivo.get_as_text())

	if dados == null:
		return []
	dados_grade = dados
	return dados.get("opcoes", dados.get("grades", []))

func criar_painel(g: Dictionary) -> TextureButton:
	var b := TextureButton.new()
	b.texture_normal = tex_normal
	b.texture_hover = tex_hover
	b.texture_pressed = tex_hover
	b.ignore_texture_size = true
	b.stretch_mode = TextureButton.STRETCH_KEEP_ASPECT_CENTERED
	b.custom_minimum_size = TAMANHO_PAINEL
	b.size_flags_vertical = Control.SIZE_SHRINK_CENTER

	var titulo_grade: String = g.get("titulo", g.get("nome", "Grade"))
	var textos: Array = [titulo_grade]

	for d in g["disciplinas"]:
		textos.append("%s · %s" % [d["nome"], d["nivel"]])

	var labels: Array = []
	for i in SLOTS.size():
		var l := Label.new()
		l.text = textos[i] if i < textos.size() else ""
		l.anchor_left = SLOTS[i].position.x
		l.anchor_top = SLOTS[i].position.y
		l.anchor_right = SLOTS[i].end.x
		l.anchor_bottom = SLOTS[i].end.y
		l.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
		l.vertical_alignment = VERTICAL_ALIGNMENT_CENTER
		l.clip_text = true
		l.mouse_filter = Control.MOUSE_FILTER_IGNORE
		l.add_theme_color_override("font_color", COR_NORMAL)
		l.add_theme_font_size_override("font_size", 18 if i > 0 else 24)
		if fonte:
			l.add_theme_font_override("font", fonte)
		b.add_child(l)
		labels.append(l)

	b.mouse_entered.connect(_cor_labels.bind(labels, COR_HOVER))
	b.mouse_exited.connect(_cor_labels.bind(labels, COR_NORMAL))
	b.pressed.connect(_on_escolheu.bind(g))
	return b

func _cor_labels(labels: Array, cor: Color) -> void:
	for l in labels:
		l.add_theme_color_override("font_color", cor)

func _on_escolheu(g: Dictionary) -> void:

	if aguardando or Jogo.requisicao_em_andamento:
		return

	aguardando = true
	grade_pendente = g

	Jogo.enviar_jogada(
		"GRADE",
		"grade_" + str(Jogo.periodo),
		dados_grade.get("codigoEvento", "grade_periodo_4"),
		g
	)

func _on_jogada_processada(sucesso: bool, mensagem: String) -> void:

	if not aguardando:
		return

	aguardando = false

	if not sucesso:
		push_error(mensagem)
		return

	Jogo.fator_grade = float(grade_pendente.get("fator", 1.0))

	Jogo.nome_grade = grade_pendente.get(
		"nome", grade_pendente.get("titulo", "")
	)

	if proxima_cena != "":
		get_tree().change_scene_to_file(proxima_cena)