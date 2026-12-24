package com.ggmapper.pro

import android.view.KeyEvent

/** Starter control catalog. Coordinates are normalized placeholders and must be calibrated to the player's HUD. */
data class GameControl(val name: String, val keyLabel: String, val keyCode: Int, val x: Float, val y: Float, val group: String)

object FreeFireControls {
    // WASD is handled as a continuous experimental joystick gesture by the accessibility service.
    val all = listOf(
        GameControl("Atirar", "J", KeyEvent.KEYCODE_J, .91f, .79f, "Combate"),
        GameControl("Mirar / abrir mira", "K", KeyEvent.KEYCODE_K, .82f, .56f, "Combate"),
        GameControl("Recarregar", "R", KeyEvent.KEYCODE_R, .88f, .66f, "Combate"),
        GameControl("Trocar arma 1", "1", KeyEvent.KEYCODE_1, .78f, .88f, "Combate"),
        GameControl("Trocar arma 2", "2", KeyEvent.KEYCODE_2, .84f, .88f, "Combate"),
        GameControl("Trocar arma 3", "3", KeyEvent.KEYCODE_3, .90f, .88f, "Combate"),
        GameControl("Granada", "G", KeyEvent.KEYCODE_G, .73f, .72f, "Combate"),
        GameControl("Parede de gel", "4", KeyEvent.KEYCODE_4, .68f, .83f, "Combate"),
        GameControl("Pular", "Espaço", KeyEvent.KEYCODE_SPACE, .94f, .61f, "Movimento"),
        GameControl("Agachar", "C", KeyEvent.KEYCODE_C, .86f, .73f, "Movimento"),
        GameControl("Deitar", "Z", KeyEvent.KEYCODE_Z, .80f, .73f, "Movimento"),
        GameControl("Correr", "Shift", KeyEvent.KEYCODE_SHIFT_LEFT, .22f, .80f, "Movimento"),
        GameControl("Interagir / entrar", "F", KeyEvent.KEYCODE_F, .70f, .62f, "Interação"),
        GameControl("Pegar item", "E", KeyEvent.KEYCODE_E, .67f, .55f, "Interação"),
        GameControl("Mochila", "B", KeyEvent.KEYCODE_B, .96f, .20f, "Interface"),
        GameControl("Mapa", "M", KeyEvent.KEYCODE_M, .06f, .08f, "Interface"),
        GameControl("Kit médico", "H", KeyEvent.KEYCODE_H, .92f, .48f, "Itens"),
        GameControl("Item / habilidade", "Q", KeyEvent.KEYCODE_Q, .78f, .48f, "Itens"),
        GameControl("Slot rápido", "5", KeyEvent.KEYCODE_5, .73f, .88f, "Itens"),
        GameControl("Sair / fechar", "Esc", KeyEvent.KEYCODE_ESCAPE, .98f, .05f, "Interface")
    )
}
