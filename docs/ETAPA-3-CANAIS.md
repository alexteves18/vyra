# Etapa 3: categorias, canais, favoritos e pesquisa

## Estrutura
- `core-data`: pedidos à API (categorias e canais), leitura em streaming, cache e favoritos
- `feature-live`: ecrãs e lógica (partilhados entre telemóvel e TV)
- `core-ui`: tema e componentes (carregamento, mensagens, foco)

## Como poupa pedidos ao servidor
- Faz só 2 pedidos (categorias e canais) e calcula tudo localmente (contagens, agrupamento, pesquisa).
- Guarda uma cópia no telemóvel (6 horas). Ao reabrir a app não volta a descarregar.
- Botão Atualizar força nova descarga. Sem ligação, mostra os dados guardados com aviso.
- Ao terminar sessão, a cópia de canais é apagada. Os favoritos ficam guardados por conta.

## Como testar
1. Canais: aparecem Favoritos, Todos os canais e as categorias, com a contagem.
2. Toca numa categoria: vês logótipo, nome e categoria. Volta atrás para mudar de categoria.
3. Toca no coração de um canal: adiciona aos favoritos. Toca outra vez: remove.
4. Favoritos: mostra os canais guardados. Sem nenhum, aparece a mensagem de lista vazia.
5. Pesquisa: escreve parte do nome (sem acentos funciona). Sem resultados, aparece aviso.
6. Modo avião + Atualizar: mantém os dados e mostra o aviso. Num arranque sem dados guardados, aparece o erro com Tentar novamente.
7. Tocar num canal mostra apenas um aviso: a reprodução vem na próxima etapa.

## TV
- Canais: categorias à esquerda, canais à direita. Mover o foco entre categorias muda a lista.
- Seta direita na lista de canais chega ao coração de cada canal.
