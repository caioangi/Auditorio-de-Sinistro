# Sistema de Auditoria de Sinistros

Sistema completo de auditoria de sinistros voltado para seguradoras, desenvolvido com Spring Boot 3 e Java 21. O sistema permite o registro, análise automática e acompanhamento de sinistros de forma digital e centralizada, aplicando regras de negócio para detectar fraudes, inconsistências e duplicidades.

## 🚀 Funcionalidades Principais

### Autenticação e Autorização
- Login com JWT (JSON Web Token)
- Controle de acesso por perfil:
  - **ADMIN**: Acesso total ao sistema
  - **BASIC**: Cadastro e leitura de sinistros

### Gestão de Sinistros
- Registro de novos sinistros com validação automática
- Classificação automática baseada em regras de negócio:
  - **Seguro**: Sinistros de baixo risco
  - **Atenção**: Sinistros que requerem análise cuidadosa
  - **Risco**: Sinistros suspeitos ou de alto valor
- Análise manual com aprovação/reprovação
- Histórico completo de ações e comentários

### Regras de Negócio Automatizadas
- **Vigência da Apólice**: Verifica se a apólice estava ativa na data do sinistro
- **Duplicidade**: Detecta possíveis sinistros duplicados
- **Valor Elevado**: Identifica sinistros com valores suspeitos
- **Limite de Cobertura**: Valida se o valor está dentro dos limites da apólice
- **Critérios por Plano**: Aplica regras específicas baseadas no tipo de plano

### Relatórios e Dashboard
- Dashboard executivo com métricas e indicadores
- Relatórios em Excel com dados detalhados
- Métricas financeiras e de performance
- Indicadores de fraude e economia gerada

## 🛠️ Stack Tecnológica

- **Java 21**
- **Spring Boot 3.2.0**
- **Spring Security** com JWT
- **Spring Data JPA** com Hibernate
- **H2 Database** (em memória para desenvolvimento)
- **Maven** para gerenciamento de dependências
- **Swagger/OpenAPI** para documentação da API
- **Apache POI** para geração de relatórios Excel
- **JUnit 5** e **Mockito** para testes

## 📋 Pré-requisitos

- Java 21 ou superior
- Maven 3.6 ou superior
- IDE de sua preferência (IntelliJ IDEA, Eclipse, VS Code)

## 🔧 Instalação e Execução

### 1. Clone o repositório
```bash
git clone <url-do-repositorio>
cd auditoria-sinistros
```

### 2. Execute o projeto
```bash
mvn spring-boot:run
```

### 3. Acesse a aplicação
- **API**: http://localhost:8080/api
- **Swagger UI**: http://localhost:8080/api/swagger-ui.html
- **H2 Console**: http://localhost:8080/api/h2-console
  - JDBC URL: `jdbc:h2:mem:auditoria_db`
  - Username: `sa`
  - Password: `password`

## 👥 Usuários de Teste

O sistema é inicializado com os seguintes usuários para teste:

| Username | Password | Perfil | Nome |
|----------|----------|--------|------|
| admin | admin123 | ADMIN | Administrador |
| joao.silva | 123456 | BASIC | João Silva |
| maria.santos | 123456 | BASIC | Maria Santos |

## 📚 Documentação da API

### Autenticação

#### POST /api/auth/login
Realiza login e retorna token JWT.

**Request:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "admin",
  "nome": "Administrador",
  "email": "admin@seguradora.com",
  "perfil": "ADMIN"
}
```

### Sinistros

#### POST /api/sinistros
Registra um novo sinistro.

**Headers:**
```
Authorization: Bearer <token>
```

**Request:**
```json
{
  "numeroApolice": "AP001234",
  "dataSinistro": "2024-01-15",
  "localSinistro": "Rua das Flores, 123 - São Paulo/SP",
  "descricao": "Colisão traseira em semáforo",
  "valorEstimado": 8500.00,
  "documentosAnexos": "foto1.jpg, laudo.pdf"
}
```

#### GET /api/sinistros/pendentes
Lista sinistros pendentes ordenados por prioridade.

#### PATCH /api/sinistros/{id}/analisar
Aprova ou reprova um sinistro.

**Request:**
```json
{
  "status": "APROVADO",
  "valorAprovado": 7500.00,
  "observacoes": "Sinistro aprovado após análise da documentação"
}
```

### Relatórios

#### GET /api/relatorios/dashboard
Retorna dados do dashboard (apenas ADMIN).

#### GET /api/relatorios/sinistros/excel
Gera relatório de sinistros em Excel.

**Parâmetros:**
- `dataInicio`: Data de início (formato: yyyy-MM-dd)
- `dataFim`: Data de fim (formato: yyyy-MM-dd)

## 🏗️ Arquitetura do Projeto

```
src/main/java/com/seguradora/auditoria/
├── config/                 # Configurações (Security, Swagger, CORS)
├── controller/             # Controllers REST
├── dto/                    # Data Transfer Objects
├── entity/                 # Entidades JPA
├── exception/              # Tratamento de exceções
├── repository/             # Repositories JPA
├── rules/                  # Regras de negócio
├── service/                # Serviços de negócio
└── AuditoriaSinistrosApplication.java
```

### Entidades Principais

- **Usuario**: Informações de login e perfil de acesso
- **Apolice**: Dados do contrato de seguro
- **Sinistro**: Evento reportado com classificação automática
- **HistoricoSinistro**: Registro de ações durante a análise

## 🧪 Testes

Execute os testes com:
```bash
mvn test
```

O projeto inclui:
- Testes unitários para services e regras de negócio
- Testes de integração para controllers
- Cobertura de cenários de sucesso e erro

## 📊 Regras de Negócio

### Sistema de Pontuação
Cada regra atribui uma pontuação de risco ao sinistro:
- **0-29 pontos**: Classificação SEGURO
- **30-79 pontos**: Classificação ATENÇÃO
- **80+ pontos**: Classificação RISCO

### Regras Implementadas

1. **Vigência da Apólice** (Prioridade: 100)
   - Verifica se a apólice estava ativa na data do sinistro
   - Pontuação: 85-100 pontos para violações

2. **Duplicidade** (Prioridade: 90)
   - Detecta sinistros duplicados por documento e data
   - Pontuação: 20-80 pontos baseado na frequência

3. **Limite de Cobertura** (Prioridade: 95)
   - Valida se o valor está dentro dos limites
   - Pontuação: 25-85 pontos para violações

4. **Valor Elevado** (Prioridade: 70)
   - Identifica valores suspeitos
   - Pontuação: 30-70 pontos baseado no valor

5. **Critérios por Plano** (Prioridade: 60)
   - Aplica regras específicas por tipo de plano
   - Pontuação: 25-40 pontos baseado no plano

## 🔒 Segurança

- Autenticação JWT com expiração configurável
- Autorização baseada em roles (ADMIN/BASIC)
- Validação de entrada em todos os endpoints
- Tratamento centralizado de exceções
- CORS configurado para desenvolvimento

## 📈 Métricas e Monitoramento

O sistema fornece métricas através do dashboard:
- Total de sinistros por status
- Distribuição por classificação de risco
- Valores aprovados vs estimados
- Tempo médio de análise
- Economia gerada pelo sistema

## 🚀 Deploy e Produção

Para produção, considere:
- Substituir H2 por PostgreSQL/MySQL
- Configurar profiles específicos
- Implementar logging estruturado
- Configurar monitoramento (Actuator)
- Implementar cache (Redis)
- Configurar SSL/TLS

## 🤝 Contribuição

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## 📝 Licença

Este projeto está sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.

## 📞 Suporte

Para suporte e dúvidas:
- Email: dev@seguradora.com
- Documentação: http://localhost:8080/api/swagger-ui.html
- Issues: Use o sistema de issues do repositório