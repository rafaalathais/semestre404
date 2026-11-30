extends Control

<<<<<<< HEAD
const CENA_JOGO := "res://scenes/primeira_cena.tscn"
=======
const CENA_JOGO := "res://scenes/historia_jogador.tscn"
>>>>>>> origin/branch-julio

@onready var painel_config: Panel = $PainelConfig
@onready var btn_jogar: Control = $Botoes/BtnJogar
@onready var btn_config: Control = $Botoes/BtnConfig
@onready var btn_sair: Control = $Botoes/BtnSair

func _ready() -> void:
	painel_config.visible = false

	btn_jogar.pressed.connect(_on_jogar)
	btn_config.pressed.connect(_on_config)
	btn_sair.pressed.connect(_on_sair)

	# Lista de botões com efeito de hover
	for botao in $Botoes.get_children():
		botao.mouse_entered.connect(_on_hover.bind(botao))
		botao.mouse_exited.connect(_on_sair_hover.bind(botao))

func _on_jogar() -> void:
	get_tree().change_scene_to_file(CENA_JOGO)

func _on_config() -> void:
	painel_config.visible = true

func _on_voltar() -> void:
	painel_config.visible = false

func _on_sair() -> void:
	get_tree().quit()

func _on_volume_alterado(valor: float) -> void:
	AudioServer.set_bus_volume_db(0, linear_to_db(valor))

func _on_tela_cheia(ativado: bool) -> void:
	if ativado:
		DisplayServer.window_set_mode(DisplayServer.WINDOW_MODE_FULLSCREEN)
	else:
		DisplayServer.window_set_mode(DisplayServer.WINDOW_MODE_WINDOWED)

func _on_hover(botao: Control) -> void:
	botao.modulate = Color(1.2, 1.2, 1.2)

func _on_sair_hover(botao: Control) -> void:
	botao.modulate = Color(1, 1, 1)
