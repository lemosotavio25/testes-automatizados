# language: pt
@regressivo
Funcionalidade: Cadastro de monitoramento de equipamentos
  Como usuário da API
  Quero cadastrar equipamentos e registrar leituras
  Para monitorar o consumo de energia dos equipamentos

  Cenário: Cadastro de novo equipamento com sucesso
    Quando eu fizer login no sistema
    E eu tenho os seguintes dados do equipamento:
      | campo         | valor           |
      | nome          | Ar Condicionado |
      | localizacao   | Sala 01         |
      | limiteEnergia | 1500            |
    E eu enviar a requisição para o endpoint "/equipamentos" de cadastro de equipamentos
    Então o status code da resposta deve ser 201
    E a resposta deve respeitar o schema "schemas/equipamento_cadastrado_schema.json"

  Cenário: Registrar leitura de consumo do equipamento
    Quando eu fizer login no sistema
    E eu tenho os seguintes dados de leitura:
      | campo         | valor |
      | equipamentoId | 1     |
      | consumoWatts  | 1200  |
    E eu enviar a requisição para o endpoint "/leituras" de registro de leitura
    Então o status code da resposta deve ser 201
    E a resposta deve respeitar o schema "schemas/leitura_cadastrada_schema.json"

  Cenário: Listar equipamentos cadastrados
    Quando eu fizer login no sistema
    E eu enviar a requisição GET para o endpoint "/equipamentos"
    Então o status code da resposta deve ser 200
    E a resposta deve conter uma lista de equipamentos