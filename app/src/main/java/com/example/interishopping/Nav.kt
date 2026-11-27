package com.example.interishopping

import android.app.Activity
import android.content.Intent
import android.widget.TextView
import androidx.core.content.ContextCompat

enum class Aba(val viewId: Int, val tela: Class<out Activity>) {
    INICIO(R.id.navInicio, InicioActivity::class.java),
    PEDIDOS(R.id.navPedidos, PedidosActivity::class.java),
    CATALOGO(R.id.navCatalogo, ProdutosActivity::class.java),
    CLIENTES(R.id.navClientes, ClientesActivity::class.java),
    PERFIL(R.id.navPerfil, PerfilActivity::class.java)
}

object Nav {
    fun configurar(activity: Activity, ativa: Aba) {
        val verde = ContextCompat.getColor(activity, R.color.verde_texto)
        Aba.values().forEach { aba ->
            val tv = activity.findViewById<TextView>(aba.viewId)
            if (aba == ativa) {
                tv.setTextColor(verde)
                tv.compoundDrawableTintList = android.content.res.ColorStateList.valueOf(verde)
            } else {
                tv.setOnClickListener { ir(activity, ativa, aba) }
            }
        }
    }

    private fun ir(activity: Activity, atual: Aba, destino: Aba) {
        val intent = Intent(activity, destino.tela)
        if (destino == Aba.INICIO) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        } else if (atual != Aba.INICIO) {
            activity.finish()
        }
        activity.startActivity(intent)
    }
}

fun Activity.ajustarBarrasDoSistema() {
    val raiz = (findViewById<android.view.ViewGroup>(android.R.id.content)).getChildAt(0) ?: return
    val escuro = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
        android.content.res.Configuration.UI_MODE_NIGHT_YES
    if (android.os.Build.VERSION.SDK_INT >= 35) {
        androidx.core.view.WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !escuro
            isAppearanceLightNavigationBars = !escuro
        }
    }
    val inicio = intArrayOf(raiz.paddingLeft, raiz.paddingTop, raiz.paddingRight, raiz.paddingBottom)
    androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(raiz) { v, insets ->
        val b = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars() or androidx.core.view.WindowInsetsCompat.Type.ime())
        v.setPadding(inicio[0] + b.left, inicio[1] + b.top, inicio[2] + b.right, inicio[3] + b.bottom)
        insets
    }
}
