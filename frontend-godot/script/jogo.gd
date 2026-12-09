extends Node

signal atributos_atualizados
signal jogada_processada(sucesso: bool, mensagem: String)
signal login_concluido(sucesso: bool, mensagem: String)

const API_URL := "http://localhost:8080/save-jogo"

var save_id: int = -1
var evento_atual: String = "cena_01"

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
			# Lê "eventoAtual" (que retorna o codigoEvento salvo no SaveJogo.java)
			evento_atual = dados.get("eventoAtual", "cena_01")
			_sincronizar_atributos_do_json(dados)
			login_concluido.emit(true, "")
		else:
			var msg = body.get_string_from_utf8()
			login_concluido.emit(false, msg if msg != "" else "Falha no login (" + str(code) + ")")
	)

	var payload := {"username": username, "senha": senha}
	http.request(API_URL + "/login", ["Content-Type: application/json"], HTTPClient.METHOD_POST, JSON.stringify(payload))

func enviar_jogada(tipo_evento: String, cod_evento: String, opcao: Dictionary) -> void:
	var efeitos: Dictionary = opcao.get("efeitos", opcao.get("efeito", {}))
	evento_atual = cod_evento

	# 1. Atualização otimista local (a HUD responde imediatamente sem esperar a rede)
	sanidade = clamp(sanidade + int(efeitos.get("sanidade", 0)), 0, 100)
	tempo = clamp(tempo + int(efeitos.get("tempo", 0)), 0, 100)
	notas = clamp(notas + float(efeitos.get("indiceNotas", efeitos.get("notas", 0.0))), 0.0, 100.0)
	dinheiro = max(dinheiro + float(efeitos.get("dinheiro", 0.0)), -50.0)
	atributos_atualizados.emit()

	# 2. Envia o EventoRequestDTO para o Spring Boot validar e salvar no MySQL
	if save_id == -1:
		jogada_processada.emit(true, "Modo offline (sem saveId)")
		return

	var http := HTTPRequest.new()
	add_child(http)
	http.request_completed.connect(func(_res, code, _headers, body):
		http.queue_free()
		if code == 200:
			var dados = JSON.parse_string(body.get_string_from_utf8())
			_sincronizar_atributos_do_json(dados)
			jogada_processada.emit(true, "")
		else:
			var erro_msg = body.get_string_from_utf8()
			jogada_processada.emit(false, erro_msg)
	)

	var payload := {
		"saveId": save_id,
		"tipoEvento": tipo_evento,
		"deltaSanidade": int(efeitos.get("sanidade", 0)),
		"deltaTempo": int(efeitos.get("tempo", 0)),
		"deltaNotas": float(efeitos.get("indiceNotas", efeitos.get("notas", 0.0))),
		"deltaDinheiro": float(efeitos.get("dinheiro", 0.0)),
		"deltaCodigoEvento": cod_evento,
		"deltaCodigoEscolha": opcao.get("codigoEscolha", ""),
	}
	http.request(API_URL + "/jogada", ["Content-Type: application/json"], HTTPClient.METHOD_POST, JSON.stringify(payload))

func _sincronizar_atributos_do_json(dados_save: Dictionary) -> void:
	if dados_save.has("atributos") and dados_save["atributos"] != null:
		var attr: Dictionary = dados_save["atributos"]
		sanidade = int(attr.get("sanidade", sanidade))
		tempo = int(attr.get("tempo", tempo))
		notas = float(attr.get("indiceNotas", notas))
		dinheiro = float(attr.get("dinheiro", dinheiro))
	atributos_atualizados.emit()

func registrar_fim_no_backend(ultima_cena_concluida: bool = true) -> void:
	if save_id == -1:
		return
	var http := HTTPRequest.new()
	add_child(http)
	http.request_completed.connect(func(_res, code, _headers, body):
		http.queue_free()
		if code != 200:
			push_error("Erro ao salvar final (" + str(code) + "): " + body.get_string_from_utf8())
	)
	var url := API_URL + "/" + str(save_id) + "/finalizar?ultimaCena=" + str(ultima_cena_concluida)
	http.request(url, [], HTTPClient.METHOD_POST)
