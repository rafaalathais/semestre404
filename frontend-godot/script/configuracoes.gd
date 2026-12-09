extends CanvasLayer

const CENA_MENU := "res://scenes/menu_principal.tscn"

@onready var painel_config: ColorRect = $PainelConfig
@onready var btn_config: BaseButton = $BtnConfig
@onready var btn_continuar: BaseButton = $PainelConfig/BtnContinuar
@onready var btn_sair: BaseButton = $PainelConfig/BtnSair

func _ready() -> void:
	layer = 100
	painel_config.visible = false
	btn_config.visible = true

func _process(_delta: float) -> void:
	var cena_atual = get_tree().current_scene
	if cena_atual == null:
		return

	# Esconde apenas na tela de login; aparece por cima de todas as outras telas
	var eh_login: bool = cena_atual.scene_file_path.ends_with("tela_login.tscn")
	var eh_menu: bool = cena_atual.scene_file_path.ends_with("menu_principal.tscn")
	visible = (not eh_login) and (not eh_menu)
	if eh_login or eh_menu:
		painel_config.visible = false
	elif not painel_config.visible:
		btn_config.visible = true

func _on_btn_config_pressed() -> void:
	btn_config.visible = false
	painel_config.visible = true

func _on_btn_continuar_pressed() -> void:
	btn_config.visible = true
	painel_config.visible = false

func _on_btn_sair_pressed() -> void:
	get_tree().quit()


func _on_btn_menu_pressed() -> void:
	painel_config.visible = false
	btn_config.visible = false
	get_tree().change_scene_to_file(CENA_MENU)
