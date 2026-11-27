package com.example.interishopping

import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

class NovoPedidoActivity : AppCompatActivity() {
    private var catalogo: List<Produto>? = null
    private val itens = mutableListOf<Pair<Produto, Int>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_novo_pedido)
        ajustarBarrasDoSistema()
        findViewById<TextView>(R.id.tvVoltar).setOnClickListener { sairComCuidado() }
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = sairComCuidado()
        })

        carregarCatalogo()

        findViewById<MaterialButton>(R.id.btnAdicionarItem).setOnClickListener { escolherProduto() }
        findViewById<TextInputEditText>(R.id.etEntrega).doAfterTextChanged { atualizarTotais() }
        findViewById<TextInputEditText>(R.id.etDesconto).doAfterTextChanged { atualizarTotais() }
        findViewById<MaterialButton>(R.id.btnSalvarPedido).setOnClickListener { salvar() }
        savedInstanceState?.let { restaurarItens(it) }
        if (itens.isEmpty()) atualizarTotais() else redesenharItens()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntArray("itens_id", itens.map { it.first.id }.toIntArray())
        outState.putStringArrayList("itens_nome", ArrayList(itens.map { it.first.nome }))
        outState.putStringArrayList("itens_categoria", ArrayList(itens.map { it.first.categoria.orEmpty() }))
        outState.putStringArrayList("itens_preco", ArrayList(itens.map { it.first.preco }))
        outState.putIntArray("itens_estoque", itens.map { it.first.estoque }.toIntArray())
        outState.putIntArray("itens_qtd", itens.map { it.second }.toIntArray())
    }

    private fun restaurarItens(estado: Bundle) {
        val ids = estado.getIntArray("itens_id") ?: return
        val nomes = estado.getStringArrayList("itens_nome") ?: return
        val categorias = estado.getStringArrayList("itens_categoria") ?: return
        val precos = estado.getStringArrayList("itens_preco") ?: return
        val estoques = estado.getIntArray("itens_estoque") ?: return
        val qtds = estado.getIntArray("itens_qtd") ?: return
        if (setOf(ids.size, nomes.size, categorias.size, precos.size, estoques.size, qtds.size).size != 1) return
        itens.clear()
        ids.indices.forEach { i ->
            itens.add(Produto(ids[i], nomes[i], categorias[i].ifEmpty { null }, precos[i], estoques[i]) to qtds[i])
        }
    }

    private fun carregarCatalogo(depois: (() -> Unit)? = null) {
        ApiClient.service.listarProdutos(Session.usuarioId(this), "").executar(this, onOk = { catalogo = it; depois?.invoke() })
    }

    private fun escolherProduto() {
        val lista = catalogo ?: run { carregarCatalogo { escolherProduto() }; return }
        val disponiveis = lista.filter { it.estoque > 0 }
        if (disponiveis.isEmpty()) { Toast.makeText(this, R.string.msg_cadastre_produtos, Toast.LENGTH_LONG).show(); return }
        AlertDialog.Builder(this).setTitle(R.string.dlg_escolher_produto)
            .setItems(disponiveis.map { "${it.nome} · ${Validar.moeda(Validar.numero(it.preco))}" }.toTypedArray()) { _, i ->
                pedirQuantidade(disponiveis[i])
            }.show()
    }

    private fun pedirQuantidade(p: Produto) {
        val campo = EditText(this).apply { inputType = InputType.TYPE_CLASS_NUMBER; hint = getString(R.string.hint_quantidade); setText("1") }
        val caixa = LinearLayout(this).apply { setPadding(56, 24, 56, 0); addView(campo, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT) }
        AlertDialog.Builder(this).setTitle(getString(R.string.dlg_quantidade, p.nome)).setView(caixa)
            .setPositiveButton(R.string.btn_adicionar) { _, _ ->
                val q = campo.text.toString().trim().toIntOrNull()
                if (q == null || q <= 0) { Toast.makeText(this, R.string.err_quantidade, Toast.LENGTH_SHORT).show(); return@setPositiveButton }
                val i = itens.indexOfFirst { it.first.id == p.id }
                if (i >= 0) itens[i] = p to (itens[i].second + q) else itens.add(p to q)
                redesenharItens()
            }.setNegativeButton(R.string.btn_cancelar, null).show()
    }

    private fun redesenharItens() {
        val lista = findViewById<LinearLayout>(R.id.listaItens)
        lista.removeAllViews()
        itens.forEachIndexed { idx, (p, q) ->
            val linha = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; orientation = LinearLayout.HORIZONTAL; minimumHeight = 48 * 3 }
            val texto = TextView(this).apply {
                text = "${p.nome} × $q — " + Validar.moeda(Validar.numero(p.preco) * q); textSize = 15f
            }
            val remover = TextView(this).apply {
                text = "✕"; textSize = 18f; gravity = Gravity.CENTER; contentDescription = getString(R.string.cd_remover_item)
                setPadding(32, 16, 32, 16); setOnClickListener { itens.removeAt(idx); redesenharItens() }
            }
            linha.addView(texto, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            linha.addView(remover)
            lista.addView(linha)
        }
        atualizarTotais()
    }

    private fun valorCampo(id: Int): Double = Validar.valor(findViewById<EditText>(id).text.toString()) ?: 0.0

    private fun atualizarTotais() {
        val sub = itens.sumOf { Validar.numero(it.first.preco) * it.second }
        val total = (sub + valorCampo(R.id.etEntrega) - valorCampo(R.id.etDesconto)).coerceAtLeast(0.0)
        findViewById<TextView>(R.id.tvSubtotal).text = getString(R.string.subtotal) + ": " + Validar.moeda(sub)
        findViewById<TextView>(R.id.tvTotal).text = getString(R.string.total) + ": " + Validar.moeda(total)
    }

    private fun salvar() {
        val nome = findViewById<EditText>(R.id.etCliente).text.toString().trim()
        val whats = findViewById<EditText>(R.id.etWhats).text.toString().trim()
        val entregaTxt = findViewById<EditText>(R.id.etEntrega).text.toString().trim()
        val descontoTxt = findViewById<EditText>(R.id.etDesconto).text.toString().trim()
        val entrega = if (entregaTxt.isEmpty()) 0.0 else Validar.valor(entregaTxt)
        val desconto = if (descontoTxt.isEmpty()) 0.0 else Validar.valor(descontoTxt)

        findViewById<TextInputLayout>(R.id.tilCliente).error = if (nome.isEmpty()) getString(R.string.err_nome) else null
        findViewById<TextInputLayout>(R.id.tilWhats).error = if (!Validar.telefone(whats)) getString(R.string.err_telefone) else null
        findViewById<TextInputLayout>(R.id.tilEntrega).error = if (entrega == null) getString(R.string.err_valor_invalido) else null
        findViewById<TextInputLayout>(R.id.tilDesconto).error = if (desconto == null) getString(R.string.err_valor_invalido) else null
        if (nome.isEmpty() || !Validar.telefone(whats) || entrega == null || desconto == null) return
        if (itens.isEmpty()) { Toast.makeText(this, R.string.err_sem_itens, Toast.LENGTH_SHORT).show(); return }

        val pagamento = when (findViewById<ChipGroup>(R.id.chipsPagamento).checkedChipId) {
            R.id.chipDinheiro -> getString(R.string.pag_dinheiro)
            R.id.chipCartao -> getString(R.string.pag_cartao)
            else -> getString(R.string.pag_pix)
        }

        val sub = itens.sumOf { Validar.numero(it.first.preco) * it.second }
        val total = (sub + entrega - desconto).coerceAtLeast(0.0)
        val resumo = buildString {
            appendLine(getString(R.string.revisar_cliente, nome, Validar.telefoneFormatado(whats)))
            appendLine()
            itens.forEach { (p, q) -> appendLine("• ${p.nome} × $q = " + Validar.moeda(Validar.numero(p.preco) * q)) }
            appendLine()
            appendLine(getString(R.string.detalhe_entrega) + ": " + Validar.moeda(entrega))
            if (desconto > 0) appendLine(getString(R.string.desconto) + ": -" + Validar.moeda(desconto))
            appendLine(getString(R.string.detalhe_pagamento, pagamento))
            append(getString(R.string.total) + ": " + Validar.moeda(total))
        }
        val botao = findViewById<MaterialButton>(R.id.btnSalvarPedido)
        botao.isEnabled = false
        AlertDialog.Builder(this).setTitle(R.string.dlg_revisar_titulo).setMessage(resumo)
            .setPositiveButton(R.string.btn_confirmar_salvar) { _, _ -> enviar(nome, whats, entrega, desconto, pagamento) }
            .setNegativeButton(R.string.btn_corrigir) { _, _ -> botao.isEnabled = true }
            .setOnCancelListener { botao.isEnabled = true }
            .show()
    }

    private fun enviar(nome: String, whats: String, entrega: Double, desconto: Double, pagamento: String) {
        val json = JSONArray().apply { itens.forEach { (p, q) -> put(JSONObject().put("produto_id", p.id).put("quantidade", q)) } }.toString()

        val botao = findViewById<MaterialButton>(R.id.btnSalvarPedido)
        botao.isEnabled = false
        ApiClient.service.criarPedido(
            Session.usuarioId(this), nome, whats.filter { it.isDigit() },
            String.format(Locale.US, "%.2f", entrega), String.format(Locale.US, "%.2f", desconto), pagamento, json
        ).executar(this, onOk = {
            Toast.makeText(this, R.string.msg_pedido_salvo, Toast.LENGTH_SHORT).show()
            finish()
        }, onFim = { botao.isEnabled = true })
    }

    private fun temDados(): Boolean = itens.isNotEmpty() || listOf(R.id.etCliente, R.id.etWhats, R.id.etEntrega, R.id.etDesconto)
        .any { findViewById<EditText>(it).text.toString().isNotBlank() }

    private fun sairComCuidado() {
        if (!temDados()) { finish(); return }
        AlertDialog.Builder(this).setTitle(R.string.dlg_descartar_titulo).setMessage(R.string.dlg_descartar_msg)
            .setPositiveButton(R.string.btn_descartar) { _, _ -> finish() }
            .setNegativeButton(R.string.btn_continuar_editando, null).show()
    }
}
