extends Control

const CENA_CONQUISTAS := "res://scenes/conquistas.tscn"

const FUNDOS := {
	"Esgotamento Total (Burnout)": "res://assets/cenariosfinais/bornout.png",
	"Jubilado": "res://assets/cenariosfinais/jubilado.png",
	"Endividado": "res://assets/cenariosfinais/endividado.png",
	"Empreendedor": "res://assets/cenariosfinais/empreendedor.png",
	"Acadêmico": "res://assets/cenariosfinais/academico.png",
}

@onready var caixa = $CaixaDialogo
@onready var fundo: TextureRect = $Fundo
@onready var botao_conquistas: BaseButton = $BotaoConquistas

var fim: Dictionary = {}
var aguardando: bool = false
var falhou: bool = false

func _ready() -> void:
	botao_conquistas.visible = false
	botao_conquistas.pressed.connect(_on_conquistas)
	if has_node("HudAtributos"):
		$HudAtributos.visible = true
		$HudAtributos.atualizar(Jogo.sanidade, Jogo.notas, Jogo.tempo, Jogo.dinheiro)

	if Jogo.has_meta("resultado_final"):
		Jogo.remove_meta("resultado_final")
	if Jogo.save_id == -1:
		# F6: permite testar a aparência sem login.
		var local = FinalLogic.calcular_final(_atributos())
		var titulos: Array = []
		for c in FinalLogic.calcular_conquistas(_atributos()):
			if c["alcancada"]:
				titulos.append(c["titulo"])
		_exibir_final({
			"tituloFinal": local["titulo"],
			"descricaoFinal": local["descricao"],
			"brusco": local["brusco"],
			"conquistas": titulos
		})
		return
	_solicitar_final()

func _solicitar_final() -> void:
	if aguardando:
		return
	aguardando = true
	falhou = false
	botao_conquistas.visible = false
	caixa.mostrar_fala("Narrador", "Consultando o resultado da partida...")
	var http := HTTPRequest.new()
	add_child(http)
	http.timeout = 15.0
	http.request_completed.connect(_receber_final.bind(http))
	var erro := http.request(
		Jogo.API_URL + "/finalizar",
		["Content-Type: application/json"],
		HTTPClient.METHOD_POST,
		JSON.stringify({"saveId": Jogo.save_id})
	)
	if erro != OK:
		http.queue_free()
		_mostrar_erro("Não foi possível enviar a requisição.")

func _receber_final(result: int, code: int, _headers: PackedStringArray, body: PackedByteArray, http: HTTPRequest) -> void:
	http.queue_free()
	aguardando = false
	if result != HTTPRequest.RESULT_SUCCESS or code != 200:
		_mostrar_erro("Falha ao consultar o final (HTTP " + str(code) + ").")
		return
	var dados = JSON.parse_string(body.get_string_from_utf8())
	if not dados is Dictionary:
		_mostrar_erro("Resposta inválida do servidor.")
		return
	if not dados.has("tituloFinal") or not dados.has("descricaoFinal") or not dados.has("brusco") or not dados.get("conquistas") is Array:
		_mostrar_erro("Resposta incompleta do servidor.")
		return
	_exibir_final(dados)

func _mostrar_erro(mensagem: String) -> void:
	aguardando = false
	falhou = true
	push_error(mensagem)
	caixa.mostrar_fala("Erro", mensagem)
	botao_conquistas.get_node("Texto").text = "Tentar novamente"
	botao_conquistas.visible = true

func _exibir_final(dados: Dictionary) -> void:
	fim = dados
	Jogo.set_meta("resultado_final", dados)
	botao_conquistas.get_node("Texto").text = "Ver Conquistas"
	var caminho: String = FUNDOS.get(fim["tituloFinal"], "")
	if caminho != "":
		if ResourceLoader.exists(caminho):
			fundo.texture = load(caminho)
		else:
			push_warning("Imagem do final não encontrada: " + caminho)
	var etiqueta: String = "Final brusco" if fim["brusco"] else "Final"
	caixa.mostrar_fala(etiqueta, "%s\n\n%s" % [fim["tituloFinal"], fim["descricaoFinal"]])

func _atributos() -> Dictionary:
	return {
		"sanidade": Jogo.sanidade,
		"tempo": Jogo.tempo,
		"notas": Jogo.notas,
		"dinheiro": Jogo.dinheiro,
	}

func _input(event: InputEvent) -> void:
	if aguardando or falhou:
		return
	var clicou: bool = event is InputEventMouseButton and event.pressed and event.button_index == MOUSE_BUTTON_LEFT
	if not (clicou or event.is_action_pressed("ui_accept")):
		return
	if caixa.digitando:
		get_viewport().set_input_as_handled()
		caixa.completar()
		return
	if botao_conquistas.visible:
		return
	botao_conquistas.visible = true

func _on_conquistas() -> void:
	if falhou:
		_solicitar_final()
		return
	if not fim.is_empty():
		var erro := get_tree().change_scene_to_file(CENA_CONQUISTAS)
		if erro != OK:
			push_error("Não foi possível abrir conquistas.tscn: " + str(erro))
