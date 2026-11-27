package com.example.interishopping

import android.content.Context
import android.widget.Toast
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.Locale
import java.util.concurrent.TimeUnit

data class Produto(
    val id: Int,
    val nome: String,
    val categoria: String?,
    val preco: String,
    val estoque: Int
)

data class LoginResp(val usuario_id: Int, val nome: String, val token: String)
data class ApiResp(val status: String?, val id: Int?, val error: String?)

data class Cliente(val id: Int, val nome: String, val telefone: String, val pedidos: Int, val total_gasto: String)
data class PedidoResumo(
    val id: Int, val status: String, val total: String, val criado_em: String,
    val cliente_nome: String, val cliente_telefone: String, val resumo: String
)
data class ItemPedido(val nome: String, val quantidade: Int, val preco_unitario: String)
data class PedidoDetalhe(
    val id: Int, val status: String, val entrega: String, val pagamento: String?, val desconto: String,
    val total: String, val criado_em: String, val cliente_nome: String, val cliente_telefone: String,
    val itens: List<ItemPedido>
)
data class VendaDia(val dia: Int, val total: Double)
data class Dashboard(
    val faturamento_mes: Double, val faturamento_mes_anterior: Double, val pedidos_hoje: Int,
    val a_caminho: Int, val estoque_baixo: Int, val por_status: Map<String, Int>, val vendas_semana: List<VendaDia>
)

interface ApiService {
    @FormUrlEncoded
    @POST("cadastro.php")
    fun cadastro(
        @Field("nome") nome: String,
        @Field("email") email: String,
        @Field("telefone") telefone: String,
        @Field("senha") senha: String
    ): Call<ApiResp>

    @FormUrlEncoded
    @POST("login.php")
    fun login(@Field("login") login: String, @Field("senha") senha: String): Call<LoginResp>

    @GET("produtos.php")
    fun listarProdutos(@Query("usuario_id") usuarioId: Int, @Query("q") busca: String): Call<List<Produto>>

    @FormUrlEncoded
    @POST("incluir_produto.php")
    fun incluirProduto(
        @Field("usuario_id") usuarioId: Int,
        @Field("nome") nome: String,
        @Field("categoria") categoria: String,
        @Field("preco") preco: String,
        @Field("estoque") estoque: Int
    ): Call<ApiResp>

    @FormUrlEncoded
    @POST("editar_produto.php")
    fun editarProduto(
        @Field("usuario_id") usuarioId: Int,
        @Field("id") id: Int,
        @Field("nome") nome: String,
        @Field("categoria") categoria: String,
        @Field("preco") preco: String,
        @Field("estoque") estoque: Int
    ): Call<ApiResp>

    @FormUrlEncoded
    @POST("deletar_produto.php")
    fun deletarProduto(@Field("usuario_id") usuarioId: Int, @Field("id") id: Int): Call<ApiResp>

    @GET("dashboard.php")
    fun dashboard(@Query("usuario_id") usuarioId: Int): Call<Dashboard>

    @GET("clientes.php")
    fun listarClientes(@Query("usuario_id") usuarioId: Int, @Query("q") busca: String): Call<List<Cliente>>

    @GET("pedidos.php")
    fun listarPedidos(
        @Query("usuario_id") usuarioId: Int,
        @Query("status") status: String,
        @Query("q") busca: String
    ): Call<List<PedidoResumo>>

    @GET("pedido.php")
    fun pedido(@Query("usuario_id") usuarioId: Int, @Query("id") id: Int): Call<PedidoDetalhe>

    @FormUrlEncoded
    @POST("criar_pedido.php")
    fun criarPedido(
        @Field("usuario_id") usuarioId: Int,
        @Field("cliente_nome") clienteNome: String,
        @Field("cliente_telefone") clienteTelefone: String,
        @Field("entrega") entrega: String,
        @Field("desconto") desconto: String,
        @Field("pagamento") pagamento: String,
        @Field("itens") itens: String
    ): Call<ApiResp>

    @FormUrlEncoded
    @POST("atualizar_status.php")
    fun atualizarStatus(
        @Field("usuario_id") usuarioId: Int,
        @Field("id") id: Int,
        @Field("status") status: String
    ): Call<ApiResp>
}

object ApiClient {
    const val BASE_URL = "http://10.0.2.2/interishopping_api/"

    @Volatile var token: String = ""

    val service: ApiService by lazy {
        val log = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val client = OkHttpClient.Builder()
            .addInterceptor { cadeia ->
                val req = cadeia.request()
                cadeia.proceed(if (token.isEmpty()) req else req.newBuilder().header("X-Auth-Token", token).build())
            }
            .addInterceptor(log)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(Gson()))
            .build()
            .create(ApiService::class.java)
    }
}

object Session {
    private const val PREFS = "interishopping_session"
    fun salvar(ctx: Context, usuarioId: Int, nome: String, token: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("usuario_id", usuarioId).putString("nome", nome).putString("token", token).apply()
        ApiClient.token = token
    }
    fun token(ctx: Context): String = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("token", "").orEmpty()
    fun usuarioId(ctx: Context): Int = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("usuario_id", 0)
    fun nome(ctx: Context): String = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("nome", "").orEmpty()
    fun sair(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
        ApiClient.token = ""
    }
}

object Validar {
    fun telefone(s: String): Boolean {
        val d = s.filter { it.isDigit() }
        return d.length == 11 && d[2] == '9'
    }
    const val VALOR_MAXIMO = 99_999_999.99
    const val ESTOQUE_MAXIMO = 1_000_000
    fun valor(s: String): Double? = s.trim().replace(",", ".").toDoubleOrNull()?.takeIf { it >= 0 && it <= VALOR_MAXIMO }
    fun telefoneFormatado(s: String): String {
        val d = s.filter { it.isDigit() }
        return if (d.length == 11) "(${d.substring(0, 2)}) ${d.substring(2, 7)}-${d.substring(7)}" else s
    }
    fun valorEdicao(s: String?): String = String.format(Locale("pt", "BR"), "%.2f", numero(s))
    fun moeda(v: Double): String = "R$ " + String.format(Locale("pt", "BR"), "%.2f", v)
    fun numero(s: String?): Double = s?.toDoubleOrNull() ?: 0.0
}

fun <T> Response<T>.mensagemErro(ctx: Context, corpo: org.json.JSONObject): String {
    val erro = corpo.optString("error")
    return when (code()) {
        401 -> if (corpo.has("sessao")) ctx.getString(R.string.msg_sessao_expirada) else ctx.getString(R.string.msg_login_invalido)
        409 -> when {
            corpo.has("produto") -> ctx.getString(R.string.msg_estoque_produto, corpo.optString("produto"), corpo.optInt("disponivel"))
            erro.contains("Estoque", ignoreCase = true) -> ctx.getString(R.string.msg_estoque_insuficiente)
            else -> ctx.getString(R.string.msg_email_existente)
        }
        404 -> ctx.getString(R.string.msg_nao_encontrado)
        400 -> ctx.getString(R.string.msg_dados_invalidos)
        else -> ctx.getString(R.string.msg_erro_servidor, code())
    }
}

fun <T> Call<T>.executar(ctx: Context, onOk: (T) -> Unit, onFim: () -> Unit = {}) {
    if (ApiClient.token.isEmpty()) ApiClient.token = Session.token(ctx)
    enqueue(object : Callback<T> {
        override fun onResponse(call: Call<T>, response: Response<T>) {
            onFim()
            val corpo = response.body()
            if (response.isSuccessful && corpo != null) { onOk(corpo); return }
            val erro = try { org.json.JSONObject(response.errorBody()?.string().orEmpty()) } catch (e: Exception) { org.json.JSONObject() }
            Toast.makeText(ctx, response.mensagemErro(ctx, erro), Toast.LENGTH_LONG).show()
            if (response.code() == 401 && erro.has("sessao")) {
                Session.sair(ctx)
                ctx.startActivity(android.content.Intent(ctx, LoginActivity::class.java)
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK))
            }
        }

        override fun onFailure(call: Call<T>, t: Throwable) {
            onFim()
            val semRede = t is java.net.SocketException || t is java.net.UnknownHostException || t is java.io.InterruptedIOException
            val msg = if (semRede) R.string.msg_sem_conexao else R.string.msg_resposta_invalida
            Toast.makeText(ctx, ctx.getString(msg), Toast.LENGTH_LONG).show()
        }
    })
}
