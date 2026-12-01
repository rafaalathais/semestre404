extends TextureRect

signal fala_concluida
signal clicada

@onready var nome_label: Label = $NomePersonagem
@onready var texto_label: RichTextLabel = $MarginContainer/VBoxContainer/Texto

var digitando: bool = false
var tween: Tween

func mostrar_fala(nome: String, texto: String, velocidade: float = 0.03) -> void:
	nome_label.text = nome
	texto_label.text = texto
	texto_label.visible_ratio = 0.0
	digitando = true

	if tween:
		tween.kill()
	tween = create_tween()
	tween.tween_property(texto_label, "visible_ratio", 1.0, texto.length() * velocidade)
	tween.finished.connect(_terminou)

func completar() -> void:
	if tween:
		tween.kill()
	texto_label.visible_ratio = 1.0
	_terminou()

func _terminou() -> void:
	digitando = false
	fala_concluida.emit()

func _gui_input(event: InputEvent) -> void:
	if event is InputEventMouseButton and event.pressed and event.button_index == MOUSE_BUTTON_LEFT:
		clicada.emit()
