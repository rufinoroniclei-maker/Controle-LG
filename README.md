# Controle LG

Aplicativo Android nativo para controle por infravermelho do ar-condicionado LG Dual Inverter S4NQ12JA3WF.

O projeto inclui diagnóstico do emissor IR, interface de controle, persistência de preferências e pipeline GitHub Actions para gerar APK de depuração.

> Importante: os códigos IR específicos do aparelho ainda precisam ser validados fisicamente. O app não envia comandos fictícios nem afirma que o ar recebeu um comando sem retorno (IR é unidirecional).

## Compilar

O GitHub Actions compila automaticamente em cada push para `main`. Baixe `Controle-LG-debug-apk` na seção Actions > execução concluída > Artifacts.

## Recursos

- Painel em português e tema grafite.
- Verificação de compatibilidade com `ConsumerIrManager`.
- Interface para energia, temperatura, modo, ventilação, swing e sleep.
- Rotinas e preferências locais.
- Consumo e custo estimados, nunca apresentados como telemetria real.
- Temperatura ambiente externa opcional; sem sensor pareado, o app informa indisponibilidade.

## Compatibilidade

Android 8.0+; emissor infravermelho integrado obrigatório para transmitir. O protocolo e os códigos do modelo devem ser confirmados antes do controle real.
