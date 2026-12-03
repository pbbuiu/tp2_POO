========================================================================
TRABALHO PRÁTICO 2 (TP2) — SISTEMA DE E-COMMERCE EM JAVA
Disciplina: Programação Orientada a Objetos (BCC 138) - UFOP/DECOM
Professor: Guillermo Cámara-Chávez
========================================================================

1. INTEGRANTES DO GRUPO
------------------------------------------------------------------------
- [Preencher: Nome completo do Integrante 1 - Matrícula]
- [Preencher: Nome completo do Integrante 2 - Matrícula]
- [Preencher: Nome completo do Integrante 3 - Matrícula]
- [Preencher: Nome completo do Integrante 4 - Matrícula]
(Remova as linhas excedentes conforme o tamanho do grupo)


2. VERSÃO DO JDK UTILIZADA
------------------------------------------------------------------------
- Desenvolvimento e testes: OpenJDK 21 (21.0.13)
- Compatibilidade mínima recomendada: JDK 17 ou superior (Java SE padrão).


3. DEPENDÊNCIAS E REQUISITOS DO AMBIENTE
------------------------------------------------------------------------
- Não há dependências externas (não requer Maven, Gradle ou bancos de dados).
- Utiliza apenas a biblioteca padrão do Java SE (java.util, java.io, java.nio,
  java.time e javax.swing / java.awt).
- Sistema operacional recomendado: Linux (Ubuntu/Debian), Windows 10/11 ou
  macOS com suporte a interface gráfica (Desktop/X11/Wayland).


4. ESTRUTURA DE PASTAS DO PROJETO
------------------------------------------------------------------------
tp2_POO/
├── README.txt                      # Este arquivo com instruções
├── dados/                          # Arquivos .txt de persistência (gerados automaticamente)
│   ├── usuarios.txt
│   ├── produtos.txt
│   └── pedidos.txt
├── bin/                            # Arquivos .class gerados na compilação
└── src/
    ├── app/
    │   └── Main.java               # Ponto de entrada da aplicação
    ├── exception/                  # Exceções personalizadas de negócio e persistência
    │   ├── AutenticacaoException.java
    │   ├── EstoqueInsuficienteException.java
    │   ├── PedidoInvalidoException.java
    │   ├── PersistenciaException.java
    │   └── ProdutoNaoEncontradoException.java
    ├── model/                      # Entidades do domínio (herança, classes abstratas, polimorfismo)
    │   ├── Usuario.java
    │   ├── Administrador.java
    │   ├── Cliente.java
    │   ├── Produto.java
    │   ├── ProdutoFisico.java
    │   ├── ProdutoDigital.java
    │   ├── ItemCarrinho.java
    │   ├── Carrinho.java
    │   ├── FormaPagamento.java
    │   ├── PagamentoPix.java
    │   ├── PagamentoCartao.java
    │   ├── PagamentoBoleto.java
    │   ├── StatusPedido.java
    │   └── Pedido.java
    ├── repository/                 # Persistência em arquivos .txt e carga de dados iniciais
    │   ├── ArquivoUtil.java
    │   ├── UsuarioRepository.java
    │   ├── ProdutoRepository.java
    │   ├── PedidoRepository.java
    │   └── DadosIniciais.java
    ├── service/                    # Regras de negócio, controle de permissões e relatórios
    │   ├── AutenticacaoService.java
    │   ├── ProdutoService.java
    │   ├── PedidoService.java
    │   ├── RelatorioService.java
    │   └── LojaSistema.java
    └── view/                       # Interface gráfica em Java Swing
        ├── EstiloUI.java
        ├── TelaLogin.java
        ├── DialogCadastroCliente.java
        ├── DialogProdutoForm.java
        ├── TelaCliente.java
        └── TelaAdministrador.java


5. INSTRUÇÕES DETALHADAS DE COMPILAÇÃO
------------------------------------------------------------------------
Abra um terminal na pasta raiz do projeto (tp2_POO/) e execute:

[Linux / macOS]
  mkdir -p bin
  javac -encoding UTF-8 -d bin $(find src -name "*.java")

[Windows - PowerShell]
  New-Item -ItemType Directory -Force -Path bin | Out-Null
  $arquivos = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
  javac -encoding UTF-8 -d bin $arquivos

[Windows - Prompt de Comando (CMD)]
  if not exist bin mkdir bin
  dir /s /B src\*.java > sources.txt
  javac -encoding UTF-8 -d bin @sources.txt
  del sources.txt


6. INSTRUÇÕES DETALHADAS DE EXECUÇÃO
------------------------------------------------------------------------
Ainda na pasta raiz do projeto (tp2_POO/), execute:

  java -cp bin app.Main

Ao iniciar, a tela de login será aberta automaticamente e os arquivos em
dados/ serão carregados (ou criados automaticamente com os dados iniciais).


7. CONTAS PRÉ-CADASTRADAS PARA TESTE (DADOS INICIAIS)
------------------------------------------------------------------------
- Administrador:
    Login: admin
    Senha: admin123

- Clientes:
    Login: maria  | Senha: 1234
    Login: joao   | Senha: 1234
    Login: ana    | Senha: 1234

Também é possível cadastrar novos clientes diretamente pela tela de login
("Cadastrar Cliente").


8. POSSÍVEIS PROBLEMAS CONHECIDOS E SOLUÇÕES
------------------------------------------------------------------------
- Caracteres acentuados incorretos na compilação (Windows):
    Sempre utilize a flag "-encoding UTF-8" no comando javac, conforme
    indicado na seção 5.

- Erro "HeadlessException" ou janela não abre em ambiente Linux remoto/SSH:
    Como a aplicação utiliza Java Swing, execute-a em uma sessão gráfica
    local (com variável DISPLAY configurada).

- Deseja restaurar os dados iniciais do sistema (resetar produtos/pedidos):
    Feche a aplicação, apague os arquivos .txt da pasta dados/ e execute
    "java -cp bin app.Main" novamente. A classe DadosIniciais recriará
    automaticamente os dados pré-cadastrados.

- Erro "Could not find or load main class app.Main":
    Certifique-se de executar o comando a partir da pasta tp2_POO/ (onde
    está a pasta bin/) e de ter compilado o projeto antes da execução.
