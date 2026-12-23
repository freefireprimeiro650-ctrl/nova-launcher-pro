# NOVA Craft Launcher (MVP)

Launcher Android para Minecraft Java Edition, identidade visual própria (tema escuro roxo/azul).
Inspirado na experiência de PojavLauncher/Zalith/Brasil Launcher, sem copiar código deles neste MVP.

## O que já funciona de verdade
- Lista oficial de versões (manifesto Mojang) + versões em destaque 1.8.9 → 1.21.x, snapshots e antigas
- Download oficial da versão: cliente, bibliotecas e índice de assets, com SHA-1 conferido
- Java correto por versão (8 / 17 / 21) identificado e mostrado
- Perfis por versão+loader (Vanilla/Fabric/Quilt/Forge/NeoForge)
- Gerenciador de mods: importar .jar (SAF), ativar/desativar (.disabled), excluir,
  detectar loader/nome/versão lendo fabric.mod.json / quilt.mod.json / mods.toml,
  avisar incompatibilidade de loader
- Exportar/importar modpack do perfil em .zip (com proteção zip-slip)
- CurseForge: busca real via API oficial com a SUA chave (console.curseforge.com);
  sem chave, nenhuma biblioteca falsa é mostrada
- Editor de controles arrastar-e-soltar com perfis (Sobrevivência/PvP/Construção/Exploração),
  tamanho, transparência, sensibilidade X/Y, exportar layout em JSON
- Desempenho: Economia/Equilibrado/Máximo, RAM, render distance, escala de resolução,
  limite de FPS, configuração automática por hardware (pensado p/ Galaxy A16 5G Exynos/Mali)
- Arquivos: uso de armazenamento, mundos, backup .zip, limpar cache sem apagar mundos
- Diagnóstico em português: aparelho, RAM, bateria, arquivos, mods incompatíveis,
  verificação SHA-1, copiar relatório
- Login Microsoft: fluxo oficial device-code (exige seu Client ID Azure gratuito)

## Pendente (identificado no app, nada simulado)
- **Motor de execução do jogo** (JRE ARM64 + LWJGL + tradução OpenGL/Vulkan).
  É a peça gigante dos launchers (núcleo aberto Pojav/Zalith, GPL-3.0): integrar
  esse núcleo respeitando a licença é a próxima etapa. Hoje há importação de
  pacote de runtime e o botão Jogar diz exatamente o que falta.
- Instaladores Forge/NeoForge/Fabric automáticos (mods manuais já funcionam)
- Troca final de token Microsoft + verificação de posse (depende do motor)
- Mapeamento de teclado/mouse/controle dentro do jogo (depende do motor)
- Assets individuais do jogo (baixam na 1ª execução do motor)
- Interface em Kotlin/Jetpack Compose: o MVP foi compilado em Java/Android Views
  para gerar APK real sem Gradle neste ambiente; a estrutura (core separado)
  permite migrar a UI sem reescrever a lógica.

## Compilar
Pré-requisitos: JDK 17, android.jar (API 34), build-tools 34 (aapt2/d8/zipalign/apksigner).
Coloque em ./tools (jdk-*/, android-34/android.jar, android-14/) ou defina
JAVA_HOME, ANDROID_JAR, BUILD_TOOLS. Depois: ./build.sh
Saída: build/nova-craft-launcher.apk (assinado, verificado com apksigner).

## Testes
tests/TestCore.java — mapa de Java por versão e parser de mods (JVM).
Compilar: javac -d /tmp/t src/com/nova/craftlauncher/core/*.java tests/TestCore.java
Rodar: java -cp /tmp/t TestCore  → "TESTS OK"

## Legal
Sem arquivos proprietários do Minecraft embutidos. Downloads só das fontes
oficiais da Mojang. Jogar exige conta Microsoft com Minecraft Java comprado.
CurseForge só via API oficial com chave do usuário, respeitando os autores.

## NOVA Launcher Pro (23/12/2026)
Evolução do NOVA Craft com biblioteca de jogos (versões por finalidade + jogos instalados no aparelho, abrindo de verdade), perfis de desempenho pensados pro Galaxy A16 5G (Mali-G68) e compilação automática do APK no GitHub Actions. Ideias validadas com ChatGPT. Limite honesto: o motor de execução do Minecraft (JRE ARM64 + tradução OpenGL) continua pendente; o botão Jogar lista o que falta, sem simular.
