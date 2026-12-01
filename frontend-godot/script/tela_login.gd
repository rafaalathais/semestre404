extends Control

const MODO_OFFLINE := false

const CENA_MENU := "res://scenes/menu_principal.tscn"

@onready var input_user: LineEdit = $VBoxContainer/username
@onready var input_senha: LineEdit = $VBoxContainer/senha
@onready var botao_entrar: Button = $Button

func _ready() -> void:
	Jogo.login_concluido.connect(_on_login_concluido)

func _on_button_pressed() -> void:

	if MODO_OFFLINE:
		get_tree().change_scene_to_file(CENA_MENU)
		return
		
	var user := input_user.text.strip_edges()
	var senha := input_senha.text.strip_edges()
	if user.is_empty() or senha.is_empty():
		push_warning("Preencha usuário e senha!")
		return
	
	botao_entrar.disabled = true
	Jogo.realizar_login(user, senha)

func _on_login_concluido(sucesso: bool, mensagem: String) -> void:
	botao_entrar.disabled = false
	if sucesso:
		get_tree().change_scene_to_file(CENA_MENU)
	else:
		push_error("Erro no login: " + mensagem)
