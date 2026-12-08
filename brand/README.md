# Marca Vyra

Conceito: cinema escuro, luz violeta. Fundo quase preto, o conteúdo em destaque,
e o violeta só onde há foco, ação ou seleção.

## Cores
| Token | Hex |
|---|---|
| Fundo | #0B0F1A |
| Superfície | #141A2B |
| Superfície elevada | #1C2438 |
| Primária | #7C5CFF |
| Primária suave | #A895FF |
| Texto principal | #F5F7FF |
| Texto secundário | #8B93A7 |
| Erro | #FF5C7A |
| Direto (live) | #FF4D6A |
| Contorno | #2A3350 |

## Tipografia
Inter (Regular, Medium, SemiBold, Bold). Licença SIL OFL em `INTER-LICENSE.txt`.

## Ficheiros
- `vyra-logo.svg`: logótipo horizontal (símbolo + "vyra")
- `vyra-symbol.svg`: símbolo isolado
- `vyra-icon.svg`: ícone da app (1024)
- `vyra-tv-banner.svg`: banner Android TV
- `play-store/vyra-icon-512.png`: ícone para a Google Play

## Onde usar no projeto
- Tema: `core-ui/.../theme/` (uma só vez, usado pelas duas apps)
- Ícones: `app-mobile/.../res` e `app-tv/.../res`
- No AndroidManifest de cada app: `android:icon="@mipmap/ic_launcher"` e
  `android:roundIcon="@mipmap/ic_launcher_round"`
- No AndroidManifest da TV, na tag application: `android:banner="@drawable/tv_banner"`
- Uso do tema: `VyraTheme(formFactor = FormFactor.Tv) { ... }` na TV e
  `VyraTheme(formFactor = FormFactor.Mobile) { ... }` no telemóvel
- Requisito: Compose BOM 2024.06 ou superior (Material 3 com surfaceContainer)
