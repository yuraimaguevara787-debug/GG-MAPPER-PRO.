package com.ggmapper.pro

import android.hardware.input.InputManager
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF101014)
private val Panel = Color(0xFF1B1B22)
private val Red = Color(0xFFF12B36)
private val White = Color(0xFFF4F4F6)

class MainActivity : ComponentActivity(), InputManager.InputDeviceListener {
    private val devices = mutableStateListOf<String>()
    private val events = mutableStateListOf<String>()
    private var mouseStatus by mutableStateOf("Aguardando movimento do mouse")
    private var mouseDeltaStatus by mutableStateOf("ΔX: 0  •  ΔY: 0")
    private var lastMouseX: Float? = null
    private var lastMouseY: Float? = null
    private lateinit var inputManager: InputManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        inputManager = getSystemService(INPUT_SERVICE) as InputManager
        inputManager.registerInputDeviceListener(this, null)
        refreshDevices()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Red, background = Bg, surface = Panel)) {
                Dashboard(devices = devices, events = events, mouseStatus = mouseStatus, mouseDeltaStatus = mouseDeltaStatus, onSetupTouch = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
            }
        }
    }

    override fun onDestroy() {
        if (::inputManager.isInitialized) inputManager.unregisterInputDeviceListener(this)
        super.onDestroy()
    }

    private fun refreshDevices() {
        devices.clear()
        InputDevice.getDeviceIds().forEach { id ->
            val device = InputDevice.getDevice(id) ?: return@forEach
            val kinds = buildList {
                if (device.supportsSource(InputDevice.SOURCE_KEYBOARD)) add("teclado")
                if (device.supportsSource(InputDevice.SOURCE_MOUSE)) add("mouse")
                if (device.supportsSource(InputDevice.SOURCE_GAMEPAD)) add("gamepad")
            }.ifEmpty { listOf("entrada") }.joinToString(", ")
            devices.add("${device.name} • $kinds • ID $id")
        }
        if (devices.isEmpty()) devices.add("Nenhum dispositivo externo detectado")
    }

    private fun addEvent(value: String) {
        events.add(0, value)
        while (events.size > 12) events.removeAt(events.lastIndex)
    }

    override fun onInputDeviceAdded(deviceId: Int) { refreshDevices(); addEvent("Dispositivo conectado • ID $deviceId") }
    override fun onInputDeviceRemoved(deviceId: Int) { refreshDevices(); addEvent("Dispositivo desconectado • ID $deviceId") }
    override fun onInputDeviceChanged(deviceId: Int) { refreshDevices() }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            val label = KeyEvent.keyCodeToString(event.keyCode).removePrefix("KEYCODE_")
            addEvent("Tecla pressionada: $label")
        } else if (event.action == KeyEvent.ACTION_UP) {
            val label = KeyEvent.keyCodeToString(event.keyCode).removePrefix("KEYCODE_")
            addEvent("Tecla solta: $label")
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.isFromSource(InputDevice.SOURCE_MOUSE)) {
            mouseStatus = "X: ${event.x.toInt()}  •  Y: ${event.y.toInt()}  •  Botões: ${event.buttonState}"
            if (event.action == MotionEvent.ACTION_HOVER_MOVE || event.action == MotionEvent.ACTION_MOVE) {
                val previousX = lastMouseX
                val previousY = lastMouseY
                if (previousX != null && previousY != null) {
                    val sensitivity = getSharedPreferences("gg_mapper_profiles", MODE_PRIVATE).getFloat("mouse_sensitivity", 1.0f)
                    val dx = (event.x - previousX) * sensitivity
                    val dy = (event.y - previousY) * sensitivity
                    mouseDeltaStatus = "ΔX: ${"%.1f".format(dx)}  •  ΔY: ${"%.1f".format(dy)}  •  Sensibilidade: ${"%.1f".format(sensitivity)}x"
                }
                lastMouseX = event.x
                lastMouseY = event.y
            }
            if (event.action == MotionEvent.ACTION_SCROLL) {
                addEvent("Roda do mouse • vertical ${event.getAxisValue(MotionEvent.AXIS_VSCROLL)}")
            }
            if (event.action == MotionEvent.ACTION_BUTTON_PRESS) {
                val prefs = getSharedPreferences("gg_mapper_profiles", MODE_PRIVATE)
                val action = when (event.actionButton) {
                    MotionEvent.BUTTON_PRIMARY -> "Botão esquerdo → ${prefs.getString("mouse_primary_action", "Atirar")}"
                    MotionEvent.BUTTON_SECONDARY -> "Botão direito → ${prefs.getString("mouse_secondary_action", "Mirar / abrir mira")}"
                    MotionEvent.BUTTON_TERTIARY -> "Botão do meio pressionado"
                    else -> "Botão adicional pressionado"
                }
                addEvent("$action (teste com GG Mapper em foco)")
            }
        }
        return super.onGenericMotionEvent(event)
    }
}

@Composable
private fun Dashboard(devices: List<String>, events: List<String>, mouseStatus: String, mouseDeltaStatus: String, onSetupTouch: () -> Unit) {
    var showEditor by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("gg_mapper_profiles", android.content.Context.MODE_PRIVATE) }
    var primaryMouseAction by remember { mutableStateOf(prefs.getString("mouse_primary_action", "Atirar") ?: "Atirar") }
    var secondaryMouseAction by remember { mutableStateOf(prefs.getString("mouse_secondary_action", "Mirar / abrir mira") ?: "Mirar / abrir mira") }
    var mouseSensitivity by remember { mutableFloatStateOf(prefs.getFloat("mouse_sensitivity", 1.0f).coerceIn(0.5f, 3.0f)) }
    val mouseActions = listOf("Atirar", "Mirar / abrir mira", "Recarregar", "Pular", "Agachar", "Interagir / entrar", "Pegar item", "Granada", "Parede de gel")
    val saved = remember {
        FreeFireControls.all.map { c ->
            val prefs = context.getSharedPreferences("gg_mapper_profiles", android.content.Context.MODE_PRIVATE)
            EditorControl(c.name, c.keyLabel, c.x, c.y)
                .copy(x = prefs.getFloat("${c.name}_x", c.x), y = prefs.getFloat("${c.name}_y", c.y))
        }.toMutableStateList()
    }
    if (showEditor) {
        ControlEditor(controls = saved, onBack = { showEditor = false }, onSave = {
            val prefs = context.getSharedPreferences("gg_mapper_profiles", android.content.Context.MODE_PRIVATE).edit()
            saved.forEach { prefs.putFloat("${it.name}_x", it.x).putFloat("${it.name}_y", it.y) }
            prefs.apply()
            showEditor = false
        })
        return
    }
    Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("GG MAPPER PRO", color = White, fontSize = 27.sp)
                Text("CENTRAL DE DISPOSITIVOS • VERSÃO 0.8.0", color = Red, fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                Text("Teste seu teclado e mouse", color = White, fontSize = 20.sp)
                Text("Conecte um dispositivo USB ou Bluetooth e pressione as teclas com esta tela aberta.", color = Color.LightGray, fontSize = 13.sp)
            }
            item { SectionCard("DISPOSITIVOS DETECTADOS") {
                devices.forEach { Text(it, color = White, fontSize = 14.sp, modifier = Modifier.padding(vertical = 5.dp)) }
            } }
            item { SectionCard("EDITOR VISUAL DE CONTROLES") {
                Text("Arraste os controles para aproximar as posições do HUD do seu jogo. As posições são salvas neste aparelho.", color = Color.LightGray, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { showEditor = true }, colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                    Text("ABRIR EDITOR VISUAL", color = White)
                }
            } }
            item { SectionCard("MAPEAMENTO EXPERIMENTAL") {
                Text("Ative o serviço de acessibilidade para testar teclas que geram toques. O Android abrirá as configurações; você decide se deseja ativar.", color = Color.LightGray, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Button(onClick = onSetupTouch, colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                    Text("CONFIGURAR TOQUES", color = White)
                }
                Spacer(Modifier.height(6.dp))
                Text("WASD = movimento experimental (inclui diagonais) • J = atirar • Espaço = pular • R = recarregar • C = agachar • F = interagir. Ajuste as posições ao HUD do jogo.", color = White, fontSize = 12.sp)
            } }
            item { SectionCard("CATÁLOGO DE CONTROLES FREE FIRE") {
                Text("Controles iniciais agrupados por função. WASD é tratado separadamente como joystick experimental.", color = Color.LightGray, fontSize = 12.sp)
                FreeFireControls.all.groupBy { it.group }.forEach { (group, controls) ->
                    Spacer(Modifier.height(8.dp))
                    Text(group.uppercase(), color = Red, fontSize = 11.sp)
                    controls.forEach { control ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(control.name, color = White, fontSize = 13.sp)
                            Text(control.keyLabel, color = Color(0xFFFFC857), fontSize = 13.sp)
                        }
                    }
                }
            } }
            item { SectionCard("BOTÕES DO MOUSE") {
                Text("Escolha ações para os botões esquerdo e direito. As escolhas ficam salvas neste aparelho.", color = Color.LightGray, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                MouseActionPicker(label = "BOTÃO ESQUERDO", selected = primaryMouseAction, options = mouseActions, onSelect = {
                    primaryMouseAction = it
                    prefs.edit().putString("mouse_primary_action", it).apply()
                })
                Spacer(Modifier.height(8.dp))
                MouseActionPicker(label = "BOTÃO DIREITO", selected = secondaryMouseAction, options = mouseActions, onSelect = {
                    secondaryMouseAction = it
                    prefs.edit().putString("mouse_secondary_action", it).apply()
                })
                Spacer(Modifier.height(8.dp))
                Text("Importante: nesta versão, as atribuições são detectadas e registradas somente com o GG MAPPER PRO aberto. Elas ainda não enviam comandos ao Free Fire.", color = Color(0xFFFFC857), fontSize = 12.sp)
            } }
            item { SectionCard("SENSIBILIDADE E MONITOR DO MOUSE") {
                Text("Sensibilidade de teste: ${"%.1f".format(mouseSensitivity)}x", color = White, fontSize = 14.sp)
                Slider(value = mouseSensitivity, onValueChange = { value ->
                    mouseSensitivity = value
                    prefs.edit().putFloat("mouse_sensitivity", value).apply()
                }, valueRange = 0.5f..3.0f, steps = 9)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("0,5x", color = Color.LightGray, fontSize = 11.sp)
                    Text("3,0x", color = Color.LightGray, fontSize = 11.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text(mouseStatus, color = White, fontSize = 14.sp)
                Text(mouseDeltaStatus, color = Color(0xFFFFC857), fontSize = 14.sp)
                Text("A escala altera somente a leitura exibida neste monitor de teste. Não muda a sensibilidade do Free Fire nem injeta movimento em outro aplicativo.", color = Color.LightGray, fontSize = 12.sp)
            } }
            item { SectionCard("TESTE DE TECLAS E BOTÕES") {
                Text("Pressione uma tecla ou botão do mouse. Os eventos recentes aparecem abaixo.", color = Color.LightGray, fontSize = 13.sp)
            } }
            item { Text("EVENTOS RECENTES", color = Red, fontSize = 13.sp) }
            if (events.isEmpty()) item { Text("Nenhum evento ainda. Faça um teste!", color = Color.LightGray) }
            items(events) { event ->
                Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).background(Red, RoundedCornerShape(50)))
                    Spacer(Modifier.width(10.dp))
                    Text(event, color = White, fontSize = 13.sp)
                }
            }
            item {
                Text("WASD combina teclas pressionadas e normaliza diagonais. A sensibilidade 0,5x–3,0x ajusta apenas o monitor interno. Cliques e movimento do mouse são lidos somente com o GG Mapper em foco; ainda não controlam o Free Fire. Coordenadas são provisórias; teste com cuidado.", color = Color(0xFFFFC857), fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(15.dp)) {
        Text(title, color = Red, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun MouseActionPicker(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(label, color = Red, fontSize = 11.sp)
        Box {
            OutlinedButton(onClick = { expanded = true }) {
                Text(selected, color = White)
                Spacer(Modifier.width(8.dp))
                Text("▾", color = White)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = {
                        onSelect(option)
                        expanded = false
                    })
                }
            }
        }
    }
}

private data class EditorControl(val name: String, val key: String, val x: Float, val y: Float)

@Composable
private fun ControlEditor(
    controls: MutableList<EditorControl>,
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    Surface(Modifier.fillMaxSize(), color = Bg) {
        Column(Modifier.fillMaxSize().padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("EDITOR DE HUD", color = White, fontSize = 21.sp)
                Text("VOLTAR", color = Red, modifier = Modifier.clickable { onBack() }.padding(8.dp))
            }
            Text("Arraste cada botão para a posição desejada. Posições ilustrativas; ajuste com o HUD do seu aparelho.", color = Color.LightGray, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).background(Color(0xFF25252D), RoundedCornerShape(16.dp))) {
                val w = constraints.maxWidth.toFloat()
                val h = constraints.maxHeight.toFloat()
                controls.forEachIndexed { index, item ->
                    Box(
                        Modifier.offset { IntOffset((item.x * w).roundToInt() - 34, (item.y * h).roundToInt() - 22) }
                            .size(width = 68.dp, height = 44.dp)
                            .background(Red.copy(alpha = 0.88f), RoundedCornerShape(10.dp))
                            .pointerInput(index, w, h) {
                                detectDragGestures { change, drag ->
                                    change.consume()
                                    val nx = (controls[index].x + drag.x / w).coerceIn(0.04f, 0.96f)
                                    val ny = (controls[index].y + drag.y / h).coerceIn(0.04f, 0.96f)
                                    controls[index] = controls[index].copy(x = nx, y = ny)
                                }
                            }, contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(item.key, color = White, fontSize = 12.sp)
                            Text(item.name.take(11), color = White, fontSize = 8.sp, maxLines = 1)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onBack, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Panel)) { Text("CANCELAR") }
                Button(onClick = onSave, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("SALVAR POSIÇÕES") }
            }
        }
    }
}
