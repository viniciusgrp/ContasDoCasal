# Lume 💡

**Controle financeiro moderno, elegante e altamente customizável**

Lume é um aplicativo Android nativo de controle financeiro que oferece **Interface Pessoal** e **Interface Família** (contas da casa, divisão e acerto entre o casal, lembretes), com suporte futuro para leitura automática de notificações bancárias.

---

## 🎯 Visão Geral

- **Package**: `com.viniciusgrp.lume`
- **Linguagem**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Arquitetura**: Local-first (Room) com sincronização Supabase
- **Backend compartilhado**: Mesmo projeto Supabase do app "Tá Feito" (login único)

---

## ✨ Funcionalidades (Fase 1)

### Interface Pessoal
- ✅ Lançamento de despesas e receitas
- ✅ Categorias e subcategorias customizáveis
- ✅ Múltiplas contas e cartões
- ✅ Resumo mensal com saldo, receitas e despesas
- ✅ Cofrinhos para metas de economia
- ✅ Lembretes de pagamentos

### Interface Família
- ✅ Alternância animada entre modo Pessoal ↔ Família
- ✅ Convites por código de 6 caracteres ou deep link (`lume://convite/{codigo}`)
- ✅ Divisão de despesas:
  - 50/50 (igual)
  - Proporcional à renda
  - Percentual customizado
  - Valor fixo
  - 100% de um membro
- ✅ Acerto do casal (cálculo líquido de transferências)

### Customização
- ✅ Temas: Sistema / Claro / Escuro
- ✅ Cores de destaque: Blue, Purple, Green, Orange, Pink, Teal
- ✅ Módulos configuráveis na Home
- ✅ Categorias personalizadas

### Preparação para Fase 2
- ✅ `NotificationListenerService` declarado
- ✅ Interface modular de parsers bancários
- ✅ Helper de verificação de permissões

---

## 🏗️ Arquitetura

### Stack Tecnológica

```
├── UI Layer (Jetpack Compose)
│   ├── Theme (Material 3 customizado)
│   ├── Navigation (Navigation Compose)
│   ├── Screens (LoginScreen, HomeScreen, etc.)
│   └── ViewModels (Hilt)
│
├── Domain Layer
│   ├── Calculator (SettlementCalculator)
│   └── Models
│
├── Data Layer
│   ├── Local (Room Database - local-first)
│   │   ├── Entities
│   │   ├── DAOs
│   │   └── LumeDatabase
│   │
│   └── Remote (Supabase-kt)
│       ├── Auth (e-mail e senha)
│       ├── Postgrest (sincronização)
│       └── Realtime (atualizações em tempo real)
│
└── DI (Hilt)
    ├── DatabaseModule
    └── SupabaseModule
```

### Padrões Utilizados
- **Local-first**: Todas as operações passam pelo Room primeiro
- **Repository Pattern**: Camada de abstração sobre fontes de dados
- **MVVM**: ViewModels com StateFlow para UI reativa
- **Dependency Injection**: Hilt para inversão de controle

---

## 🗄️ Schema do Supabase

### Prefixo `lume_`
Todas as tabelas usam o prefixo `lume_` para coexistir com outros apps no mesmo projeto Supabase:

- `lume_profiles` - Perfis de usuário
- `lume_user_preferences` - Preferências e customização
- `lume_households` - Grupos familiares
- `lume_household_members` - Membros dos grupos
- `lume_household_invites` - Convites para grupos
- `lume_accounts_cards` - Contas bancárias e cartões
- `lume_categories` - Categorias hierárquicas
- `lume_transactions` - Transações financeiras
- `lume_transaction_splits` - Divisões de despesas
- `lume_settlements` - Acertos entre o casal
- `lume_piggy_banks` - Cofrinhos
- `lume_reminders` - Lembretes

### RLS (Row Level Security)
Todas as tabelas têm RLS habilitado usando boas práticas atuais:
- Políticas com `TO authenticated`
- Uso de `(SELECT auth.uid())` para identificação
- Políticas separadas para `INSERT`, `SELECT`, `UPDATE`, `DELETE`
- `USING` e `WITH CHECK` em `UPDATE` para segurança rigorosa

### Perfil sob demanda
O Lume não cria trigger em `auth.users`. A migration não é dona dessa tabela, e usuários que já existem no Tá Feito não passariam por um `INSERT`. Depois do login, o cliente autenticado deve chamar a RPC `lume_ensure_profile()`, que garante `lume_profiles` e `lume_user_preferences` para `auth.uid()` com `ON CONFLICT DO NOTHING`.

---

## 🚀 Configuração do Ambiente

### Pré-requisitos
- Android Studio Hedgehog (2023.1.1) ou superior
- JDK 17
- Android SDK API 34
- Conta Supabase (compartilhada com o Tá Feito)

### 1. Clone o Repositório

```bash
git clone https://github.com/viniciusgrp/ContasDoCasal.git
cd ContasDoCasal
```

### 2. Configure o Supabase

#### 2.1. Crie o arquivo `local.properties`

```bash
cp local.properties.example local.properties
```

#### 2.2. Preencha as credenciais

Edite `local.properties` e adicione suas credenciais:

```properties
supabase.url=https://icfiececcfqkvmdntfop.supabase.co
supabase.publishable_key=SUA_CHAVE_PUBLICA_AQUI
```

**Como obter a chave:**
1. Acesse https://supabase.com/dashboard/project/icfiececcfqkvmdntfop
2. Vá em **Settings > API**
3. Copie a **anon public** key (começa com `eyJ...`)
4. Cole no `local.properties`

#### 2.3. Execute a migration SQL

No Supabase Dashboard:
1. Vá em **SQL Editor**
2. Clique em **New query**
3. Copie todo o conteúdo de `supabase/migrations/0001_lume_initial_schema.sql`
4. Cole e execute (Run)

✅ Todas as tabelas `lume_*`, RLS e trigger serão criadas.

### 3. Abra no Android Studio

1. Abra o Android Studio
2. **File > Open**
3. Selecione a pasta `ContasDoCasal`
4. Aguarde o Gradle Sync completar

### 4. Execute o App

- **Emulador**: API 26+ (Android 8.0+)
- **Dispositivo físico**: API 26+ com depuração USB habilitada

Clique em **Run** (▶️) ou `Shift+F10`

---

## 🧪 Testes

### Executar Testes Unitários

```bash
./gradlew test
```

### Testes Implementados

✅ **SettlementCalculatorTest**
- Cálculo de acerto do casal (quem paga, quem recebe, quanto)
- Regras de divisão (50/50, proporcional, percentual, valor fixo, 100%)

✅ **UserPreferencesTest**
- Parsing de módulos visíveis
- Atualização de preferências

### Cobertura
- Motor de cálculo financeiro: 100%
- Regras de divisão: 100%
- Modelos de domínio: Parcial (expandir na Fase 2)

---

## 📱 Deep Links

O Lume suporta deep links para convites de grupo familiar:

```
lume://convite/{codigo}
```

### Como funciona
1. Usuário no grupo gera código de convite
2. Código pode ser:
   - Copiado (6 caracteres alfanuméricos)
   - Compartilhado como link `lume://convite/{codigo}`
3. Destinatário clica no link
4. App abre automaticamente na tela de convite
5. Convite é aceito com um toque

### Intent Filter
Declarado em `AndroidManifest.xml` com `autoVerify="true"` para abertura automática.

---

## 🎨 Customização

### Temas Disponíveis
- **Sistema** (padrão)
- **Claro**
- **Escuro**

### Cores de Destaque
- **Blue** (padrão) - `#6366F1`
- **Purple** - `#9333EA`
- **Green** - `#10B981`
- **Orange** - `#F59E0B`
- **Pink** - `#EC4899`
- **Teal** - `#06B6D4`

### Módulos Configuráveis na Home
- Resumo
- Acerto do Casal
- Cartões
- Cofrinhos
- Lembretes
- Captura de Notificações (Fase 2)

---

## 🔐 Segurança

### Autenticação
- **Login único** com Tá Feito (mesma tabela `auth.users`)
- **E-mail e senha** via Supabase Auth
- **Sessão persistida** automaticamente
- **Auto-refresh** de token

### Dados Sensíveis
- ❌ **NUNCA** commite `local.properties`
- ✅ Arquivo está no `.gitignore`
- ✅ `local.properties.example` commitado (sem chaves)
- ✅ BuildConfig para acesso seguro às chaves

### RLS (Row Level Security)
- Todas as queries passam pelo RLS
- Usuário só acessa seus próprios dados
- Membros de grupo familiar acessam dados compartilhados
- Convites validados com token único e expiração

---

## 🛠️ Build e Release

### Debug Build

```bash
./gradlew assembleDebug
```

APK gerado em: `app/build/outputs/apk/debug/app-debug.apk`

### Release Build

```bash
./gradlew assembleRelease
```

APK gerado em: `app/build/outputs/apk/release/app-release.apk`

**Nota**: Configure assinatura em `app/build.gradle.kts` antes do release.

---

## 🚧 Roadmap

### ✅ Fase 1 (Concluída)
- Estrutura completa do projeto Android
- Schema SQL com RLS rigoroso
- Login único com Tá Feito
- Interface Pessoal e Família
- Customização avançada
- Acerto do casal
- Testes unitários
- Documentação

### 🔮 Fase 2 (Futuro)
- Leitura automática de notificações bancárias
- Parsers modulares para múltiplos bancos
- Sugestão inteligente de lançamentos
- Categorização automática
- Relatórios e gráficos
- Exportação de dados

---

## 🤝 Projeto Supabase Compartilhado

### Projeto: Tá Feito + Lume
- **Project ref**: `icfiececcfqkvmdntfop`
- **Região**: `sa-east-1` (São Paulo)
- **URL**: `https://icfiececcfqkvmdntfop.supabase.co`

### Separação de Apps
- **Tá Feito**: Tabelas sem prefixo ou com prefixo próprio
- **Lume**: Todas as tabelas com prefixo `lume_`
- **Auth**: Compartilhado (`auth.users` único)

### Perfil do Lume
- **Tá Feito**: pode manter a trigger `on_auth_user_created` em `auth.users`
- **Lume**: RPC `public.lume_ensure_profile()` (sem DDL em `auth.users`)

✅ A migration do Lume aplica sem ser owner de `auth.users`.

---

## 📄 Licença

Este projeto é de uso pessoal.

---

## 👨‍💻 Desenvolvedor

**Vinícius Pereira**

---

## 📞 Suporte

Para dúvidas ou problemas:
1. Verifique se as credenciais do Supabase estão corretas
2. Confirme que a migration SQL foi executada
3. Revise os logs do Android Studio
4. Teste em modo offline (app funciona localmente sem Supabase)

---

**Feito com ❤️ usando Kotlin, Jetpack Compose e Material 3**
