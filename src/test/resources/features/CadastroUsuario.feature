# language: pt
@regressivo
Funcionalidade: Cadastro de novo usuário
  Como novo usuário da API
  Quero realizar um cadastro
  Para que o novo registro seja salvo corretamente no sistema

  Cenário: Cadastro de novo usuário bem-sucedido no sistema
    Dado que eu tenho os seguintes dados de cadastro:
      | campo | valor            |
      | nome  | José             |
      | email | jose@email.com   |
      | senha | senha123         |
    Quando eu enviar a requisição para o endpoint "/api/usuarios" de cadastro de usuários
    Então o status code da resposta deve ser 201
    E a resposta deve respeitar o schema "schemas/usuario_cadastrado_schema.json"

  Cenário: Cadastro de novo usuário sem sucesso ao passar senha curta
    Dado que eu tenho os seguintes dados de cadastro:
      | campo | valor            |
      | nome  | José             |
      | email | jose@email.com   |
      | senha | senha         |
    Quando eu enviar a requisição para o endpoint "/api/usuarios" de cadastro de usuários
    Então o status code da resposta deve ser 400
    E o corpo da resposta da api deve retornar a mensagem "Dados inválidos"

  Cenário: Usuário faz login com sucesso
    Dado que eu tenho as credenciais de login:
      | campo | valor          |
      | email | novousuario@gmail.com |
      | senha | senha123       |
    Quando eu enviar a requisição para o endpoint "/auth/login" de autenticação
    Então o status code da resposta deve ser 200
    E a resposta deve respeitar o schema "schemas/login_sucesso_schema.json"
    E o corpo da resposta deve conter o campo "token"


