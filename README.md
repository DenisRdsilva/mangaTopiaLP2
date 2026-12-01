# mangaTopiaLP2

📚 **MangaTopia - Plataforma de Catálogo Digital, Assinaturas e E-commerce de Mangás**
## 👥 Integrantes do Grupo

| Integrante | Matrícula | Módulo Responsável |
|:---|:---|:---|
| **Flávio** | `20250052826` | Usuários, Autenticação e Perfis |
| **Sintia** | `20250052970` | Catálogo Digital de Mangás e Capítulos |
| **Gabriel** | `20250052853` | Assinaturas e Máquina de Estados |
| **Dênis** | `20250052862` | Loja Física, Estoque e Pedidos |
| **Victor** | `20250062410` | Cupons, Banco em Memória, Relatórios e Documentação |

🔗 **Repositório GitHub:** [MangaTopia LP2](https://github.com/DenisRdsilva/mangaTopiaLP2)

---

## 🚀 Instruções para Executar a Aplicação

### Pré-requisitos

- **Java Development Kit (JDK):** Versão `17` ou superior instalada.
- **Terminal / IDE:** VS Code, IntelliJ IDEA, Eclipse ou terminal do sistema operacional.

### Passo a Passo via Terminal

**1. Clone o repositório:**

```bash
git clone https://github.com/DenisRdsilva/mangaTopiaLP2.git
cd mangaTopiaLP2
```

**2. Compile o projeto:**

Windows (PowerShell):

```powershell
javac -encoding UTF-8 -d bin (Get-ChildItem -Recurse -Filter *.java).FullName
```

Linux / macOS:

```bash
javac -encoding UTF-8 -d bin $(find . -name "*.java")
```

**3. Execute a aplicação:**

```bash
java -cp bin Main
```

### 💡 Credenciais Padrão (SeederDados)

Ao iniciar o sistema, o `SeederDados` popula automaticamente o `BancoDadosMemoria` com contas de teste, planos de assinatura, mangás e volumes físicos em estoque.

| Perfil | E-mail | Senha | Observação |
|:---|:---|:---|:---|
| Administrador | admin@mangatopia.com | admin123 | Acesso total ao CRUD de catálogo e loja |
| Leitor (Mensal) | mariana.mensal@email.com | 123456 | Assinatura ATIVA (Plano Mensal) |
| Leitor (Anual) | pedro.anual@email.com | 123456 | Assinatura ATIVA (Plano Anual / Menor de idade) |
| Leitor (Pendente) | lucas.pendente@email.com | 123456 | Assinatura PENDENTE (Ideal para testar contratação) |

---

## 🏗️ Arquitetura do Projeto

O sistema segue uma **Arquitetura em Camadas modularizada por domínio**, mantendo os dados centralizados em memória (`BancoDadosMemoria`) e inicializados via `SeederDados`.

Essa organização garante o desacoplamento entre interface de terminal (`view`), regras de negócio (`service`), entidades (`models`) e repositórios (`repository`).

### Estrutura de Diretórios

```text
mangaTopiaLP2/
│
├── models/                                     # Entidades de Domínio (POO)
│   ├── assinatura/                             # Assinatura (Máquina de Estados) e PlanoAssinatura
│   ├── catalogo/                               # Manga, Capitulo, ItemCatalogo, CapituloDigital, VolumeFisico
│   ├── enums/                                  # EstadoAssinatura, EstadoPedido, PerfilUsuario, etc.
│   ├── pedido/                                 # Pedido e ItemPedido
│   ├── promocao/                               # CupomDesconto (Polimorfismo), CupomAssinante, CupomFreteGratis
│   └── usuario/                                # Usuario (Abstrata), Leitor, Administrador
│
├── exception/                                  # Exceções Personalizadas (Herdam de MangaTopiaException)
│   ├── MangaTopiaException.java                # Exceção base do sistema
│   ├── assinatura/                             # TransicaoEstadoInvalidaException, AssinaturaInativaException
│   ├── catalogo/                               # MangaNaoEncontradoException, CapituloNaoEncontradoException
│   ├── pedido/                                 # EstoqueInsuficienteException, PedidoNaoEncontradoException
│   └── usuario/                                # CredenciaisInvalidasException, FaixaEtariaIncompativelException
│
├── repository/                                 # Camada de Acesso a Dados em Memória
│   ├── BancoDadosMemoria.java                  # Container centralizado com listas em memória
│   ├── SeederDados.java                        # Carga inicial automática (Usuários, Planos, Mangás e Volumes)
│   └── dados/                                  # Repositórios por domínio
│       ├── PedidoRepository.java               # Armazenamento e consulta de pedidos
│       ├── UsuarioRepository.java              # Armazenamento e consulta de usuários
│       └── catalogo/
│           └── CatalogoRepository.java         # Repositório unificado (Mangás digitais + Volumes físicos)
│
├── service/                                    # Camada de Regras de Negócio e Orquestração
│   ├── autenticacao/                           # AutenticacaoService (Login, cadastro, sessão e senha)
│   ├── catalogo/                               # CatalogoService (CRUD e filtros de mangás e capítulos)
│   └── LojaVirtualService.java                 # Estoque físico, disponibilidade, carrinho, checkout e rastreio
│
├── view/                                       # Camada de Apresentação (CLI / Menus no Terminal)
│   ├── ViewLogin.java                          # Tela de acesso, cadastro de leitor e alteração de senha
│   ├── admin/                                  # Fluxo do Administrador
│   │   ├── ViewMenuAdmin.java                  # Menu principal administrativo
│   │   └── catalogo/                           # Telas de cadastro, edição, remoção e consulta do catálogo
│   └── leitor/                                 # Fluxo do Leitor
│       ├── ViewMenuLeitor.java                 # Menu principal do leitor com status da assinatura
│       ├── ViewAssinaturaLeitor.java           # Contratação e ativação de planos (Mensal, Trimestral, Anual)
│       └── ViewLojaCarrinho.java               # Vitrine de volumes físicos, carrinho, cupons e pedidos
│
├── Main.java                                   # Ponto de entrada: Instancia dependências -> Seeder -> Login
└── README.md                                   # Documentação oficial do projeto
```

---

## 🧠 Conceitos de POO Aplicados

### Encapsulamento

Todos os atributos das entidades são `private` e acessados ou modificados exclusivamente via métodos de negócio validados e getters/setters controlados.

### Herança Própria

- `Leitor` e `Administrador` herdam de `Usuario`, com atributos específicos como `dataNascimento`, `codigoFuncional` e `nivelPermissao`.
- `VolumeFisico` e `CapituloDigital` herdam de `ItemCatalogo`, compartilhando a obra base `Manga` e o preço base.

### Polimorfismo

**Cálculo de Preço (`ItemCatalogo.calcularPrecoFinal()`):**

- `VolumeFisico` calcula o valor final somando o frete proporcional ao peso (`pesoGramas * 0.02`).
- `CapituloDigital` aplica regras de disponibilidade digital.

**Motor de Descontos (`CupomDesconto`):**

Subclasses aplicam regras distintas de desconto percentual ou abatimento de frete no fechamento do `Pedido`.

### Estado Dinâmico (Máquina de Estados)

- `Assinatura` controla o ciclo de vida entre `PENDENTE`, `ATIVA`, `SUSPENSA`, `EXPIRADA` e `CANCELADA`.
- `Pedido` gerencia o fluxo logístico desde a criação e pagamento até o despacho com código de rastreio, entrega ou cancelamento.

---

## 📋 Regras de Negócio

### ✅ Regras Implementadas no Sistema

- [x] **Unificação de Catálogo e Loja Física:** `CatalogoRepository` centraliza `Manga` e `VolumeFisico`, permitindo verificar em tempo real se um título possui exemplares físicos em estoque (`isMangaDisponivelFisico`).
- [x] **Controle de Acesso por Perfil:** `ViewLogin` identifica automaticamente se o usuário autenticado é `ADMINISTRADOR` ou `LEITOR`, roteando para `ViewMenuAdmin` ou `ViewMenuLeitor`.
- [x] **Contratação e Gestão de Assinaturas:** Leitores sem plano ativo ou com status `PENDENTE` / `SUSPENSA` podem escolher entre os planos Mensal, Trimestral ou Anual e ativá-los em `ViewAssinaturaLeitor`.
- [x] **Baixa Automática de Estoque:** Ao finalizar e pagar um `Pedido` contendo `VolumeFisico`, o método `decrementarEstoque` abate imediatamente as unidades compradas.
- [x] **Trava de Estoque no Carrinho:** `LojaVirtualService` bloqueia a adição de `VolumeFisico` acima do saldo disponível (`EstoqueInsuficienteException`).
- [x] **Reestocagem por Cancelamento:** O cancelamento de um `Pedido` já pago devolve automaticamente os volumes físicos ao estoque via `incrementarEstoque`.
- [x] **Consultas Multicritério no Catálogo:** `CatalogoService` filtra obras por ID, título, gênero, palavras-chave na sinopse e ano de lançamento.

### 🚧 Regras Planejadas (Trabalhos Futuros)

- [ ] **Leitura Online Integrada (Streaming):** Reativação da interface de leitura página a página com registro de progresso e validação dinâmica de assinatura ativa.
- [ ] **Bloqueio Automático por Faixa Etária:** Restrição de compra/acesso a obras com classificação indicativa superior à idade calculada pela `dataNascimento` do `Leitor`.
- [ ] **Persistência em Arquivo / Banco Relacional:** Serialização e recuperação automática do estado de `BancoDadosMemoria` entre execuções.
- [ ] **Sistema de Pré-Venda (Pre-order):** Reserva de `VolumeFisico` com estoque zerado para lançamentos futuros.

---

## ⚠️ Análise de Riscos e Mitigações (Estudos de Caso)

### 1. Compra Simultânea do Último Volume Físico em Estoque

**Situação:** Dois leitores tentam finalizar simultaneamente a compra da última unidade física disponível de um volume.

**Problema:** Ambos passam pela verificação `quantidadeEstoque >= 1` antes que a primeira compra conclua a baixa.

**Impacto:** O estoque torna-se negativo, gerando venda confirmada sem exemplar físico disponível.

**Mitigação:** Sincronização do bloco crítico de baixa de estoque (`synchronized`) aliada à validação atômica antes da confirmação do pagamento, lançando `EstoqueInsuficienteException`.

**Classes Relacionadas:** `VolumeFisico`, `Pedido`, `LojaVirtualService`, `EstoqueInsuficienteException`.

### 2. Expiração ou Cancelamento de Assinatura Durante Uso

**Situação:** A assinatura do leitor expira (`dataFim` ultrapassada) enquanto ele navega no sistema.

**Problema:** A interface poderia exibir status desatualizado se consultasse apenas o estado inicial do login.

**Impacto:** Concessão indevida de benefícios de assinante ativo.

**Mitigação:** Execução de `ass.verificarExpiracao()` dinamicamente a cada retorno ao `ViewMenuLeitor` e `ViewAssinaturaLeitor`.

**Classes Relacionadas:** `Assinatura`, `EstadoAssinatura`, `ViewAssinaturaLeitor`, `ViewMenuLeitor`.

### 3. Inconsistência de IDs Entre Catálogo Digital e Loja Física

**Situação:** Cadastro de um `VolumeFisico` apontando para um `idManga` inexistente ou digitado com espaços/letras minúsculas.

**Problema:** Falha na localização do mangá base ou duplicidade de registros no repositório.

**Impacto:** Volumes físicos órfãos ou falha na consulta de disponibilidade física por título.

**Mitigação:** Normalização de IDs (`.trim().equalsIgnoreCase(...)`) no `CatalogoRepository` e validação obrigatória da existência do `Manga` base antes de persistir o volume.

**Classes Relacionadas:** `CatalogoRepository`, `LojaVirtualService`, `VolumeFisico`, `Manga`.

### 4. Aplicação Duplicada de Cupons de Desconto no Mesmo Pedido

**Situação:** O leitor tenta aplicar o mesmo código de cupom promocional mais de uma vez no carrinho.

**Problema:** Recálculo repetido do desconto sobre o valor do pedido.

**Impacto:** Redução indevida do valor final da compra.

**Mitigação:** Bloqueio de reincidência dentro de `Pedido.aplicarCupom(cupom)`, lançando exceção tratada pelo `LojaVirtualService`.

**Classes Relacionadas:** `Pedido`, `CupomDesconto`, `LojaVirtualService`.

### 5. Perda de Dados em Memória ao Encerrar a Execução

**Situação:** Como a arquitetura atual opera 100% em memória (`BancoDadosMemoria`), novos cadastros feitos em tempo de execução são descartados ao fechar o programa.

**Problema:** Ausência de gravação em disco no encerramento do `Main`.

**Impacto:** Reinicialização do sistema retorna sempre ao estado base do `SeederDados`.

**Mitigação:** Isolamento do estado completo em `BancoDadosMemoria`, permitindo acoplar facilmente serialização atômica (`dados.tmp → dados.dat`) ou exportação JSON sem alterar nenhuma regra de negócio.

**Classes Relacionadas:** `BancoDadosMemoria`, `SeederDados`, `Main`.

---

## 📌 Considerações Finais

O MangaTopia reúne conceitos fundamentais de Programação Orientada a Objetos, arquitetura em camadas, gerenciamento de estados, tratamento de exceções e regras de negócio aplicadas a um sistema de catálogo digital e comércio eletrônico de mangás.