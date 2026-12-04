# RUFood — Documentação

## Autores
- Estêvão Incerti Almeida - 202565027AC
- 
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
- **Para que serve:** Representa um cupom de desconto vinculado a um restaurante, com tipo, valor e data de validade.
- **Por que foi criada:** Atende ao requisito de criação de cupons pelo restaurante e aplicação restrita ao emissor e ao prazo válido.
- **Importância no sistema:** Sem ela, não é possível representar ou validar descontos em pedidos; relaciona-se com TipoDesconto, Restaurante, Pedido e DadoInvalidoException.   

### Endereco
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Representa a localização textual e as coordenadas inteiras (x, y) de um usuário ou estabelecimento.
- **Por que foi criada:** Atende à padronização de endereços e ao cálculo de distância e frete no sistema.
- **Importância no sistema:** Sem ela, não há coordenadas para calcular distância ou endereços para retirada e entrega; relaciona-se com Usuario e DadoInvalidoException.   

### ItemCardapio
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Representa um produto do cardapio vinculado a um restaurante, com nome, descricao, preco, secao, disponibilidade e indicacao de prato do dia.
- **Por que foi criada:** Atende a necessidade de modelar os itens vendidos no sistema e identificar a qual restaurante cada item pertence.
- **Importância no sistema:** Sem ela, nao ha como representar produtos nos cardapios nem nos pedidos; relaciona-se com ItemPedido, ItemCardapioRepositorio, PedidoRepositorio e CardapioServico.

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
- **Para que serve:** Representa o estabelecimento vendedor, com CNPJ validado, tipo de comida, horário, status aberto/fechado, limite de pedidos, cardápio, cupons e avaliações.
- **Por que foi criada:** Atende ao perfil de Restaurante e às regras de funcionamento, cardápio, cupons e avaliações.
- **Importância no sistema:** Sem ela, não há estabelecimento para ofertar itens, criar cupons ou gerenciar pedidos recebidos; relaciona-se com Usuario, Avaliavel, ItemCardapio, Cupom, Avaliacao e DadoInvalidoException.

### Usuario
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Define a classe base abstrata dos perfis de usuário com identificação, nome, e-mail, senha e endereço.
- **Por que foi criada:** Atende à modelagem comum de usuários e à exigência de herança e classe abstrata para os perfis do sistema.
- **Importância no sistema:** Sem ela, Cliente, Restaurante e Motoboy não compartilham base comum nem perfil polimórfico; relaciona-se com Endereco, Cliente, Restaurante, Motoboy e DadoInvalidoException.

### CupomRepositorio
- **Pacote:** br.ufjf.dcc025.rufood.repositorio
- **Para que serve:** Gerencia a leitura e a escrita de cupons de desconto no arquivo dados/cupons.txt.
- **Por que foi criada:** Atende à necessidade de persistir os cupons criados pelos restaurantes entre execuções do sistema.
- **Importância no sistema:** Sem ela, cupons cadastrados seriam perdidos ao encerrar a aplicação; relaciona-se com Repositorio, Cupom, TipoDesconto e PersistenciaException.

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

### CardapioServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia o cadastro, edicao, remocao, disponibilidade, pratos do dia e agrupamento por secao dos itens do cardapio de cada restaurante.
- **Por que foi criada:** Atende aos requisitos de gerenciamento do cardapio do restaurante e de consulta de itens, pratos do dia e secoes por estabelecimento.
- **Importância no sistema:** Sem ela, o restaurante nao consegue manter seu cardapio nem o cliente visualizar os itens filtrados por restaurante, secao e destaque; relaciona-se com ItemCardapio e Repositorio ItemCardapio.

### CupomServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia a criação, consulta, validação e cálculo de desconto de cupons vinculados a restaurantes.
- **Por que foi criada:** Atende à exigência de criar cupons e validá-los por restaurante emissor e data de validade.
- **Importância no sistema:** Garante que apenas cupons válidos do restaurante sejam aplicados e calculados corretamente; relaciona-se com Cupom, TipoDesconto, CupomRepositorio, CupomInvalidoException, DadoInvalidoException e PersistenciaException.

### PedidoRestauranteServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia a consulta de pedidos recebidos pelo restaurante, aceite, recusa com estorno e avanço de situação dentro da sequência permitida.
- **Por que foi criada:** Atende aos requisitos de gestão de pedidos recebidos, priorização de ações pendentes, estorno na recusa e bloqueio de transições inválidas.
- **Importância no sistema:** Protege o ciclo de vida dos pedidos e a devolução de saldo ao cliente em caso de recusa; relaciona-se com Pedido, Cliente, SituacaoPedido, CupomServico, PedidoRepositorio, DadoInvalidoException, SituacaoInvalidaException e PersistenciaException.

### RestauranteServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia cadastro, edição, remoção, configuração de funcionamento, contagem de pedidos em andamento e média de avaliações de restaurantes.
- **Por que foi criada:** Atende aos requisitos de administração e configuração operacional do restaurante e cálculo de sua média avaliativa.
- **Importância no sistema:** Centraliza as regras do perfil Restaurante e integra dados de restaurantes, avaliações e pedidos em andamento; relaciona-se com Restaurante, Endereco, Avaliacao, SituacaoPedido, RestauranteRepositorio, PedidoRepositorio, DadoInvalidoException e PersistenciaException.

### TelaRestaurante
- **Pacote:** br.ufjf.dcc025.rufood.gui
- **Para que serve:** Fornece a interface grafica Swing para o restaurante gerenciar pedidos recebidos, cardapio, cupons, funcionamento e dados da conta.
- **Por que foi criada:** Atende ao requisito de interface grafica especifica para o perfil Restaurante.
- **Importância no sistema:** Sem ela, o usuario Restaurante nao consegue operar suas funcionalidades pela interface; relaciona-se com RestauranteServico, CardapioServico, CupomServico e PedidoRestauranteServico.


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