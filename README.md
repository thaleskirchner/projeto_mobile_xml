# Minha Estante 📚

Aplicativo Android para organizar leituras pessoais. Na estante você acompanha o que quer ler,
o que está lendo e o que já leu, avalia cada livro e busca novos títulos na
[Open Library](https://openlibrary.org) para adicionar à sua lista.

> **Entrega final:** toda a interface em **Jetpack Compose** (nenhum layout XML), uma única
> `Activity`, navegação com **Navigation 3**, `ViewModel` + `StateFlow`, coroutines,
> requisições HTTP e persistência local com **kotlinx.serialization**.
> A entrega parcial (Views/XML) continua disponível na tag
> [`entrega-parcial`](https://github.com/thaleskirchner/projeto_mobile_xml/tree/entrega-parcial).

## Objetivo

Ajudar leitores a organizar a própria lista de leitura: saber o que querem ler, o que estão
lendo e o que já leram, e descobrir novos livros sem sair do app.

## Funcionalidades e telas

1. **Estante:** lista os livros salvos em uma `LazyColumn`, com capa, autor, ano, páginas,
   status e nota. Os filtros ficam em uma `LazyRow` com a contagem de cada status. Há estados
   de carregamento, erro (com "Tentar novamente"), estante vazia e filtro sem livros.
2. **Detalhes do livro:** mostra todas as informações do livro. Campos ausentes aparecem
   como "Não informado". Permite mudar o status, dar nota de 1 a 5 (tocar na mesma estrela
   apaga a nota) e remover o livro, com confirmação. Toda alteração é salva no aparelho.
3. **Busca:** consulta a API da Open Library. Mostra um estado inicial com instruções e
   depois carregamento, erro (sem internet ou falha do servidor, com "Tentar novamente"),
   nenhum resultado ou a lista de resultados. Livros que já estão na estante aparecem marcados,
   e o botão **+** adiciona direto.
4. **Livro encontrado:** detalhes de um resultado da busca. A sinopse e os assuntos são
   carregados de outra rota da API, com estados próprios de carregamento e erro. O botão
   "Adicionar à estante" salva o livro, e "Já está na estante · Abrir" leva aos detalhes.

Na primeira execução, a estante já vem com 8 livros de exemplo e suas capas, que ficam no
próprio projeto. Assim o app funciona mesmo sem internet. Só a busca precisa de conexão.

## Como rodar o projeto

### Pré-requisitos

- **Android Studio Otter 3 Feature Drop (2025.2.3) ou mais recente.** O projeto usa o
  Android Gradle Plugin 9.0.1, compatível do Otter 3 Feature Drop até o Quail 4 (2026.1.4).
- **Android SDK Platform 36.** Se estiver faltando, o Android Studio oferece a instalação
  durante a sincronização.
- Emulador ou aparelho com **Android 8.0 (API 26) ou superior**, **com acesso à internet**
  para usar a busca. A estante funciona offline.
- JDK: o JDK que já vem com o Android Studio (JBR) é suficiente. Não há configuração extra.

### Passo a passo (Android Studio)

1. Clone o repositório:
   ```bash
   git clone https://github.com/thaleskirchner/projeto_mobile_xml.git
   ```
2. No Android Studio, use **File › Open** e selecione a pasta do projeto.
3. Aguarde o **Gradle Sync** terminar. As dependências são baixadas automaticamente.
4. Escolha a configuração **app** e um emulador ou aparelho, depois clique em **Run ▶**.

### Pela linha de comando

```bash
./gradlew assembleDebug
```

```bash
./gradlew testDebugUnitTest
```

```bash
./gradlew installDebug
```

- `assembleDebug` gera o APK em `app/build/outputs/apk/debug/app-debug.apk`.
- `testDebugUnitTest` executa os 31 testes unitários.
- `installDebug` instala o app no emulador ou aparelho conectado.

No Windows, use `gradlew.bat` no lugar de `./gradlew`. Na linha de comando, o Gradle
precisa de um JDK 17 ou superior (por exemplo, o JBR do Android Studio em `JAVA_HOME`).

### Segredos e dados sensíveis

- O projeto **não usa chaves de API, senhas nem credenciais**. A API da Open Library é
  pública, então **nenhum arquivo de configuração local precisa ser enviado** e nada precisa
  ser configurado para compilar.
- Mesmo assim, o `.gitignore` já ignora `secrets.properties`, `.env`, keystores e o
  `local.properties`, que guarda o caminho do SDK de cada máquina.
- **Nada é registrado no Logcat pelo app.** Não há `Log.*`, `println` nem
  `HttpLoggingInterceptor`. O cliente HTTP envia só um `User-Agent` genérico
  (`MinhaEstante/2.0 (Android)`), sem dados do usuário.

## Requisitos da avaliação final

| Item | Onde está |
|---|---|
| Três ou mais telas em Compose, sem layouts XML | Quatro telas: `ShelfScreen`, `BookDetailScreen`, `SearchScreen` e `SearchResultScreen`. Não existe pasta `res/layout`; os únicos XML são recursos (textos, tema da janela, ícone). |
| `LazyColumn` / `LazyRow` | `LazyColumn` na estante e nos resultados da busca; `LazyRow` nos filtros e nos gêneros/assuntos. Itens com `key` estável e `animateItem()`. |
| `ViewModel` para estado e ações | Um `ViewModel` por tela (`ShelfViewModel`, `BookDetailViewModel`, `SearchViewModel`, `SearchResultViewModel`). Expõem `StateFlow` lido com `collectAsStateWithLifecycle()` e recebem as ações do usuário (filtrar, buscar, avaliar, adicionar, remover). |
| Operação assíncrona com coroutines | Busca e detalhes da obra pela Open Library (funções `suspend` do Retrofit em `viewModelScope`). Leitura e gravação da estante em JSON com `withContext(Dispatchers.IO)`, protegidas por `Mutex`. Uma nova busca cancela a anterior (`Job.cancel()`). |
| Feedback para cada estado | `sealed interface` por operação: `ShelfUiState` (Loading, Error, Empty, Success), `SearchResultsState` (Idle, Loading, Error, Empty, Success), `WorkDetailsState` (Loading, Error, Success) e `BookDetailUiState` (Loading, Error, NotFound, Removed, Success). Falhas ao salvar e livros adicionados aparecem em `Snackbar`. |
| Navigation 3 em uma única `Activity` | `MainActivity` é a única `Activity`. `MinhaEstanteNavDisplay` usa `rememberNavBackStack`, `NavDisplay` e `entryProvider`, com os decoradores de estado salvo e de `ViewModelStore` por tela. |
| Valores opcionais (`String?`, `Int?`) | `Book`, `SearchResult` e os DTOs têm campos anuláveis tratados com `?.`, `?:`, `let`, `takeIf`, `orEmpty()` e `mapNotNull`. Exemplos: "Autor desconhecido", "Não informado", "Sinopse não disponível", nota `Int?` que pode ser apagada, resultados sem chave ou título descartados. |
| `kotlinx.serialization` | Desserialização das respostas da API (`SearchResponseDto`, `WorkDto` com `@SerialName`). Um `JsonTransformingSerializer` próprio lê a descrição, que vem como texto ou como objeto. A estante é salva e lida como JSON (`ShelfFile`), e as rotas do Navigation 3 são `@Serializable`. |
| Dados sensíveis fora do Git e do Logcat | Ver a seção [Segredos e dados sensíveis](#segredos-e-dados-sensíveis). |

## Arquitetura

```
UI (Compose)  →  ViewModel (StateFlow)  →  BookRepository  →  ShelfStorage (JSON no aparelho)
                                                         ↘  OpenLibraryApi (Retrofit + kotlinx.serialization)
```

- **Fonte única dos dados:** o `BookRepository` guarda a estante em um
  `StateFlow<List<Book>?>` (`null` = ainda não carregada). Todas as telas observam o mesmo
  fluxo, então uma alteração em uma tela aparece nas outras automaticamente.
- **Persistência:** cada alteração grava primeiro o arquivo `estante.json` (com `AtomicFile`,
  para não corromper o arquivo se o app fechar no meio) e só depois atualiza o estado. Se a
  gravação falhar, o estado anterior continua e a tela mostra uma mensagem.
- **Injeção de dependências manual:** `AppContainer` cria o `Json`, o `OkHttpClient`, o
  Retrofit e o repositório, uma única vez, na `MinhaEstanteApplication`. O mesmo `OkHttpClient`
  é usado pelo Coil para carregar as capas.
- **ViewModel por tela da navegação:** com `rememberViewModelStoreNavEntryDecorator`, cada
  entrada da pilha tem seu próprio `ViewModelStore`. O `ViewModel` sobrevive à rotação e é
  descartado quando a tela sai da pilha.
- **Erros:** `runCatchingCancellable` captura as falhas sem engolir o
  `CancellationException` das coroutines. `toNetworkMessageRes()` converte a exceção
  (`IOException`, `HttpException`, `SerializationException`) em uma mensagem amigável.

### Estrutura do código

```
app/src/main/java/com/thales/minhaestante/
├── MainActivity.kt                 # única Activity: enableEdgeToEdge + setContent
├── MinhaEstanteApplication.kt      # cria o AppContainer e configura o Coil
├── AppContainer.kt                 # injeção de dependências manual
├── data/
│   ├── AppJson.kt                  # configuração do kotlinx.serialization
│   ├── BookRepository.kt           # estante (StateFlow + Mutex) e chamadas à API
│   ├── model/                      # Book, ReadingStatus, SearchResult, WorkDetails
│   ├── local/                      # ShelfStorage, JsonFileShelfStorage, SeedBooks
│   └── remote/                     # OpenLibraryApi, DTOs, serializer da descrição, mapeadores
└── ui/
    ├── navigation/                 # rotas @Serializable e NavDisplay
    ├── shelf/                      # tela 1: estante
    ├── detail/                     # tela 2: detalhes do livro
    ├── search/                     # tela 3: busca
    ├── result/                     # tela 4: livro encontrado
    ├── components/                 # capa, estados (carregando/mensagem), estrelas, ícones
    ├── common/                     # tratamento de erros e mensagens de Snackbar
    └── theme/                      # cores Material 3 claro/escuro

app/src/test/java/com/thales/minhaestante/
├── data/                           # repositório, serialização e modelos
├── ui/ViewModelTest.kt             # estados de cada ViewModel
└── testing/Fakes.kt                # armazenamento e API falsos, MainDispatcherRule
```

## Bibliotecas

| Biblioteca | Para que é usada |
|---|---|
| **Jetpack Compose** (BOM 2026.06.01) + **Material 3** | Toda a interface, tema claro/escuro, `Scaffold`, `TopAppBar`, `FilterChip`, `SegmentedButton`, `Snackbar`, `AlertDialog`. |
| **Material Icons Core** | Ícones padrão (voltar, busca, estrela, lixeira). Ícones extras (livro, estrela vazia, nuvem cortada) são `ImageVector` criados em Kotlin. |
| **Activity Compose** | `ComponentActivity`, `setContent` e `enableEdgeToEdge()`. |
| **Navigation 3** (1.2.2) | Pilha de navegação (`rememberNavBackStack`) e exibição das telas (`NavDisplay`). |
| **Lifecycle** (2.10.0) | `ViewModel`, `viewModelScope`, `collectAsStateWithLifecycle` e `ViewModel` por entrada da navegação. |
| **Kotlin Coroutines** | Operações assíncronas, `StateFlow`, `combine`, `Mutex`. |
| **kotlinx.serialization** | JSON da API, da estante salva e das rotas de navegação. |
| **Retrofit** + **converter-kotlinx-serialization** (OkHttp) | Cliente HTTP da Open Library com funções `suspend`. |
| **Coil 3** | Carregamento das capas da internet (`AsyncImage`). |
| **JUnit 4** + **kotlinx-coroutines-test** (só testes) | Testes do repositório, da serialização e dos `ViewModel`s. |

Ferramentas de build: Android Gradle Plugin 9.0.1, que já compila Kotlin 2.2.10 sem o plugin
`kotlin-android`, os plugins do compilador Compose e do kotlinx.serialization, e Gradle 9.1
via *wrapper*. As versões estão em `gradle/libs.versions.toml`. Elas foram escolhidas para
funcionar com `compileSdk` 36 e AGP 9.0.1: as versões mais novas do Compose e do Lifecycle
exigem SDK 37 e AGP 9.1.

## Decisões técnicas

- **Rotas com dados mínimos:** `BookDetailRoute` leva só o id, e a tela busca o livro no
  repositório. Assim ela sempre mostra a versão atual. `SearchResultRoute` leva o
  `SearchResult` inteiro, porque esses dados não ficam salvos em nenhum lugar. Como as rotas
  são `@Serializable`, a pilha é restaurada mesmo se o sistema encerrar o processo.
- **Livros iniciais com o id da Open Library:** os 8 livros de exemplo usam o id real da obra,
  então aparecem como "Já está na estante" quando surgem na busca.
- **Capas:** as capas dos livros de exemplo ficam em `res/drawable-nodpi` e são referenciadas por
  uma chave de texto (`localCover`), não pelo id `R.drawable`, que pode mudar entre
  compilações e quebraria o JSON salvo. Livros da busca usam a URL da capa (`coverUrl`). Sem
  capa, aparece um fundo colorido com o ícone de livro.
- **Busca ao confirmar:** a requisição só acontece quando o usuário confirma no teclado, para
  não sobrecarregar a API pública a cada letra digitada.
- **Texto da busca no `ViewModel`:** o campo usa `mutableStateOf` no `ViewModel` (atualização
  síncrona), como recomendado para `TextField`, e o texto sobrevive à navegação e à rotação.
- **Proteção contra toque duplo:** uma rota só é empilhada se não for igual à que já está no topo.
- **Acessibilidade:** títulos marcados como *heading*, mensagens de estado como *live
  region*, descrições faladas para capas, notas e botões de ícone, e alvos de toque de 48dp.

## Testes

31 testes unitários (`./gradlew testDebugUnitTest`), sem emulador:

- `BookRepositoryTest`: primeira carga com os livros iniciais, leitura do que foi salvo,
  alterações imutáveis (`copy`), duplicados, falha ao salvar e filtragem dos resultados.
- `SerializationTest`: ida e volta da estante em JSON, campos ausentes, chaves desconhecidas,
  arquivo corrompido e as duas formas da descrição da Open Library.
- `ViewModelTest`: todos os estados de cada `ViewModel`, incluindo erro sem internet, erro
  do servidor, lista vazia e recuperação com "Tentar novamente".
- `ModelTest`: validações do modelo e conversão de resultado da busca em livro.

## Créditos

Dados e capas dos resultados da busca vêm da [Open Library](https://openlibrary.org/developers/api).
As capas dos livros de exemplo foram obtidas do
[Open Library Covers](https://openlibrary.org/dev/docs/api/covers), correspondem às edições
brasileiras listadas e são usadas apenas para fins educacionais. Os direitos das capas
pertencem às respectivas editoras.
