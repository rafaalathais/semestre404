extends Control

const CENA_MENU := "res://scenes/menu_principal.tscn"

@onready var label_erro: Label = $VBoxContainer/LabelErro
@onready var input_user: LineEdit = $VBoxContainer/username
@onready var input_senha: LineEdit = $VBoxContainer/senha
@onready var botao_entrar: Button = $Button

func _ready() -> void:
	Jogo.login_concluido.connect(_on_login_concluido)

func _on_button_pressed() -> void:
	var user := input_user.text.strip_edges()
	var senha := input_senha.text.strip_edges()
	if user.is_empty() or senha.is_empty():
		_mostrar_erro("Preencha usuário e senha!")
		push_warning("Preencha usuário e senha!")
		return
	if label_erro:
		label_erro.text = "Conectando..."
	botao_entrar.disabled = true
	Jogo.realizar_login(user, senha)
	

func _on_login_concluido(sucesso: bool, mensagem: String) -> void:
	if not is_inside_tree():
		return
	botao_entrar.disabled = false
	if sucesso:
		get_tree().change_scene_to_file(CENA_MENU)
	else:
		_mostrar_erro(mensagem)
		push_error("Erro no login: " + mensagem)

		
func _mostrar_erro(texto: String) -> void:
	if label_erro:
		label_erro.text = texto
	else:
		push_error(texto)
