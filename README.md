# PokePilot AI — Projeto Android Nativo (MVP)

Este pacote contém a base real em **Kotlin** para transformar o PokePilot AI em um **APK de verdade**:

## O que mudou nesta versão (pedido do usuário)
1. **Bolha Flutuante real fora do app (`SYSTEM_ALERT_WINDOW`):** continua aparecendo mesmo depois que você sai do app e abre o emulador do Pokémon FireRed.
2. **Bolha some ao ativar:** quando você toca nela, a bolha desaparece imediatamente e entra apenas a **trava transparente (100% nítida)** + o **Kill Switch vermelho**.
3. **Toques com sentido (`GeminiVisionClient.kt`):** em vez de clicar aleatório, a IA recebe a tela (com *blackout* preto em cima do Kill Switch), analisa o jogo e devolve o botão lógico (`CIMA`, `BAIXO`, `ESQUERDA`, `DIREITA`, `A`, `B`, `START`, `SELECT`) + o motivo.

## Como compilar o APK
1. Abra a pasta `pokepilot-android` no **Android Studio** (ou suba para um repositório no GitHub com workflow Gradle/GitHub Actions).
2. Configure o `minSdk = 26` e `targetSdk = 34` no `build.gradle.kts`.
3. Gere o APK (**Build > Build APK(s)**) e instale no celular.
4. No app: conceda a permissão de **Bolha Flutuante**, ative o **Serviço de Acessibilidade**, cole sua **Gemini API Key** e toque em **Lançar Bolha Flutuante**.
5. Abra o emulador do **Pokémon FireRed** e toque na bolha!
