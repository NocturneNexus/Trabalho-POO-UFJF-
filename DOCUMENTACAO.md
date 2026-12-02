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
- **Pacote:** main.java.br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que o código de entrega informado não confere com o código do pedido.
- **Por que foi criada:** Atende à necessidade de bloquear o encerramento da entrega quando o código informado está incorreto.
- **Importância no sistema:** Impede a conclusão indevida de entregas com código inválido e permite informar o erro ao usuário; relaciona-se com RUFoodException, serviços e telas.

### CupomInvalidoException
- **Pacote:** main.java.br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que um cupom não existe, está vencido ou pertence a outro restaurante.
- **Por que foi criada:** Atende à exigência de validar cupons apenas do restaurante emissor e dentro do prazo de validade.
- **Importância no sistema:** Evita que cupons expirados ou de outros estabelecimentos sejam aplicados; relaciona-se com RUFoodException, serviços e telas.

### DadoInvalidoException
- **Pacote:** main.java.br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que dados de entrada não atendem às regras de validação do sistema.
- **Por que foi criada:** Atende à necessidade de validar campos obrigatórios, nomes, documentos, preços, quantidades e demais entradas.
- **Importância no sistema:** Garante a integridade das informações recebidas e orienta o usuário na correção; relaciona-se com RUFoodException, modelo, serviços e telas.

### PersistenciaException
- **Pacote:** main.java.br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza falhas durante operações de leitura ou escrita de dados em arquivo.
- **Por que foi criada:** Atende à necessidade de padronizar o tratamento de erros de entrada e saída na persistência em arquivos texto.
- **Importância no sistema:** Evita falhas silenciosas ou exceções de I/O sem tratamento adequado nas camadas superiores; relaciona-se com RUFoodException, repositórios, serviços e telas.

### RestauranteIndisponivelException
- **Pacote:** main.java.br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que o restaurante está fechado ou atingiu o limite de pedidos em andamento.
- **Por que foi criada:** Atende à regra de que restaurantes fechados ou no limite não podem receber novos pedidos.
- **Importância no sistema:** Protege a capacidade operacional do restaurante e bloqueia compras inválidas; relaciona-se com RUFoodException, serviços e telas.

### RUFoodException
- **Pacote:** main.java.br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Funciona como exceção base verificada para os erros de regra de negócio e persistência do RUFood.
- **Por que foi criada:** Atende à necessidade de agrupar todas as exceções verificadas do domínio sob uma mesma superclasse.
- **Importância no sistema:** Permite o tratamento padronizado e específico das falhas recuperáveis do sistema; relaciona-se com as subclasses de excecao, serviços e telas.

### SaldoInsuficienteException
- **Pacote:** main.java.br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que o saldo do cliente é menor do que o valor necessário para a operação.
- **Por que foi criada:** Atende à regra de pagamento exclusivamente pelo saldo no aplicativo, impedindo compra sem crédito suficiente.
- **Importância no sistema:** Impede débitos acima do saldo disponível e avisa o cliente na interface; relaciona-se com RUFoodException, serviços e telas.

### SituacaoInvalidaException
- **Pacote:** main.java.br.ufjf.dcc025.rufood.excecao
- **Para que serve:** Sinaliza que uma transição de situação do pedido não é permitida.
- **Por que foi criada:** Atende à regra de bloquear mudanças fora da sequência válida do ciclo de vida do pedido.
- **Importância no sistema:** Garante a consistência dos estados do pedido entre restaurante, cliente e motoboy; relaciona-se com RUFoodException, serviços e telas.

### SituacaoPedido
- **Pacote:** main.java.br.ufjf.dcc025.rufood.enums
- **Para que serve:** Representa os estados possíveis do ciclo de vida de um pedido no sistema.
- **Por que foi criada:** Atende à padronização única dos estados do pedido entre os três módulos do trabalho.
- **Importância no sistema:** Sem ela, o fluxo de aceite, preparo, entrega, conclusão ou recusa não teria estados padronizados; relaciona-se com Pedido, serviços e telas.

### TipoDesconto
- **Pacote:** main.java.br.ufjf.dcc025.rufood.enums
- **Para que serve:** Define se um cupom aplica desconto em valor fixo ou em percentual.
- **Por que foi criada:** Atende ao requisito de oferecer cupons de desconto por valor fixo ou percentual.
- **Importância no sistema:** Permite diferenciar a regra de cálculo de desconto dos cupons; relaciona-se com Cupom, serviços e telas.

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