# PreviAlmox

Sistema web de controle de almoxarifado em Java 21, Spring Boot e PostgreSQL.

## Desenvolvimento

Requisitos: JDK 21 e Maven 3.9+.

```bash
mvn spring-boot:run
```

O perfil padrão usa H2 local. O primeiro acesso de desenvolvimento é `admin` / `Admin@123456` e exige troca imediata.

## Testes e build

```bash
mvn clean verify
```

## Produção com Docker Compose

1. Copie `.env.example` para `.env` e substitua ambos os valores por segredos fortes e distintos.
2. Mantenha o arquivo `.env` fora do controle de versão e restrito ao usuário do serviço.
3. Execute `docker compose up -d --build`.
4. Verifique `http://127.0.0.1:8080/actuator/health`.
5. Publique a aplicação somente atrás de um proxy reverso HTTPS. A porta do PostgreSQL não é exposta.
6. Entre como `admin` usando `INITIAL_ADMIN_PASSWORD`; o sistema exigirá a troca no primeiro acesso.

O perfil `prod` falha ao iniciar se banco ou senha administrativa não forem informados. O schema é versionado pelo Flyway e validado pelo Hibernate.

## Perfis de acesso

- `ROLE_ADMIN`: administração completa, inclusive usuários.
- `ROLE_ALMOXARIFADO`: produtos, fornecedores, setores, movimentações e relatórios.
- `ROLE_SETOR`: acesso autenticado ao painel; não administra estoque nem usuários.

## Operação

- Health checks: `/actuator/health`, `/actuator/health/liveness` e `/actuator/health/readiness`.
- Logs: saída padrão do container; encaminhe-a ao agregador da infraestrutura.
- Backup: execute `pg_dump` diariamente, criptografe, retenha cópias fora do host e teste restauração periodicamente.
- Restore: pare a aplicação, restaure em banco vazio com versão PostgreSQL compatível e só então inicie a aplicação.
- Rollback: restaure a imagem anterior e o backup compatível. Migrations aplicadas nunca devem ser editadas.
- Segredos: use o cofre da plataforma em produção; `.env` é adequado apenas para implantação simples em host controlado.

## Checklist antes da publicação

- DNS e certificado TLS válidos no proxy reverso.
- Segredos exclusivos, fortes e não versionados.
- Backup e restauração testados.
- Alertas para indisponibilidade e uso de disco do PostgreSQL.
- `mvn clean verify` e health check aprovados.
- Revisão dos usuários e perfis cadastrados.
