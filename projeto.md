# CatálogoZap — Visão Funcional do Projeto

## O que é o CatálogoZap?

O **CatálogoZap** (`catalogozap.app.br`) é um catálogo digital online feito para pequenos negócios e autônomos que vendem pelo WhatsApp.

Em vez de o lojista ficar enviando dezenas de fotos soltas, respondendo preço um por um e somando pedidos na calculadora, ele compartilha **um único link da sua loja**. O cliente escolhe os produtos com calma, monta a sacola e envia o pedido já organizado, calculado e pronto no WhatsApp do vendedor — **sem comissão por venda** e sem o cliente precisar baixar aplicativo nem criar senha.

---

## Para quem é?

- Docerias, confeitarias, hamburguerias, marmitarias e cafés
- Lojas de bairro, roupas, cosméticos, semijoias e presentes
- Revendedores e empreendedores locais que atendem pelo Instagram e WhatsApp

---

## Fluxo do Cliente (Quem Compra)

A experiência foi pensada para funcionar rápido no celular e no computador, sem cadastro e sem atrito.

```mermaid
flowchart LR
    A["1. Abre o link da loja<br/>(Instagram ou WhatsApp)"] --> B["2. Navega no catálogo<br/>(busca e categorias)"]
    B --> C["3. Monta a sacola<br/>(quantidades e observações)"]
    C --> D["4. Informa entrega<br/>e pagamento"]
    D --> E["5. Pedido registrado<br/>(#1001)"]
    E --> F["6. Copia o Pix<br/>(se escolher Pix)"]
    F --> G["7. Envia pedido pronto<br/>no WhatsApp da loja"]
```

### Passo a passo de uma compra

1. **Acesso instantâneo:** o cliente clica no link da loja (ex.: `catalogozap.app.br/loja/doceria-demo`) e já vê o nome, a logo, se a loja está **Aberta** ou **Fechada**, o valor da entrega e se aceita Pix.
2. **Descoberta rápida:** pode filtrar pelos botões de categoria (ex.: *Bolos de Pote*, *Brownies*, *Bebidas*) ou digitar na busca para achar um item na hora.
3. **Escolha fácil:**
   - Pode clicar em **+ Adicionar** direto no card do produto e ajustar a quantidade ali mesmo (`- 1 +`).
   - Ou abrir o produto para ver a foto maior, ler a descrição e escrever uma observação (ex.: *"sem cebola"*, *"colocar colherzinha"*).
4. **Fechamento da sacola:**
   - Escolhe entre **Entrega** (soma automaticamente a taxa de entrega da loja) ou **Retirada na loja** (sem taxa).
   - Preenche nome, endereço (quando for entrega) e forma de pagamento (**Pix**, **Cartão na entrega** ou **Dinheiro**, podendo informar para quanto precisa de troco).
5. **Confirmação e envio:**
   - O sistema gera um número de pedido (ex.: `#1001`) e salva tudo no painel do lojista.
   - Se o cliente escolheu **Pix**, aparece na tela o **Passo 1: Copiar código Pix** já com o valor exato do pedido para pagar no app do banco e mandar o comprovante.
   - Em seguida, no **Passo 2**, o cliente clica em **"Enviar pedido no WhatsApp"**, que abre a conversa com a loja trazendo a mensagem completa e formatada (itens, observações, endereço, pagamento e total).

---

## Fluxo do Lojista (Quem Vende)

1. **Criação da loja em 1 minuto:** informa nome, e-mail, senha, nome da loja e número do WhatsApp. O link público da vitrine já nasce pronto.
2. **Personalização da marca:** no menu **Configurações**, o lojista define descrição, envia a logo (otimizada automaticamente), escolhe a **cor principal** (toda a vitrine muda para a cor da loja), configura taxa de entrega, chave Pix e liga/desliga o status **Aberta / Fechada** com um clique.
3. **Gestão do catálogo:**
   - Cria e ordena **Categorias**.
   - Cadastra **Produtos** com foto, descrição e preço.
   - Pode pausar um item que acabou no dia com um clique (ele some da vitrine sem precisar apagar o cadastro).
4. **Acompanhamento de vendas:**
   - No **Dashboard**, acompanha pedidos do dia, faturamento de hoje, faturamento do mês, ticket médio e quantos produtos estão ativos, além de um botão rápido para **Copiar link da loja**.
   - Na tela de **Pedidos**, visualiza cada pedido recebido com os itens e atualiza a etapa: **Novo → Confirmado → Entregue** (ou **Cancelado**).
5. **Divulgação pronta:** ao compartilhar o link da loja em domínio próprio no WhatsApp, o link aparece com cartão de pré-visualização exibindo nome, descrição e logo da loja.

---

## Modelo de Planos

| Recurso | Plano Grátis | Plano Pro (R$ 59,99/mês ou R$ 599,99/ano) |
| :--- | :---: | :---: |
| Vitrine online com link próprio | Sim | Sim |
| Pedidos ilimitados no WhatsApp | Sim | Sim |
| Pix Copia e Cola no valor exato | Sim | Sim |
| Limite de produtos cadastrados | Até 10 produtos | Ilimitado |
| Dashboard financeiro | Bloqueado | Completo |
| Rodapé "Feito com CatálogoZap" | Sim (divulgação orgânica) | Removido |
| Aviso de renovação | — | Alerta 5 dias antes de vencer |

---

## Como está o projeto hoje (Status Atual)

O MVP funcional já está **construído e rodando de ponta a ponta**:

- [x] **Página inicial de apresentação** com proposta de valor, planos e acesso à loja de demonstração.
- [x] **Cadastro e login de lojistas**, com separação total entre lojas (cada lojista acessa apenas os próprios dados).
- [x] **Vitrine pública responsiva** (3 cards por linha no computador, 2 no tablet e lista compacta no celular), cor dinâmica da loja, busca, filtro por categoria e botão inteligente `+ Adicionar` / `- 1 +`.
- [x] **Sacola e fechamento completo**, com cálculo automático de entrega/retirada, troco, **Pix Copia e Cola** e mensagem formatada pronta para o WhatsApp.
- [x] **Painel completo do lojista:** Dashboard de vendas, gestão de Pedidos com controle de status, cadastro de Categorias, cadastro de Produtos com busca e paginação, e Configurações da loja.
- [x] **Envio de fotos otimizado automaticamente** (logo e fotos de produto já são ajustadas para ficarem leves no celular e compatíveis com prévia do WhatsApp).
- [x] **Pré-visualização de link para WhatsApp** pronta para exibir nome, descrição e logo quando publicado em domínio próprio.
- [x] **Loja de demonstração pronta** (**Doceria da Ana**, em `/loja/doceria-demo`) para apresentar o produto a potenciais clientes.

---

## Próximos Passos Sugeridos (Evolução do Produto)

Itens planejados para deixar o produto ainda mais completo conforme entrarem os primeiros clientes:

1. **Validação guiada da Chave Pix:** seletor de tipo de chave (Celular, CPF, CNPJ, E-mail ou Aleatória) com formatação automática para evitar qualquer erro de digitação do lojista.
2. **Variações e adicionais de produto:** opções como tamanho (P/M/G), sabor, borda recheada ou complementos pagos.
3. **Cupons de desconto:** códigos promocionais (ex.: `PRIMEIRACOMPRA`) para o lojista atrair clientes no Instagram.
4. **Horário automático de funcionamento:** abrir e fechar a loja sozinho conforme dias e horários configurados.
5. **Assinatura automática do Plano Pro:** cobrança recorrente integrada para o lojista fazer upgrade sozinho dentro do painel.
6. **Publicação em domínio próprio com HTTPS:** disponibilizar o sistema na internet para uso real com os primeiros lojistas e prévia completa no WhatsApp.
