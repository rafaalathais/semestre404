extends Node

signal status_atualizado
const API_URL = "http://localhost:8080/save-jogo"

var save_id: int = -1
var status_jogador: Dictionary = {
	"sanidade": 0,
	"tempo": 0,
	"indiceNotas": 0.0,
	"dinheiro": 0.0
}

# Chamado ao clicar em "Iniciar Jogo" na Tela Inicial
func iniciar_novo_jogo_backend(username: String = "Jogador1", senha: String = "123") -> void:
	var http = HTTPRequest.new()
	add_child(http)
	http.request_completed.connect(func(res, code, headers, body):
		http.queue_free()
		if code == 200:
			var dados = JSON.parse_string(body.get_string_from_utf8())
			save_id = dados["id"]
			# Puxa os valores exatos definidos no JogadorAtributos.inicial() do Java!
			var attr = dados["atributos"]
			status_jogador["sanidade"] = attr["sanidade"]
			status_jogador["tempo"] = attr["tempo"]
			status_jogador["indiceNotas"] = attr["indiceNotas"]
			status_jogador["dinheiro"] = attr["dinheiro"]
			status_atualizado.emit()
		else:
			push_error("Erro ao criar save no Spring Boot: " + str(code))
	)
	var url = API_URL + "/novo?username=" + username.uri_encode() + "&senha=" + senha.uri_encode()
	http.request(url, [], HTTPClient.METHOD_POST)

# Chamado sempre que o jogador clica em uma escolha ou carta
func registrar_jogada_backend(tipo_evento: String, codigo_evento: String, escolha: Dictionary, cena_atual: String) -> void:
	var efeitos = escolha.get("efeitos", {})
	
	# Atualiza localmente na hora para a barra responder sem lag
	for chave in efeitos.keys():
		if status_jogador.has(chave):
			status_jogador[chave] += efeitos[chave]
	status_atualizado.emit()

	# Envia para o Spring Boot validar regras (limites, conquistas, finais) e salvar no MySQL
	if save_id == -1:
		return

	var http = HTTPRequest.new()
	add_child(http)
	http.request_completed.connect(func(res, code, headers, body):
		http.queue_free()
		if code == 200:
			var dados = JSON.parse_string(body.get_string_from_utf8())
			var attr = dados["atributos"]
			# Sincroniza com os valores validados pelo Java (ex: travados entre 0 e 100)
			status_jogador["sanidade"] = attr["sanidade"]
			status_jogador["tempo"] = attr["tempo"]
			status_jogador["indiceNotas"] = attr["indiceNotas"]
			status_jogador["dinheiro"] = attr["dinheiro"]
			status_atualizado.emit()
	)

	var payload = {
		"saveId": save_id,
		"tipoEvento": tipo_evento,
		"deltaSanidade": efeitos.get("sanidade", 0),
		"deltaTempo": efeitos.get("tempo", 0),
		"deltaIndiceNotas": efeitos.get("indiceNotas", 0.0),
		"deltaDinheiro": efeitos.get("dinheiro", 0.0),
		"codigoEvento": codigo_evento,
		"codigoEscolha": escolha.get("code", ""),
		"codigoCapitulo": cena_atual
	}
	http.request(API_URL + "/jogada", ["Content-Type: application/json"], HTTPClient.METHOD_POST, JSON.stringify(payload))
