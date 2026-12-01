class_name FinalLogic
extends RefCounted
# Apenas para pré-visualização sem login (F6). Em partida online, o Java decide.
# Uso: FinalLogic.calcular_final({"sanidade": 70, "tempo": 70, "notas": 50.0, "dinheiro": 100.0})

const DINHEIRO_MIN := -50.0
const EMPREENDEDOR_DINHEIRO := 200.0
const ACADEMICO_NOTAS := 80.0
const MENTE_SA_SANIDADE := 80
const MILIONARIO_DINHEIRO := 250.0

# Retorna {"titulo": String, "descricao": String, "brusco": bool}
static func calcular_final(a: Dictionary) -> Dictionary:
	# Bruscos (têm prioridade, nesta ordem)
	if a["sanidade"] <= 0 or a["tempo"] <= 0:
		return {"titulo": "Esgotamento Total (Burnout)",
			"descricao": "Sua sanidade ou seu tempo chegaram a zero e você precisou trancar o curso.",
			"brusco": true}
	if a["notas"] <= 0:
		return {"titulo": "Jubilado",
			"descricao": "Suas notas ficaram baixas demais e a universidade te desligou.",
			"brusco": true}
	if a["dinheiro"] <= DINHEIRO_MIN:
		return {"titulo": "Endividado",
			"descricao": "As dívidas se acumularam e você não teve como continuar na faculdade.",
			"brusco": true}
	# Normais (Empreendedor antes de Acadêmico)
	if a["dinheiro"] > EMPREENDEDOR_DINHEIRO:
		return {"titulo": "Empreendedor",
			"descricao": "Você montou seu próprio negócio antes mesmo de se formar.",
			"brusco": false}
	if a["notas"] > ACADEMICO_NOTAS:
		return {"titulo": "Acadêmico",
			"descricao": "Seu desempenho abriu portas para mestrado e pesquisa.",
			"brusco": false}
	return {"titulo": "Formado comum",
		"descricao": "Você se formou sem grandes feitos, mas inteiro. Já é uma vitória.",
		"brusco": false}

# Retorna Array de Dictionary {"titulo", "descricao", "alcancada"} (todas, para mostrar bloqueadas também)
static func calcular_conquistas(a: Dictionary) -> Array:
	return [
		{"titulo": "Mente Sã", "descricao": "Terminar com sanidade superior a 80.",
			"alcancada": a["sanidade"] > MENTE_SA_SANIDADE},
		{"titulo": "Milionário", "descricao": "Terminar com mais de R$ 250.",
			"alcancada": a["dinheiro"] > MILIONARIO_DINHEIRO},
	]
