# GG MAPPER PRO — versão 0.8.0

Projeto Android experimental em Kotlin + Jetpack Compose.

## Incluído
- Detecção de dispositivos de entrada enquanto o app está em foco.
- Monitor de eventos de teclado e mouse dentro do próprio app.
- Editor visual que salva posições normalizadas dos controles localmente.
- Serviço opcional de acessibilidade para enviar toques simples em posições configuradas.
- WASD experimental com combinações simultâneas e diagonais normalizadas.
- Configuração local das ações dos botões esquerdo e direito do mouse.
- Monitor de deslocamento relativo ΔX/ΔY e sensibilidade local de 0,5x a 3,0x.

## Limitações
- Esta versão é experimental e ainda precisa ser compilada e testada em aparelho físico.
- Coordenadas iniciais precisam ser calibradas ao HUD e à resolução do jogador.
- Ações de mouse são apenas monitoradas enquanto o aplicativo está em foco; não são encaminhadas ao Free Fire.
- Mira pelo movimento do mouse não está implementada.
- O serviço de acessibilidade exige ativação manual e consentimento explícito nas configurações Android.
- Não inclui anti-ban, wallhack, localização de oponentes ou bypass de anti-cheat.

## Compilar
Abra a pasta `gg-mapper-pro` no Android Studio ou use o workflow GitHub Actions deste repositório. O APK de depuração, se a compilação passar, será publicado como artefato do workflow.

## Privacidade
Perfis e posições ficam localmente em SharedPreferences. Revise as políticas Android e Google Play antes de distribuir.
