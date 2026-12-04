# RUFood — Documentação

## Autores
- Estêvão Incerti Almeida - 202565027AC
- João Marcos Lorrete Laviola - 202365035A
- 

Repositório: <url do GitHub>

## Como compilar e executar
mvn clean package
java -jar target/rufood-1.0.jar

## Arquitetura
O sistema segue a estrutura em pacotes sob br.ufjf.dcc025.rufood (modelo, enums, excecao, repositorio, servico e gui) com a regra de dependência gui -> servico -> repositorio -> modelo, sem inversão de dependência, sem regra de negócio na GUI e sem acesso a arquivo fora de repositorio.

## Decisões de projeto
As coleções seguem a estrutura padronizada do domínio (como List), a persistência usa arquivos texto separados por entidade na pasta dados/ em UTF-8 com separador ponto e vírgula e sem cabeçalho, e os valores monetários usam double por simplicidade do trabalho (em um sistema real seria usado BigDecimal).

## Classes

### CodigoEntregaInvalidoException
- **Pacote:** br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que o código de entrega informado não confere com o código do pedido.
- **Por que foi criada:** Atende à necessidade de bloquear o encerramento da entrega quando o código informado está incorreto.
- **Importância no sistema:** Impede a conclusão indevida de entregas com código inválido e permite informar o erro ao usuário; relaciona-se com RUFoodException, serviços e telas.

### CupomInvalidoException
- **Pacote:** br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que um cupom não existe, está vencido ou pertence a outro restaurante.
- **Por que foi criada:** Atende à exigência de validar cupons apenas do restaurante emissor e dentro do prazo de validade.
- **Importância no sistema:** Evita que cupons expirados ou de outros estabelecimentos sejam aplicados; relaciona-se com RUFoodException, serviços e telas.

### DadoInvalidoException
- **Pacote:** br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que dados de entrada não atendem às regras de validação do sistema.
- **Por que foi criada:** Atende à necessidade de validar campos obrigatórios, nomes, documentos, preços, quantidades e demais entradas.
- **Importância no sistema:** Garante a integridade das informações recebidas e orienta o usuário na correção; relaciona-se com RUFoodException, modelo, serviços e telas.

### PersistenciaException
- **Pacote:** br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza falhas durante operações de leitura ou escrita de dados em arquivo.
- **Por que foi criada:** Atende à necessidade de padronizar o tratamento de erros de entrada e saída na persistência em arquivos texto.
- **Importância no sistema:** Evita falhas silenciosas ou exceções de I/O sem tratamento adequado nas camadas superiores; relaciona-se com RUFoodException, repositórios, serviços e telas.

### RestauranteIndisponivelException
- **Pacote:** br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que o restaurante está fechado ou atingiu o limite de pedidos em andamento.
- **Por que foi criada:** Atende à regra de que restaurantes fechados ou no limite não podem receber novos pedidos.
- **Importância no sistema:** Protege a capacidade operacional do restaurante e bloqueia compras inválidas; relaciona-se com RUFoodException, serviços e telas.

### RUFoodException
- **Pacote:** br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Funciona como exceção base verificada para os erros de regra de negócio e persistência do RUFood.
- **Por que foi criada:** Atende à necessidade de agrupar todas as exceções verificadas do domínio sob uma mesma superclasse.
- **Importância no sistema:** Permite o tratamento padronizado e específico das falhas recuperáveis do sistema; relaciona-se com as subclasses de excecao, serviços e telas.

### SaldoInsuficienteException
- **Pacote:**br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que o saldo do cliente é menor do que o valor necessário para a operação.
- **Por que foi criada:** Atende à regra de pagamento exclusivamente pelo saldo no aplicativo, impedindo compra sem crédito suficiente.
- **Importância no sistema:** Impede débitos acima do saldo disponível e avisa o cliente na interface; relaciona-se com RUFoodException, serviços e telas.

### SituacaoInvalidaException
- **Pacote:** br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que uma transição de situação do pedido não é permitida.
- **Por que foi criada:** Atende à regra de bloquear mudanças fora da sequência válida do ciclo de vida do pedido.
- **Importância no sistema:** Garante a consistência dos estados do pedido entre restaurante, cliente e motoboy; relaciona-se com RUFoodException, serviços e telas.

### SituacaoPedido
- **Pacote:** br.ufjf.dcc025.rufood.enums
- **Para que serve:** Representa os estados possíveis do ciclo de vida de um pedido no sistema.
- **Por que foi criada:** Atende à padronização única dos estados do pedido entre os três módulos do trabalho.
- **Importância no sistema:** Sem ela, o fluxo de aceite, preparo, entrega, conclusão ou recusa não teria estados padronizados; relaciona-se com Pedido, serviços e telas.

### TipoDesconto
- **Pacote:** br.ufjf.dcc025.rufood.enums
- **Para que serve:** Define se um cupom aplica desconto em valor fixo ou em percentual.
- **Por que foi criada:** Atende ao requisito de oferecer cupons de desconto por valor fixo ou percentual.
- **Importância no sistema:** Permite diferenciar a regra de cálculo de desconto dos cupons; relaciona-se com Cupom, serviços e telas.


### Avaliacao
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Representa a avaliação de 1 a 5 estrelas atribuída a um restaurante ou motoboy referente a um pedido.
- **Por que foi criada:** Atende ao requisito de avaliar restaurantes e motoboys após a entrega e calcular médias de notas.
- **Importância no sistema:** Sem ela, não haveria registro de notas para compor a avaliação exibida de restaurantes e motoboys; relaciona-se com Avaliavel, Restaurante, Motoboy e DadoInvalidoException.

### Avaliavel
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Define o contrato para entidades que recebem avaliações e calculam a média de estrelas.
- **Por que foi criada:** Permite que Restaurante e Motoboy compartilhem o comportamento de avaliação sem duplicar hierarquia de classes.
- **Importância no sistema:** Garante padronização no cálculo e registro de avaliações entre entidades avaliáveis; relaciona-se com Avaliacao, Restaurante e Motoboy.

### Cliente
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Representa o usuário comprador do sistema, com CPF validado e saldo disponível.
- **Por que foi criada:** Atende ao perfil de Cliente e às regras de pagamento, validação de CPF e saldo no aplicativo.
- **Importância no sistema:** Sem ela, não há comprador identificado nem saldo para realizar ou estornar pedidos; relaciona-se com Usuario, Pedido e DadoInvalidoException.

### Cupom
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Representa um cupom promocional vinculado a um restaurante, com codigo, tipo de desconto, valor e validade.
- **Por que foi criada:** Modela regras de desconto por restaurante evitando caracteres separadores no codigo.
- **Importância no sistema:** Permite aplicar descontos validos aos pedidos conforme as regras de cada restaurante; relaciona-se com TipoDesconto, Restaurante e DadoInvalidoException.

### Endereco
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Representa a localização textual e as coordenadas inteiras (x, y) de um usuário ou estabelecimento.
- **Por que foi criada:** Atende à padronização de endereços e ao cálculo de distância e frete no sistema.
- **Importância no sistema:** Sem ela, não há coordenadas para calcular distância ou endereços para retirada e entrega; relaciona-se com Usuario e DadoInvalidoException.   

### ItemCardapio
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Representa um item do cardapio de um restaurante, com preco, secao, disponibilidade, destaque de prato do dia e vinculo ao restaurante.
- **Por que foi criada:** Modela os produtos ofertados pelo restaurante e impede caracteres separadores invalidos nos campos de texto.
- **Importância no sistema:** Base para composicao do cardapio e dos itens de pedido; relaciona-se com Restaurante, ItemPedido e DadoInvalidoException.

### ItemPedido
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Associa um item do cardápio à quantidade solicitada em um pedido.
- **Por que foi criada:** Atende à montagem de pedidos com múltiplos itens e quantidades positivas.
- **Importância no sistema:** Sem ela, um pedido não registra quantidades de cada item escolhido; relaciona-se com ItemCardapio, Pedido e DadoInvalidoException.

### Motoboy
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Representa o usuário entregador, com CPF validado, disponibilidade, frete mínimo, volume máximo e avaliações.
- **Por que foi criada:** Atende ao perfil de Motoboy e às preferências e avaliações de entrega.
- **Importância no sistema:** Sem ela, não há entidade para assumir e concluir entregas no pedido; relaciona-se com Usuario, Avaliavel, Avaliacao, Pedido e DadoInvalidoException.

### Pedido
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Representa um pedido realizado no sistema, conectando cliente, restaurante, motoboy, itens, cupom, situação, código de entrega, frete e gorjeta.
- **Por que foi criada:** Atende ao núcleo da transação de compra e entrega entre os três perfis do RUFood.
- **Importância no sistema:** Sem ela, o fluxo completo de compra, preparo e entrega não existe; relaciona-se com Cliente, Restaurante, Motoboy, ItemPedido, Cupom, SituacaoPedido e DadoInvalidoException.

### Restaurante
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Representa o estabelecimento parceiro estendendo Usuario e implementando Avaliavel, com CNPJ, tipo de comida, horario de funcionamento, status de abertura, limite de pedidos, cardapio, cupons e avaliacoes.
- **Por que foi criada:** Modela os dados e regras de identidade/avaliacao do restaurante e impede caracteres separadores invalidos nos campos de texto.
- **Importância no sistema:** Central para autenticacao, exibicao, pedidos, cardapios, cupons e avaliacoes do restaurante; relaciona-se com Usuario, Avaliavel, Endereco, ItemCardapio, Cupom, Avaliacao e DadoInvalidoException.

### Usuario
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Define a classe base abstrata dos perfis de usuário com identificação, nome, e-mail, senha e endereço.
- **Por que foi criada:** Atende à modelagem comum de usuários e à exigência de herança e classe abstrata para os perfis do sistema.
- **Importância no sistema:** Sem ela, Cliente, Restaurante e Motoboy não compartilham base comum nem perfil polimórfico; relaciona-se com Endereco, Cliente, Restaurante, Motoboy e DadoInvalidoException.

### AvaliacaoRepositorio
- **Pacote:** br.ufjf.dcc025.rufood.repositorio
- **Para que serve:** Gerencia a leitura e a escrita das avaliações de restaurantes e motoboys no arquivo dados/avaliacoes.txt, identificando cada avaliação pelo par avaliado e pedido.
- **Por que foi criada:** Atende à necessidade de guardar as notas de 1 a 5 estrelas dadas após a entrega, para calcular a média exibida junto ao nome de cada Restaurante e Motoboy.
- **Importância no sistema:** Sem ela, as avaliações e as médias seriam perdidas ao fechar o programa, e não haveria como impedir a mesma avaliação duas vezes no mesmo pedido; relaciona-se com Repositorio, Avaliacao, Avaliavel, PersistenciaException e o serviço de avaliações.

### ClienteRepositorio
- **Pacote:** br.ufjf.dcc025.rufood.repositorio
- **Para que serve:** Gerencia a leitura e a escrita dos clientes no arquivo dados/clientes.txt, incluindo endereço, CPF e saldo.
- **Por que foi criada:** Atende à necessidade de manter as contas dos clientes e o saldo no aplicativo salvos entre execuções.
- **Importância no sistema:** Sem ela, cadastros, recargas, débitos de pedidos e estornos de recusa seriam perdidos ao fechar o programa; relaciona-se com Repositorio, Cliente, Endereco, PersistenciaException e os serviços de usuário, cliente e pedido.

### CupomRepositorio
- **Pacote:** br.ufjf.dcc025.rufood.repositorio
- **Para que serve:** Persiste, lista, busca e remove cupons em dados/cupons.txt, incluindo busca por codigo no escopo de um restaurante.
- **Por que foi criada:** Garante isolamento de cupons entre restaurantes diferentes que utilizem o mesmo codigo.
- **Importância no sistema:** Sem ela, cupons de restaurantes distintos se sobrescreveriam ou colidiriam na leitura e gravacao; relaciona-se com Cupom, TipoDesconto, DadoInvalidoException e PersistenciaException.

### ItemCardapioRepositorio
- **Pacote:** br.ufjf.dcc025.rufood.repositorio
- **Para que serve:** Persiste e recupera objetos ItemCardapio no arquivo dados/itens.txt no formato separado por ponto e virgula em UTF-8.
- **Por que foi criada:** Atende ao requisito de persistencia em arquivo texto para os itens do cardapio.
- **Importância no sistema:** Sem ela, os itens cadastrados ou alterados no cardapio se perdem ao encerrar a aplicacao; relaciona-se com Repositorio ItemCardapio, ItemCardapio e CardapioServico.

### PedidoRepositorio
- **Pacote:** br.ufjf.dcc025.rufood.repositorio
- **Para que serve:** Persiste e recupera objetos Pedido no arquivo dados/pedidos.txt no formato separado por ponto e virgula em UTF-8.
- **Por que foi criada:** Atende ao requisito de persistencia de pedidos com suas entidades associadas, itens, cupom e situacao.
- **Importância no sistema:** Sem ela, os pedidos e suas mudancas de estado nao ficam salvos em disco; relaciona-se com Repositorio Pedido, Pedido e servicos de pedidos.

### Repositorio
- **Pacote:** br.ufjf.dcc025.rufood.repositorio
- **Para que serve:** Define o contrato genérico para operações de salvar, remover, listar e buscar entidades persistidas.
- **Por que foi criada:** Atende à padronização de acesso a dados entre os repositórios concretos do sistema.
- **Importância no sistema:** Garante interface uniforme para manipulação de entidades persistentes; relaciona-se com os repositórios concretos e PersistenciaException.

### RestauranteRepositorio
- **Pacote:** br.ufjf.dcc025.rufood.repositorio
- **Para que serve:** Gerencia a leitura e a escrita de restaurantes no arquivo dados/restaurantes.txt.
- **Por que foi criada:** Atende à necessidade de persistir dados e configurações dos restaurantes em arquivo texto.
- **Importância no sistema:** Sem ela, restaurantes cadastrados ou editados não seriam recuperados na próxima execução; relaciona-se com Repositorio, Restaurante, Endereco e PersistenciaException.

### AvaliacaoServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Registra a avaliação de 1 a 5 estrelas que o Cliente dá ao Restaurante e ao Motoboy de um pedido, e carrega as avaliações de um Restaurante ou Motoboy para que a média seja exibida junto ao nome dele.
- **Por que foi criada:** Atende ao requisito de avaliar o Restaurante e o Motoboy após a entrega e de exibir a média das avaliações de cada um.
- **Importância no sistema:** Garante que só o cliente do pedido avalie, só depois da entrega e uma única vez por pedido, para a média não ser distorcida; relaciona-se com Avaliacao, Avaliavel, Pedido, SituacaoPedido, AvaliacaoRepositorio, PedidoRepositorio, DadoInvalidoException, SituacaoInvalidaException e PersistenciaException.

### CardapioServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia o cadastro, edicao, remocao, disponibilidade, pratos do dia e agrupamento por secao dos itens do cardapio de cada restaurante.
- **Por que foi criada:** Atende aos requisitos de gerenciamento do cardapio do restaurante e de consulta de itens, pratos do dia e secoes por estabelecimento.
- **Importância no sistema:** Sem ela, o restaurante nao consegue manter seu cardapio nem o cliente visualizar os itens filtrados por restaurante, secao e destaque; relaciona-se com ItemCardapio e Repositorio ItemCardapio.

### ClienteServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Reúne as operações do Cliente fora do pedido: consultar e recarregar o saldo, buscar restaurantes por nome ou tipo de comida com a média das avaliações, informar se o restaurante está aberto, fechado ou no limite de pedidos, e listar os pedidos do cliente com os que aguardam ação dele em primeiro lugar.
- **Por que foi criada:** Atende aos requisitos de saldo para pagamento, busca de restaurantes, bloqueio de pedidos em restaurante fechado ou no limite, e de mostrar ao entrar os pedidos que aguardam ação do usuário (confirmar a entrega ou avaliar).
- **Importância no sistema:** Sem ela, a tela do cliente teria que conter as regras de saldo, de busca e de pendências; relaciona-se com Cliente, Restaurante, Pedido, Avaliacao, Avaliavel, SituacaoPedido, ClienteRepositorio, RestauranteRepositorio, PedidoRepositorio, AvaliacaoRepositorio, RestauranteServico, DadoInvalidoException, RestauranteIndisponivelException e PersistenciaException.

### CupomServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia criacao, listagem por restaurante, validacao de vigencia e calculo de desconto de cupons.
- **Por que foi criada:** Centraliza as regras de negocio dos cupons por restaurante e evita codigo duplicado no mesmo estabelecimento.
- **Importância no sistema:** Sem ela, criacao e validacao de cupons nao respeitariam o escopo de cada restaurante; relaciona-se com Cupom, TipoDesconto, CupomRepositorio, CupomInvalidoException, DadoInvalidoException e PersistenciaException.

### PedidoClienteServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Monta o pedido do Cliente com os itens, as quantidades e o cupom, calcula o valor dos itens, o desconto, o frete e o total para exibição antes da compra, confirma o pedido debitando o saldo e gerando o código de entrega, e registra a gorjeta ao Motoboy depois da entrega.
- **Por que foi criada:** Atende aos requisitos de realizar pedidos com cupom, de exibir o total discriminando itens, desconto e frete, de pagar com o saldo do aplicativo (recusando o pedido se o saldo for insuficiente), de gerar o código de entrega e de dar gorjeta debitada do saldo.
- **Importância no sistema:** É onde o pedido nasce e onde o dinheiro do Cliente é debitado; sem ela não há pedidos para o Restaurante aceitar nem entregas para o Motoboy. Relaciona-se com Pedido, ItemPedido, Cliente, Restaurante, Cupom, SituacaoPedido, ClienteRepositorio, RestauranteRepositorio, PedidoRepositorio, ClienteServico, CupomServico, FreteServico, PedidoRestauranteServico, DadoInvalidoException, RestauranteIndisponivelException, CupomInvalidoException, SaldoInsuficienteException, SituacaoInvalidaException e PersistenciaException.

### PedidoRestauranteServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia a listagem priorizada, aceite, recusa com estorno e avanco de situacao dos pedidos recebidos pelo restaurante, alem do calculo do valor total do pedido.
- **Por que foi criada:** Atende aos requisitos de gerenciamento de pedidos do restaurante, transicoes validas de estado, notificacao por prioridade e devolucao de saldo em caso de recusa.
- **Importância no sistema:** Sem ela, o restaurante nao consegue aceitar ou recusar pedidos nem estornar o valor ao saldo persistido do cliente; relaciona-se com Pedido, Cliente, SituacaoPedido, CupomServico, Repositorio Pedido e Repositorio Cliente.

### RestauranteServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia cadastro, edição, remoção, configuração de funcionamento, contagem de pedidos em andamento e média de avaliações de restaurantes.
- **Por que foi criada:** Atende aos requisitos de administração e configuração operacional do restaurante e cálculo de sua média avaliativa.
- **Importância no sistema:** Centraliza as regras do perfil Restaurante e integra dados de restaurantes, avaliações e pedidos em andamento; relaciona-se com Restaurante, Endereco, Avaliacao, SituacaoPedido, RestauranteRepositorio, PedidoRepositorio, DadoInvalidoException e PersistenciaException.

### UsuarioServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Autentica o usuário pelo e-mail e senha, identificando se ele é Cliente, Restaurante ou Motoboy, e gerencia o cadastro, a edição e a remoção da conta do Cliente, garantindo que cada e-mail pertença a uma única conta.
- **Por que foi criada:** Atende aos requisitos de acesso dos três perfis ao sistema e de criação, edição e remoção de conta pelo próprio usuário.
- **Importância no sistema:** Sem ela, ninguém entra no sistema e duas contas poderiam ter o mesmo e-mail, tornando o login ambíguo; relaciona-se com Usuario, Cliente, Restaurante, Motoboy, Endereco, ClienteRepositorio, RestauranteRepositorio, MotoboyRepositorio, RestauranteServico, MotoboyServico, DadoInvalidoException e PersistenciaException.

### TelaCadastroUsuario
- **Pacote:** br.ufjf.dcc025.rufood.gui
- **Para que serve:** Tela de criação de conta, com uma aba para Cliente, uma para Restaurante e uma para Motoboy, que envia os dados ao UsuarioServico e mostra em JOptionPane o motivo de qualquer recusa.
- **Por que foi criada:** Atende ao requisito de cada usuário criar a sua conta no sistema.
- **Importância no sistema:** É por ela que os usuários passam a existir; relaciona-se com UsuarioServico, Endereco, DadoInvalidoException e PersistenciaException.

### TelaCliente
- **Pacote:** br.ufjf.dcc025.rufood.gui
- **Para que serve:** Interface gráfica Swing do Cliente, com as abas Meus Pedidos (pendentes primeiro, código de entrega, avaliação e gorjeta), Restaurantes (busca com média e funcionamento), Fazer Pedido (cardápio por seção com pratos do dia em destaque, carrinho, cupom e resumo antes de confirmar), Saldo (recarga) e Minha Conta (edição e remoção).
- **Por que foi criada:** Atende aos requisitos de interação visual do perfil Cliente sem regras de negócio nem acesso direto a arquivos na camada de interface.
- **Importância no sistema:** Reúne todas as funcionalidades do Cliente; relaciona-se com Cliente, Pedido, ItemPedido, ItemCardapio, Restaurante, Endereco, ClienteServico, UsuarioServico, PedidoClienteServico, AvaliacaoServico, CardapioServico e as exceções de RUFoodException.

### TelaLogin
- **Pacote:** br.ufjf.dcc025.rufood.gui
- **Para que serve:** Primeira tela do sistema: recebe e-mail e senha, autentica pelo UsuarioServico e abre a tela correspondente ao perfil do usuário; também abre a tela de criação de conta.
- **Por que foi criada:** Atende ao requisito de os três perfis acessarem o sistema, cada um com as suas funcionalidades.
- **Importância no sistema:** É a porta de entrada da interface; usa o polimorfismo de Usuario (getPerfil) para decidir qual tela abrir; relaciona-se com UsuarioServico, Usuario, Cliente, Restaurante, Motoboy, TelaCliente, TelaRestaurante, TelaMotoboy e TelaCadastroUsuario.

### TelaRestaurante
- **Pacote:** br.ufjf.dcc025.rufood.gui
- **Para que serve:** Fornece a interface grafica Swing para o restaurante gerenciar pedidos recebidos, cardapio, cupons, funcionamento e dados da conta.
- **Por que foi criada:** Atende ao requisito de interface grafica especifica para o perfil Restaurante.
- **Importância no sistema:** Sem ela, o usuario Restaurante nao consegue operar suas funcionalidades pela interface; relaciona-se com RestauranteServico, CardapioServico, CupomServico e PedidoRestauranteServico.

### Main
- **Pacote:** br.ufjf.dcc025.rufood
- **Para que serve:** Ponto de entrada do programa, definido no pom.xml; abre a TelaLogin.
- **Por que foi criada:** O Maven gera o arquivo executável apontando para esta classe, e a execução do sistema começa por ela.
- **Importância no sistema:** Sem ela o programa não inicia; relaciona-se com TelaLogin.


## Conceitos de OO aplicados
| Conceito | Onde (arquivo:linha) | Por que foi usado |

| Herança | src/main/java/br/ufjf/dcc025/rufood/excecao/DadoInvalidoException.java:4 | Especializar RUFoodException para cada tipo de erro do sistema |
| Polimorfismo | A preencher na integração com serviços/GUI | Tratar diferentes subclasses de RUFoodException e perfis de forma uniforme |
| Classe abstrata | A preencher na classe Usuario | Definir base comum para os perfis de usuário com método abstrato de perfil |
| Interface | A preencher em Avaliavel / Repositorio | Definir contratos comuns sem acoplar a uma única hierarquia de classes |
| Coleções | A preencher nas classes com List | Armazenar conjuntos dinâmicos de itens, cupons, avaliações e pedidos |
| Tratamento de exceções | src/main/java/br/ufjf/dcc025/rufood/excecao/RUFoodException.java:4 | Propagar erros verificados de validação, regra de negócio e persistência até a GUI. |
| Leitura/escrita em arquivos | A preencher nos repositórios | Persistir os dados do sistema em arquivos texto na pasta dados |
| Interface gráfica | A preencher nas telas Swing | Fornecer interação visual com o usuário usando componentes Swing |

## Diagrama de classes
[A preencher pelo grupo antes da entrega final.]