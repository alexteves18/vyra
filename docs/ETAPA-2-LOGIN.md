# Etapa 2: login e autenticação (Xtream Codes)

## Arquitetura
- `core-data`: comunicação com a API, modelos, armazenamento cifrado, repositório (sem interface)
- `feature-auth`: ecrã de login, ecrã de conta, ViewModel e estados (partilhado telemóvel/TV)
- `core-ui`: tema e componentes visuais (inalterado, só ganhou o ecrã de carregamento)
- `app-mobile` e `app-tv`: apenas montam a navegação

## Segurança
- Palavra-passe guardada cifrada (AES-256-GCM, chave no Android Keystore). Nunca em texto simples.
- Nenhuma credencial no código nem no GitHub. Introduz sempre os dados na própria app.
- O objeto Credentials mascara a palavra-passe em qualquer log.
- A app pede HTTPS apenas como aviso: muitos servidores só suportam http://, por isso está permitido.

## Como testar
1. Compila (Actions, Compilar APK) e instala o `Vyra-telemovel.apk`.
2. Abre a app, preenche servidor, utilizador e palavra-passe do teu serviço autorizado.
3. Testa também erros: endereço inválido, palavra-passe errada, sem internet.
4. Em Definições vês os dados da conta e podes terminar sessão.
