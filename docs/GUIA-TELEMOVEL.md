# Guia: gerir a Vyra só com o telemóvel

Tudo é feito no browser do telemóvel, em github.com. Se não vires alguns menus,
abre o menu do browser e ativa "Site para computador".

## Estrutura do projeto
- `core-ui/`: tema Vyra, componentes e navegação partilhados
- `app-mobile/`: app para telemóveis
- `app-tv/`: app para Android TV
- `brand/`: logótipos e ícones originais
- `.github/workflows/`: automatismos (compilar e descompactar)
- `docs/`: esta documentação

## Primeira vez (só se faz uma vez)

1. Atualizar o "Unpack"
   - No repositório, abre `.github/workflows/unpack.yml`, toca no lápis (Edit).
   - Apaga tudo e cola o conteúdo de `docs/workflows/unpack.yml` (está neste zip).
   - Toca em "Commit changes".
2. Criar o "Compilar APK"
   - Toca em Add file, depois Create new file.
   - No nome escreve `.github/workflows/build-apk.yml`
   - Cola o conteúdo de `docs/workflows/build-apk.yml` e faz Commit.
3. Carregar o projeto
   - Add file, Upload files, escolhe o `vyra-skeleton.zip` e faz Commit.
4. Descompactar
   - Separador Actions, escolhe "Unpack", Run workflow.
   - Espera cerca de 1 minuto. As pastas aparecem no repositório.
5. Compilar
   - Actions, "Compilar APK", Run workflow.
   - A primeira vez demora 6 a 10 minutos. As seguintes são mais rápidas.

## Descarregar e instalar
1. No repositório, abre Releases (lado direito, ou separador "Releases").
2. Abre a versão mais recente ("Vyra build N").
3. Em Assets, toca em `Vyra-telemovel.apk` para descarregar.
4. Abre o ficheiro e permite "instalar apps desconhecidas" para o browser, quando o Android pedir.
5. As atualizações instalam por cima, sem perder nada.

TV: `Vyra-tv.apk` instala-se na box ou TV com Android TV. Opções: a app gratuita
"Downloader" (introduz o endereço do ficheiro em Releases) ou uma pen USB.

## Alterar um ficheiro
1. Abre o ficheiro no repositório e toca no lápis.
2. Faz a alteração e toca em "Commit changes".
3. A compilação arranca sozinha (Actions). Quando acabar, há um novo build em Releases.

## Se a compilação falhar (cruz vermelha em Actions)
1. Actions, abre a execução com a cruz vermelha.
2. Abre o passo "Compilar telemóvel e TV".
3. Copia as últimas 40 linhas do texto e cola-me na conversa. Eu corrijo e dou-te o ficheiro certo.

## Notas
- O descompactar (Unpack) não dispara a compilação automática: depois dele, corre o "Compilar APK" à mão.
- A chave de assinatura incluída é só de testes (permite atualizar sem desinstalar). Para a Google Play criaremos uma chave própria e secreta.
