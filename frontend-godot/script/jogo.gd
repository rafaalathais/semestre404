extends Node

signal atributos_atualizados
signal jogada_processada(sucesso: bool, mensagem: String)
signal login_concluido(sucesso: bool, mensagem: String)

const API_URL := "http://localhost:8080/save-jogo"

var save_id: int = -1
var capitulo_atual: String = "periodo_4"

const SANIDADE_MIN := 0
const SANIDADE_MAX := 100
const TEMPO_MIN := 0
const TEMPO_MAX := 100
const NOTAS_MIN := 0.0
const NOTAS_MAX := 100.0
const DINHEIRO_MIN := -50.0

var sanidade: int = 70
var tempo: int = 70
var notas: float = 50.0
var dinheiro: float = 100.0

# Flags de memória de escolha
var estagio: bool = false
var startup: bool = false

# Grade escolhida no período atual
var fator_grade: float = 1.0
var nome_grade: String = ""

var requisicao_em_andamento: bool = false
var codigo_escolha: String = ""

var periodo: int = 4

# Cartas já vistas (não zera no reiniciar, para o ciclo continuar entre partidas)
var cartas_vistas: Array = []

func reiniciar() -> void:
	sanidade = 70
	tempo = 70
	notas = 50.0
	dinheiro = 100.0
	estagio = false
	startup = false
	fator_grade = 1.0
	nome_grade = ""
	periodo = 4

func aplicar_efeito(efeito: Dictionary, fator: float = 1.0) -> void:
	sanidade = clampi(sanidade + roundi(efeito.get("sanidade", 0) * fator), SANIDADE_MIN, SANIDADE_MAX)
	tempo = clampi(tempo + roundi(efeito.get("tempo", 0) * fator), TEMPO_MIN, TEMPO_MAX)
	notas = clampf(notas + efeito.get("notas", 0) * fator, NOTAS_MIN, NOTAS_MAX)
	dinheiro = maxf(dinheiro + efeito.get("dinheiro", 0) * fator, DINHEIRO_MIN)

func atingiu_limite_minimo() -> bool:
	return sanidade <= SANIDADE_MIN or tempo <= TEMPO_MIN or notas <= NOTAS_MIN or dinheiro <= DINHEIRO_MIN
	
func realizar_login(username: String, senha: String) -> void:
	var http := HTTPRequest.new()
	add_child(http)
	http.request_completed.connect(func(_res, code, _headers, body):
		http.queue_free()
		if code == 200:
			var dados = JSON.parse_string(body.get_string_from_utf8())
			save_id = dados.get("id", -1)
			capitulo_atual = dados.get("capituloAtual", "periodo_4")
			_sincronizar_atributos_do_json(dados)
			login_concluido.emit(true, "")
		else:
			var msg = body.get_string_from_utf8()
			login_concluido.emit(false, msg if msg != "" else "Falha no login (" + str(code) + ")")
	)

	var payload := {"username": username, "senha": senha}
	http.request(API_URL + "/login", ["Content-Type: application/json"], HTTPClient.METHOD_POST, JSON.stringify(payload))


func enviar_jogada(tipo_evento: String, cod_capitulo: String, cod_evento: String, opcao: Dictionary) -> void:

	if requisicao_em_andamento:
		return

	if save_id == -1:
		jogada_processada.emit(false, "Faça login primeiro")
		return

	var efeitos: Dictionary = opcao.get("efeitos", {})

	var payload := {
		"saveId": save_id,
		"tipoEvento": tipo_evento,
		"deltaSanidade": int(efeitos.get("sanidade", 0)),
		"deltaTempo": int(efeitos.get("tempo", 0)),
		"deltaNotas": float(efeitos.get("indiceNotas", efeitos.get("notas", 0))),
		"deltaDinheiro": float(efeitos.get("dinheiro", 0)),
		"deltaCodigoEvento": cod_evento,
		"deltaCodigoEscolha": opcao.get("codigoEscolha", ""),
		"deltaCodigoCapitulo": cod_capitulo
	}

	if tipo_evento.to_upper() == "CARTA":
		payload["cartasVistas"] = cartas_vistas.duplicate()

	if tipo_evento.to_upper() == "GRADE":
		var fator := float(opcao.get("fator", 1.0))

		if is_equal_approx(fator, 1.0):
			payload["dificuldadeGrade"] = "FACIL"

		elif is_equal_approx(fator, 1.25):
			payload["dificuldadeGrade"] = "MEDIANA"

		elif is_equal_approx(fator, 1.5):
			payload["dificuldadeGrade"] = "DIFICIL"

		else:
			jogada_processada.emit(false, "Dificuldade inválida")
			return

	var http := HTTPRequest.new()
	add_child(http)
	http.timeout = 15.0

	requisicao_em_andamento = true

	http.request_completed.connect(func(result, code, _headers, body):

		http.queue_free()
		requisicao_em_andamento = false

		if result == HTTPRequest.RESULT_SUCCESS and code == 200:

			var dados = JSON.parse_string(body.get_string_from_utf8())

			if not dados is Dictionary or not dados.get("atributos") is Dictionary:
				jogada_processada.emit(false, "Resposta inválida")
				return

			capitulo_atual = dados.get("capituloAtual", capitulo_atual)

			var escolha = dados.get("codigoEscolha")
			codigo_escolha = str(escolha) if escolha != null else ""

			_sincronizar_atributos_do_json(dados)

			print("Jogada processada pelo Java")
			print(dados["atributos"])

			jogada_processada.emit(true, "")

		else:
			jogada_processada.emit(false, "Erro HTTP: " + str(code))
	)

	print("Enviando jogada: ", JSON.stringify(payload))

	var erro := http.request(
		API_URL + "/jogada",
		["Content-Type: application/json"],
		HTTPClient.METHOD_POST,
		JSON.stringify(payload)
	)

	if erro != OK:
		http.queue_free()
		requisicao_em_andamento = false
		jogada_processada.emit(false, "Falha ao enviar jogada")


func _sincronizar_atributos_do_json(dados_save: Dictionary) -> void:
	if dados_save.has("atributos") and dados_save["atributos"] != null:
		var attr: Dictionary = dados_save["atributos"]
		sanidade = int(attr.get("sanidade", sanidade))
		tempo = int(attr.get("tempo", tempo))
		notas = float(attr.get("indiceNotas", notas))
		dinheiro = float(attr.get("dinheiro", dinheiro))
	atributos_atualizados.emit()
