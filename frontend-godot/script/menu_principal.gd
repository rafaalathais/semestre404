extends Control


const CENA_JOGO := "res://scenes/historia_jogador.tscn"
# Mapa ligando o codigoCapitulo salvo no MySQL ao arquivo .tscn correspondente
const MAPA_CENAS := {
	"cena_01": "res://scenes/historia_jogador.tscn",
	"grade_periodo_4": "res://scenes/grade.tscn",
	"periodo4_escolha_estagio": "res://scenes/escolha.tscn",
	"evento_ru_p4": "res://scenes/cenaRU.tscn"
}

@onready var btn_jogar: Control = $Botoes/BtnJogar
@onready var btn_continuar: Control = $Botoes/BtnContinuar
@onready var btn_sair: Control = $Botoes/BtnSair

func _ready() -> void:
	# Habilita o botão Continuar apenas se o jogador já passou da cena inicial
	var tem_save_andamento: bool = Jogo.evento_atual != "" and Jogo.evento_atual != "dialogo_01" and MAPA_CENAS.has(Jogo.evento_atual)
	if btn_continuar:
		btn_continuar.disabled = not tem_save_andamento
		
	btn_jogar.pressed.connect(_on_jogar)
	btn_continuar.pressed.connect(_on_continuar)
	btn_sair.pressed.connect(_on_sair)

func _on_jogar() -> void:
	Jogo.reiniciar()
	Jogo.evento_atual = "cena_01"
	get_tree().change_scene_to_file(CENA_JOGO)

func _on_continuar() -> void:
	var ev: String = Jogo.evento_atual
	if MAPA_CENAS.has(ev):
		get_tree().change_scene_to_file(MAPA_CENAS[ev])
	else:
		get_tree().change_scene_to_file(CENA_JOGO)

func _on_sair() -> void:
	get_tree().quit()

func _on_volume_alterado(valor: float) -> void:
	AudioServer.set_bus_volume_db(0, linear_to_db(valor))

func _on_tela_cheia(ativado: bool) -> void:
	if ativado:
		DisplayServer.window_set_mode(DisplayServer.WINDOW_MODE_FULLSCREEN)
	else:
		DisplayServer.window_set_mode(DisplayServer.WINDOW_MODE_WINDOWED)
