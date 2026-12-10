package br.com.controlelg

import android.app.Activity
import android.os.Bundle
import android.hardware.ConsumerIrManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.res.ColorStateList

class MainActivity : Activity() {
    private val bg = Color.rgb(18, 20, 23)
    private val panel = Color.rgb(31, 35, 40)
    private val accent = Color.rgb(225, 230, 235)
    private val muted = Color.rgb(155, 164, 173)
    private lateinit var status: TextView
    private lateinit var tempText: TextView
    private lateinit var ir: ConsumerIrManager
    private val prefs by lazy { getSharedPreferences("controle_lg", Context.MODE_PRIVATE) }
    private var temperature = 23
    private var mode = "Frio"
    private var fan = "Auto"
    private var sleep = false
    private var light = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ir = getSystemService(Context.CONSUMER_IR_SERVICE) as ConsumerIrManager
        temperature = prefs.getInt("temp", 23)
        mode = prefs.getString("mode", "Frio") ?: "Frio"
        fan = prefs.getString("fan", "Auto") ?: "Auto"
        buildUi()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(20, 22, 20, 20)
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        content.addView(label("CONTROLE LG", 25, accent, true))
        content.addView(label("Dual Inverter • S4NQ12JA3WF", 14, muted))
        content.addView(space(18))
        val irCard = card()
        irCard.addView(label("EMISSOR INFRAVERMELHO", 13, muted, true))
        status = label("", 15, accent)
        irCard.addView(status)
        val check = button("Verificar infravermelho") { checkIr() }
        irCard.addView(check)
        content.addView(irCard)

        content.addView(space(14))
        val remote = card()
        remote.addView(label("CONTROLE REMOTO", 15, muted, true))
        val power = button("⏻  Ligar / desligar") { pending("Energia") }
        remote.addView(power)
        tempText = label("$temperature°C", 42, accent, true).apply { gravity = Gravity.CENTER }
        remote.addView(tempText)
        val tempRow = row()
        tempRow.addView(button("−") { setTemp(-1) }, LinearLayout.LayoutParams(0, 54, 1f))
        tempRow.addView(button("+") { setTemp(1) }, LinearLayout.LayoutParams(0, 54, 1f))
        remote.addView(tempRow)
        remote.addView(label("Modo de operação", 13, muted))
        remote.addView(button("Frio  •  Calor  •  Seco  •  Ventilar  •  Auto") {
            val modes = listOf("Frio", "Calor", "Seco", "Ventilar", "Auto")
            mode = modes[(modes.indexOf(mode) + 1) % modes.size]
            prefs.edit().putString("mode", mode).apply()
            pending("Modo selecionado: $mode")
        })
        remote.addView(label("Ventilação", 13, muted))
        remote.addView(button("Auto  •  Baixa  •  Média  •  Alta") {
            val speeds = listOf("Auto", "Baixa", "Média", "Alta")
            fan = speeds[(speeds.indexOf(fan) + 1) % speeds.size]
            prefs.edit().putString("fan", fan).apply()
            pending("Ventilação selecionada: $fan")
        })
        remote.addView(button("Oscilação (Swing)") { pending("Oscilação") })
        remote.addView(button(if (sleep) "Sleep: ativado" else "Sleep: desativado") {
            sleep = !sleep
            pending(if (sleep) "Sleep selecionado. O temporizador só será ativado após validar os comandos IR." else "Sleep desativado")
            buildUi()
        })
        remote.addView(button(if (light) "Luz do painel: ligada" else "Luz do painel: desligada") {
            light = !light
            pending("Luz do painel selecionada. Compatibilidade IR ainda não validada.")
            buildUi()
        })
        content.addView(remote)

        content.addView(space(14))
        val info = card()
        info.addView(label("AMBIENTE E CONSUMO", 15, muted, true))
        info.addView(label("Temperatura ambiente: indisponível", 16, accent, true))
        info.addView(label("Para leitura real, conecte um sensor Bluetooth/Wi-Fi compatível. O celular não mede a temperatura do cômodo.", 13, muted))
        info.addView(space(8))
        info.addView(label("Consumo: estimativa ainda não configurada", 15, accent, true))
        info.addView(label("O infravermelho é unidirecional: este app não recebe telemetria de kWh do ar-condicionado. A estimativa depende da potência média informada pelo usuário.", 13, muted))
        content.addView(info)

        content.addView(space(14))
        val note = card()
        note.addView(label("IMPORTANTE", 13, muted, true))
        note.addView(label("A interface e o diagnóstico estão implementados. Os códigos de comando específicos do modelo ainda precisam ser capturados/validados. Nenhum comando fictício será transmitido ao aparelho.", 13, accent))
        content.addView(note)
        setContentView(root)
        checkIr()
    }

    private fun setTemp(delta: Int) {
        temperature = (temperature + delta).coerceIn(16, 30)
        prefs.edit().putInt("temp", temperature).apply()
        tempText.text = "$temperature°C"
        pending("Temperatura definida para $temperature°C na interface; envio IR depende da validação do protocolo.")
    }

    private fun checkIr() {
        val has = try { ir.hasIrEmitter() } catch (_: Exception) { false }
        status.text = if (has) "Emissor IR detectado neste Android. Protocolo do ar-condicionado ainda não validado." else "Nenhum emissor IR disponível foi detectado pelo Android."
    }

    private fun pending(action: String) {
        Toast.makeText(this, "$action — aguardando validação dos códigos IR.", Toast.LENGTH_SHORT).show()
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(16, 16, 16, 16)
        setBackgroundColor(panel)
    }
    private fun row() = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    private fun space(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, h) }
    private fun label(text: String, size: Int, color: Int, bold: Boolean = false) = TextView(this).apply {
        this.text = text
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setPadding(0, 5, 0, 8)
    }
    private fun button(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        textSize = 14f
        isAllCaps = false
        setTextColor(accent)
        backgroundTintList = ColorStateList.valueOf(Color.rgb(55, 61, 68))
        minHeight = 48
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 7 }
    }
}
