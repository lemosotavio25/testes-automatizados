-- V4__seed_test_login_user.sql
-- Garante usuário para o cenário de login (bcrypt via pgcrypto)

BEGIN;

-- Habilita pgcrypto (para crypt/gen_salt) se ainda não estiver habilitado
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Cria/atualiza o usuário de teste
INSERT INTO power_usuarios (nome, email, senha, role)
VALUES (
           'Novo Usuário',
           'novousuario@gmail.com',
           crypt('senha123', gen_salt('bf', 10)),  -- bcrypt
           'USER'
       )
    ON CONFLICT (email) DO UPDATE
                               SET nome  = EXCLUDED.nome,
                               senha = EXCLUDED.senha,
                               role  = EXCLUDED.role;

COMMIT;
