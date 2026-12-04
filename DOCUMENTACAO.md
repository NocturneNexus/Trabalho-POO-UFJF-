# RUFood — Documentação

## Autores
- Estêvão Incerti Almeida - 202565027AC
- João Marcos Lorrete Laviola - 202365035A
- Lucas Cioletti - 202365103AB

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
- **Para que serve:** Sinaliza que um cupom não é válido para a operação solicitada (inexistente, vencido ou fora do escopo do restaurante).
- **Por que foi criada:** Atende à exigência de validar cupons de acordo com o restaurante emissor e o prazo de validade.
- **Importância no sistema:** Evita que cupons inválidos, expirados ou de outro estabelecimento sejam aplicados; relaciona-se com RUFoodException, serviços e telas.

### DadoInvalidoException
- **Pacote:** br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que dados de entrada não atendem às regras de validação do sistema.
- **Por que foi criada:** Atende à necessidade de validar campos obrigatórios, nomes, documentos, valores, quantidades e formatos de texto.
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
- **Pacote:** br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que o saldo do cliente é menor do que o valor necessário para a operação.
- **Por que foi criada:** Atende à regra de pagamento exclusivamente pelo saldo no aplicativo, impedindo compra sem crédito suficiente.
- **Importância no sistema:** Impede débitos acima do saldo disponível e avisa o cliente na interface; relaciona-se com RUFoodException, serviços e telas.

### SituacaoInvalidaException
- **Pacote:** br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que uma transição de situação do pedido não é permitida.
- **Por que foi criada:** Atende à regra de bloquear mudanças fora da sequência válida do ciclo de vida do pedido.
- **Importância no sistema:** Garante a consistência dos estados do pedido entre os perfis do sistema; relaciona-se com RUFoodException, serviços e telas.

### SituacaoPedido
- **Pacote:** br.ufjf.dcc025.rufood.enums
- **Para que serve:** Representa os estados possíveis do ciclo de vida de um pedido no sistema.
- **Por que foi criada:** Atende à padronização única dos estados do pedido entre os módulos do trabalho.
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
- **Para que serve:** Representa um cupom de desconto vinculado a um restaurante, com código, tipo, valor e data de validade.
- **Por que foi criada:** Atende ao requisito de criação e aplicação de cupons promocionais no sistema.
- **Importância no sistema:** Sem ela, não é possível representar ou aplicar descontos em pedidos; relaciona-se com TipoDesconto, Restaurante, Pedido e DadoInvalidoException.

### Endereco
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Representa a localização textual e as coordenadas inteiras (x, y) de um usuário ou estabelecimento.
- **Por que foi criada:** Atende à padronização de endereços e ao cálculo de distância e frete no sistema.
- **Importância no sistema:** Sem ela, não há coordenadas para calcular distância ou endereços para retirada e entrega; relaciona-se com Usuario e DadoInvalidoException.

### ItemCardapio
- **Pacote:** br.ufjf.dcc025.rufood.modelo
- **Para que serve:** Representa um item do cardápio de um restaurante, com nome, descrição, preço, seção, disponibilidade e destaque de prato do dia.
- **Por que foi criada:** Atende à modelagem dos produtos ofertados pelos estabelecimentos no sistema.
- **Importância no sistema:** Sem ela, não há como representar itens de cardápio nem compor itens de pedido; relaciona-se com Restaurante, ItemPedido e DadoInvalidoException.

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
- **Por que foi criada:** Atende ao núcleo da transação de compra e entrega entre os perfis do RUFood.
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

### AvaliacaoRepositorio
- **Pacote:** br.ufjf.dcc025.rufood.repositorio
- **Para que serve:** Gerencia a leitura e a escrita das avaliações de restaurantes e motoboys no arquivo dados/avaliacoes.txt.
- **Por que foi criada:** Atende à necessidade de persistir as avaliações atribuídas após entregas entre execuções do sistema.
- **Importância no sistema:** Sem ela, as avaliações e médias seriam perdidas ao encerrar o programa; relaciona-se com Repositorio, Avaliacao, Avaliavel e PersistenciaException.

### ClienteRepositorio
- **Pacote:** br.ufjf.dcc025.rufood.repositorio
- **Para que serve:** Gerencia a leitura e a escrita dos clientes no arquivo dados/clientes.txt, incluindo endereço, CPF e saldo.
- **Por que foi criada:** Atende à necessidade de manter as contas dos clientes e o saldo no aplicativo salvos entre execuções.
- **Importância no sistema:** Sem ela, cadastros e alterações de saldo dos clientes seriam perdidos ao fechar o programa; relaciona-se com Repositorio, Cliente, Endereco e PersistenciaException.

### CupomRepositorio
- **Pacote:** br.ufjf.dcc025.rufood.repositorio
- **Para que serve:** Gerencia a leitura e a escrita de cupons de desconto no arquivo dados/cupons.txt.
- **Por que foi criada:** Atende à necessidade de persistir os cupons vinculados a restaurantes entre execuções do sistema.
- **Importância no sistema:** Sem ela, os cupons cadastrados seriam perdidos ao encerrar a aplicação; relaciona-se com Repositorio, Cupom, TipoDesconto e PersistenciaException.

### ItemCardapioRepositorio
- **Pacote:** br.ufjf.dcc025.rufood.repositorio
- **Para que serve:** Gerencia a leitura e a escrita dos itens de cardápio no arquivo dados/itens.txt.
- **Por que foi criada:** Atende à necessidade de persistir os itens do cardápio de cada restaurante em arquivo texto.
- **Importância no sistema:** Sem ela, os itens cadastrados ou alterados no cardápio se perdem ao encerrar a aplicação; relaciona-se com Repositorio, ItemCardapio e PersistenciaException.

### PedidoRepositorio
- **Pacote:** br.ufjf.dcc025.rufood.repositorio
- **Para que serve:** Gerencia a leitura e a escrita dos pedidos no arquivo dados/pedidos.txt, incluindo entidades associadas, itens, cupom e situação.
- **Por que foi criada:** Atende à necessidade de persistir o ciclo de vida dos pedidos entre execuções do sistema.
- **Importância no sistema:** Sem ela, os pedidos e suas mudanças de situação não ficam salvos em disco; relaciona-se com Repositorio, Pedido e PersistenciaException.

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
- **Para que serve:** Gerencia o registro e a consulta de avaliações de restaurantes e motoboys e o cálculo de suas médias.
- **Por que foi criada:** Atende às regras de negócio de avaliação pós-entrega e exibição de média avaliativa.
- **Importância no sistema:** Garante que as avaliações sigam as regras do domínio e alimentem corretamente as médias; relaciona-se com Avaliacao, Avaliavel, Pedido, SituacaoPedido, AvaliacaoRepositorio, PedidoRepositorio e exceções do domínio.

### CardapioServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia as operações de negócio do cardápio dos restaurantes, como cadastro, edição, remoção, disponibilidade, prato do dia e organização por seção.
- **Por que foi criada:** Atende aos requisitos de manutenção e consulta de cardápios no sistema.
- **Importância no sistema:** Centraliza as regras de negócio sobre itens de cardápio; relaciona-se com ItemCardapio, ItemCardapioRepositorio, DadoInvalidoException e PersistenciaException.

### ClienteServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia as operações do cliente fora da montagem direta do pedido, como saldo, busca de restaurantes, verificação de disponibilidade e listagem de pedidos.
- **Por que foi criada:** Atende aos requisitos de saldo, busca e consulta de restaurantes e acompanhamento de pedidos pelo cliente.
- **Importância no sistema:** Evita regras de negócio na interface do cliente; relaciona-se com Cliente, Restaurante, Pedido, Avaliacao, Avaliavel, SituacaoPedido, repositórios e exceções do domínio.

### CupomServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia a criação, listagem, validação e cálculo de desconto de cupons de restaurantes.
- **Por que foi criada:** Atende às regras de negócio de cupons promocionais e cálculo de descontos.
- **Importância no sistema:** Garante que apenas cupons válidos sejam aplicados e que os descontos sejam calculados corretamente; relaciona-se com Cupom, TipoDesconto, CupomRepositorio, CupomInvalidoException, DadoInvalidoException e PersistenciaException.

### PedidoClienteServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia a criação de pedidos pelo cliente, cálculo de valores e descontos, débito de saldo, código de entrega e gorjeta.
- **Por que foi criada:** Atende às regras de compra, pagamento com saldo, geração de código de entrega e gorjeta ao motoboy.
- **Importância no sistema:** Centraliza o fluxo de realização de pedidos pelo cliente; relaciona-se com Pedido, ItemPedido, Cliente, Restaurante, Cupom, SituacaoPedido, serviços, repositórios e exceções do domínio.

### PedidoRestauranteServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia a consulta, aceite, recusa com estorno, avanço de situação e cálculo de valor total dos pedidos recebidos pelo restaurante.
- **Por que foi criada:** Atende às regras de atendimento de pedidos pelo restaurante, transições válidas e estorno de saldo na recusa.
- **Importância no sistema:** Garante o controle operacional dos pedidos no lado do restaurante; relaciona-se com Pedido, Cliente, SituacaoPedido, CupomServico, repositórios e exceções do domínio.

### RestauranteServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia cadastro, edição, remoção, configuração de funcionamento, contagem de pedidos em andamento e média de avaliações de restaurantes.
- **Por que foi criada:** Atende aos requisitos de administração e configuração operacional do restaurante e cálculo de sua média avaliativa.
- **Importância no sistema:** Centraliza as regras do perfil Restaurante; relaciona-se com Restaurante, Endereco, Avaliacao, SituacaoPedido, repositórios e exceções do domínio.

### UsuarioServico
- **Pacote:** br.ufjf.dcc025.rufood.servico
- **Para que serve:** Gerencia autenticação de usuários e operações de conta (cadastro, edição, remoção e unicidade de e-mail).
- **Por que foi criada:** Atende aos requisitos de acesso ao sistema e gerenciamento de contas de usuário.
- **Importância no sistema:** Garante autenticação correta e evita duplicidade de e-mail entre contas; relaciona-se com Usuario, Cliente, Restaurante, Endereco, repositórios, RestauranteServico e exceções do domínio.

### TelaCadastroUsuario
- **Pacote:** br.ufjf.dcc025.rufood.gui
- **Para que serve:** Interface gráfica Swing para cadastro de novas contas de usuário no sistema.
- **Por que foi criada:** Atende ao requisito de criação de conta pela interface gráfica.
- **Importância no sistema:** Permite o ingresso de novos usuários no sistema; relaciona-se com UsuarioServico, Endereco e exceções do domínio.

### TelaCliente
- **Pacote:** br.ufjf.dcc025.rufood.gui
- **Para que serve:** Interface gráfica Swing do perfil Cliente para acompanhar pedidos, buscar restaurantes, montar pedidos, gerenciar saldo e editar conta.
- **Por que foi criada:** Atende à interação visual do cliente delegando regras de negócio aos serviços.
- **Importância no sistema:** Reúne as funcionalidades visuais do cliente; relaciona-se com modelos e serviços do sistema.

### TelaLogin
- **Pacote:** br.ufjf.dcc025.rufood.gui
- **Para que serve:** Tela inicial de autenticação que direciona o usuário para a tela do seu perfil ou para o cadastro.
- **Por que foi criada:** Atende ao fluxo de entrada e autenticação no sistema.
- **Importância no sistema:** Porta de entrada da interface gráfica do usuário; relaciona-se com UsuarioServico, Usuario e as telas do sistema.

### TelaRestaurante
- **Pacote:** br.ufjf.dcc025.rufood.gui
- **Para que serve:** Interface gráfica Swing para o restaurante gerenciar pedidos recebidos, cardápio, cupons, funcionamento e dados da conta.
- **Por que foi criada:** Atende à interação visual específica do perfil Restaurante delegando regras de negócio aos serviços.
- **Importância no sistema:** Permite que o restaurante opere suas funcionalidades pela interface; relaciona-se com RestauranteServico, CardapioServico, CupomServico e PedidoRestauranteServico.

### Main
- **Pacote:** br.ufjf.dcc025.rufood
- **Para que serve:** Ponto de entrada da aplicação que inicia a interface gráfica do sistema.
- **Por que foi criada:** Atende à inicialização padrão da aplicação Java/Maven.
- **Importância no sistema:** Sem ela o programa não inicia; relaciona-se com TelaLogin.

## Conceitos de OO aplicados
| Conceito | Onde (arquivo:linha) | Por que foi usado |
|---|---|---|
| Herança | src/main/java/br/ufjf/dcc025/rufood/excecao/DadoInvalidoException.java:4 | Especializar RUFoodException para cada tipo de erro do sistema |
| Polimorfismo | A preencher na integração com serviços/GUI | Tratar diferentes subclasses de RUFoodException e perfis de forma uniforme |
| Classe abstrata | A preencher na classe Usuario | Definir base comum para os perfis de usuário com método abstrato de perfil |
| Interface | A preencher em Avaliavel / Repositorio | Definir contratos comuns sem acoplar a uma única hierarquia de classes |
| Coleções | A preencher nas classes com List | Armazenar conjuntos dinâmicos de itens, cupons, avaliações e pedidos |
| Tratamento de exceções | src/main/java/br/ufjf.dcc025.rufood/excecao/RUFoodException.java:4 | Propagar erros verificados de validação, regra de negócio e persistência até a GUI |
| Leitura/escrita em arquivos | A preencher nos repositórios | Persistir os dados do sistema em arquivos texto na pasta dados |
| Interface gráfica | A preencher nas telas Swing | Fornecer interação visual com o usuário usando componentes Swing |

## Diagrama de classes
[A preencher pelo grupo antes da entrega final.]
