# p3TV 📺

Canais de TV ao vivo no **Fire TV Stick** e no **Android** (celular e
tablet), com interface feita para o controle remoto mais simples:
o item selecionado fica **laranja, grande, com ▶** — impossível se perder.

## Baixar

Pegue o APK mais recente na página de **Releases** deste repositório
e instale:

- **Fire TV Stick**: instale com o app Downloader, Send Files to TV ou `adb`.
- **Android**: abra o APK no celular/tablet e permita a instalação.
  Funciona em Android 5.1 ou mais novo; a tela fica deitada.

## O que ele faz

- Categorias/países à esquerda, canais à direita; **↑ ↓ já escolhe**,
  **→** vai para os canais, **←** volta, **OK** assiste.
- **Lembra o último país** ao reabrir.
- **Configurações**: idioma **Português / English / Español**.
- **Listas de canais** (só 1 ativa por vez): a padrão é a
  [Free-TV](https://github.com/Free-TV/IPTV); também vêm listas
  gratuitas do [iptv-org](https://github.com/iptv-org/iptv)
  (Brasil, Português, Espanhol e Mundo todo).
- **Cadastrar lista própria**: cole nome + endereço de qualquer
  playlist M3U.
- As listas são baixadas de novo a cada abertura (atualizam sozinhas);
  sem internet, usa a última cópia salva no aparelho.
- **Vídeo sem cortar**: o player ajusta o quadro inteiro na tela;
  **← →** durante o vídeo alterna ajustar/preencher.
- Busca, favoritos e layout compacto no celular.
- **Guia de programação** em tela separada (botão 📅 Guia): o que está
  passando agora e depois no canal selecionado.
- **Reconecta sozinho** se o canal cair e, se não der, explica o motivo.
- **Timer para desligar** no player (botão Menu: 15/30/60/90 min).
- Avisa quando sai **versão nova** aqui no GitHub.
- Menu de cima com **ícones** (📅 Guia, ★ Favoritar, ↻ Atualizar,
  ⚙ Configurações) e botão **ℹ Sobre** com a versão e o endereço
  deste repositório: github.com/pedropaulonet/p3tv

## Controle remoto

| Tecla | Ação |
|---|---|
| ↑ ↓ | Escolher categoria ou canal |
| → / ← | Ir para os canais / voltar |
| OK | Assistir / pausar |
| ↑ ↓ no player | Canal anterior / próximo |
| ← → no player | Ajustar (sem cortar) / preencher |
| Menu | Favoritar (na lista) / timer para desligar (no player) |
| Guia | Programação do canal selecionado |
| Voltar | Voltar / sair do player |

## Compilar

O GitHub Actions compila o APK a cada push na `main`
(aba **Actions** → artefato `p3tv-apk`) e publica na **Release**
quando você cria uma tag `v*` (ex.: `v3.2`).

Localmente: abra no Android Studio ou rode `./build-manual.sh`
(precisa do Android SDK com plataforma 35 e build-tools 35).
minSdk 21 (Android 5.1), targetSdk 35, sem bibliotecas externas.

> Para o APK compilado no GitHub atualizar por cima das versões
> anteriores, cadastre o segredo `KEYSTORE_BASE64` no repositório
> (Settings → Secrets and variables → Actions) com a chave de
> assinatura em base64. Sem ele, o Actions gera uma chave de teste.

## Aviso

O p3TV é um player. As listas padrão são públicas e gratuitas
(Free-TV e iptv-org); os canais, nomes e logotipos pertencem aos
seus respectivos donos, e nem todos os canais estão sempre no ar.
Use apenas listas que você tem o direito de assistir.

## Licença

[MIT](LICENSE)
