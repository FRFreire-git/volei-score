# 🏐 Vôlei Score

Um aplicativo Android completo em Kotlin para gerenciar placares de partidas de vôlei, seguindo boas práticas do desenvolvimento Android com AndroidX, ViewBinding, MVVM e Material Design 3.

## 📋 Funcionalidades

### CRUD de Equipes
- ✅ Cadastrar, editar, listar e excluir equipes
- ✅ Cada equipe possui: ID, nome e lista opcional de jogadores
- ✅ Busca por nome de equipe
- ✅ Validação para nomes duplicados

### CRUD de Sets e Pontos
- ✅ Cada partida contém vários sets (melhor de 5)
- ✅ Cada set possui: pontuação equipe A, pontuação equipe B, vencedor
- ✅ Incrementar/decrementar pontos em tempo real
- ✅ Encerramento automático do set quando uma equipe atinge 25 pontos com diferença ≥ 2

### Controle de Partida
- ✅ Tela principal mostra as duas equipes e placar do set atual
- ✅ Botões +1/-1 ponto para cada equipe
- ✅ Após 3 sets vencidos, exibe o vencedor da partida
- ✅ Salva histórico de sets e partidas finalizadas

### Histórico
- ✅ Lista partidas em andamento e finalizadas
- ✅ Detalhes de cada partida com sets
- ✅ Possibilidade de continuar partidas em andamento
- ✅ Exclusão de partidas do histórico

## 💾 Persistência de Dados

Todos os dados são armazenados em arquivos de texto locais:

### Arquivos de Dados
- `equipes.txt` - Dados das equipes
- `partidas.txt` - Dados das partidas  
- `sets.txt` - Dados dos sets

### Formato dos Arquivos

#### equipes.txt
```
id|nome|jogador1,jogador2,jogador3
1|Seleção Brasileira|Giba,Serginho,Ricardo
```

#### partidas.txt
```
idPartida|idEquipeA|idEquipeB|data|setsVencidosA|setsVencidosB
1|1|2|2024-03-15 14:30:00|3|1
2|2|1|2024-03-16 16:00:00|2|3
```

#### sets.txt
```
idSet|idPartida|pontuacaoA|pontuacaoB|vencedor
1|1|25|23|1
2|1|22|25|2
3|1|25|20|1
4|1|25|18|1
```

## 🏗️ Arquitetura e Estrutura

### Tecnologias Utilizadas
- **Linguagem**: Kotlin
- **Arquitetura**: MVVM (Model-View-ViewModel)
- **UI**: XML + ViewBinding
- **Persistência**: Arquivos de texto com File I/O nativo
- **Navegação**: Navigation Component
- **Design**: Material Design 3

### Estrutura de Pastas
```
com.example.voleiscore/
├── data/
│   ├── model/          # Modelos de dados (Equipe, Partida, Set)
│   ├── repository/     # Repositórios para acesso aos dados
│   └── storage/        # Classes para ler e gravar arquivos .txt
├── ui/
│   ├── equipe/         # Fragments e adapters de equipes
│   ├── partida/        # Fragments de partida e seleção
│   └── historico/      # Fragments de histórico
└── viewmodel/          # ViewModels para cada funcionalidade
```

## 🧩 Telas e Layouts

### Telas Principais
1. **ListaEquipesFragment** - Lista de equipes com busca e CRUD
2. **AddEditEquipeFragment** - Adicionar/editar equipes e jogadores
3. **SelecionarEquipesFragment** - Seleção de equipes para nova partida
4. **PartidaFragment** - Placar em tempo real com controles
5. **HistoricoFragment** - Histórico com abas (em andamento/finalizadas)

### Características da UI
- ✅ Todos os layouts usam ConstraintLayout
- ✅ Componentes Material Design 3 (MaterialButton, CardView, MaterialToolbar)
- ✅ Navigation Component com BottomNavigationView
- ✅ ViewBinding para acesso type-safe às views
- ✅ Estados de loading, empty state e error handling
- ✅ Temas Material Design 3 personalizados

## 🚀 Como Rodar o App

### Pré-requisitos
- Android Studio Arctic Fox ou superior
- SDK Android API 24+ (Android 7.0)
- Kotlin 1.9.20+
- Gradle 8.4+

### Passos para Executar
1. Clone ou baixe o projeto
2. Abra o Android Studio
3. Selecione "Open an existing Android Studio project"
4. Navegue até a pasta do projeto e selecione
5. Aguarde o Android Studio fazer o sync do Gradle
6. Execute o app no emulador ou dispositivo físico

### Como Usar o App
1. **Cadastrar Equipes**: Na aba "Equipes", toque no botão "+" para adicionar equipes
2. **Iniciar Partida**: Na aba "Partida", toque em "Iniciar Nova Partida" e selecione duas equipes
3. **Controlar Placar**: Use os botões "+1" e "-1" para ajustar a pontuação em tempo real
4. **Acompanhar Sets**: O app automaticamente finaliza sets e cria novos quando necessário
5. **Ver Histórico**: Na aba "Histórico", veja partidas finalizadas e continue partidas em andamento

### Estrutura do Gradle
```kotlin
// app/build.gradle.kts
dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.10.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    
    // ViewModel and LiveData
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    
    // Navigation Component
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.5")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.5")
    
    // Fragment KTX
    implementation("androidx.fragment:fragment-ktx:1.6.2")
}
```

## 🧪 Funcionalidades Implementadas

### Validações
- ✅ Impede nomes de equipes vazios
- ✅ Impede equipes com nomes duplicados
- ✅ Não permite selecionar a mesma equipe duas vezes
- ✅ Validação de pontuação mínima (não permite pontos negativos)
- ✅ Validação de regras do vôlei (25 pontos, diferença de 2)

### Mensagens e Feedback
- ✅ Toast messages para ações de salvar/excluir
- ✅ Confirmação de exclusão com AlertDialog
- ✅ Estados de carregamento com ProgressBar
- ✅ Mensagens de erro e sucesso

### Utilitários e Helpers
- ✅ Classes utilitárias para validação
- ✅ Formatação de datas consistente
- ✅ Constantes centralizadas
- ✅ Extensões Kotlin úteis

### Testes
- ✅ Testes unitários para modelos
- ✅ Testes de validação
- ✅ Testes de serialização/deserialização
- ✅ Cobertura das regras de negócio

### Comentários e Documentação
- ✅ Comentários explicativos em cada classe
- ✅ KDoc para métodos públicos
- ✅ README.md detalhado
- ✅ Estrutura clara e organizada

## 🎯 Objetivo Alcançado

✅ **Projeto Android completo em Kotlin**  
✅ **CRUD completo de equipes, sets e pontos**  
✅ **Interface Material Design moderna e responsiva**  
✅ **Persistência simples via arquivos de texto**  
✅ **Navegação fluida entre telas**  
✅ **Gerenciamento de estado com MVVM**  
✅ **Boas práticas de desenvolvimento Android**

## 📱 Screenshots

O app possui uma interface moderna com:
- Tela de splash com logo do vôlei 🏐
- Navigation bottom com 3 seções principais
- Cards Material Design para equipes e partidas  
- Botões circulares para pontuação (+1/-1)
- Tabs para histórico (em andamento/finalizadas)
- Formulários intuitivos para cadastro

## 📄 Licença

Este projeto foi desenvolvido como exemplo de aplicativo Android seguindo boas práticas de desenvolvimento móvel.

---

**Vôlei Score** - Seu companheiro para gerenciar placares de vôlei! 🏐🏆
