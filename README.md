# Terminal Widgets

Widgets de tela inicial no estilo terminal, combinando com o Terminal Launcher:
**relógio, bateria, clima e agenda**, com os mesmos 30 temas do launcher
(nord, dracula, gruvbox, tokyo, solarized, matrix, amber, rose, ocean, paper,
catppuccin, onedark, monokai, synthwave, forest, sunset, coffee, ice, lavender,
mint, oled, abismo, violeta, neon, brasa, sangue, turquesa, ouro, mono, lima).

## Como usar

1. Instale o APK e abra o app uma vez.
2. Toque em **Liberar calendário e localização** (agenda e clima).
3. Escolha o tema na lista — os widgets já colocados mudam na hora.
4. Na tela inicial, segure um espaço vazio → **Widgets** → **Terminal Widgets**
   e arraste o que quiser: Relógio, Bateria, Clima ou Agenda.

## Detalhes

- Pacote: `com.wpcapucho.terminalwidgets` · Android 8.0+ (minSdk 26)
- Sem dependências de terceiros: só o framework do Android (Java).
- Relógio usa o `TextClock` do sistema (atualiza a cada minuto sozinho).
- Bateria mostra porcentagem, barrinha `[#####-----]` e estado.
- Clima usa a API pública e gratuita [Open-Meteo](https://open-meteo.com)
  (sem chave), com a localização aproximada do aparelho, atualizando a cada hora.
- Agenda mostra o próximo compromisso dos próximos 7 dias do calendário do aparelho.
- Permissões pedidas só dentro do app, ao tocar no botão: calendário (agenda)
  e localização aproximada (clima). Nenhum dado sai do aparelho além da
  coordenada aproximada enviada ao Open-Meteo para buscar o clima.

## Compilar

Push na `main` dispara a automação **Gerar APK (Android)** no GitHub Actions;
o APK de teste fica em **Artifacts** (`terminal-widgets-debug`).
Release assinado: configurar os segredos `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`,
`KEY_ALIAS` e `KEY_PASSWORD` (mesmo padrão dos outros projetos) — nenhuma
senha fica no código.

## Estado

v1.0.0 — primeira versão, ainda sem teste em aparelho físico.
Licença: a definir pela autora antes da publicação.

## Designs (v1.1.0)

Além dos temas, cada widget tem 3 designs, escolhidos dentro do app:

- **prompt** — cara de terminal de verdade: `user@phone:~$ weather`, valor grande e detalhes (sensação, umidade, vento, mín/máx e chuva no clima; até 4 compromissos na agenda).
- **clássico** — o visual original, `$ comando` e valor.
- **compacto** — menor, para widgets pequenos.
