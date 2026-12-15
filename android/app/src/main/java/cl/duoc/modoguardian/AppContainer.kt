package cl.duoc.modoguardian

import android.content.Context
import cl.duoc.modoguardian.data.database.AppDatabase
import cl.duoc.modoguardian.data.network.RetrofitProvider
import cl.duoc.modoguardian.data.network.TokenHolder
import cl.duoc.modoguardian.data.network.api.MindicadorApi
import cl.duoc.modoguardian.data.network.api.OperacionesApi
import cl.duoc.modoguardian.data.network.api.UsuariosApi
import cl.duoc.modoguardian.repository.*
import cl.duoc.modoguardian.utils.LocationHelper

/** Inyección de dependencias manual: crea una sola instancia de cada componente. */
class AppContainer(context: Context) {
    private val db = AppDatabase.crear(context)
    private val tokenHolder = TokenHolder()
    private val debug = BuildConfig.DEBUG

    private val usuariosApi = RetrofitProvider.backend(BuildConfig.USUARIOS_URL, tokenHolder, debug).create(UsuariosApi::class.java)
    private val operacionesApi = RetrofitProvider.backend(BuildConfig.OPERACIONES_URL, tokenHolder, debug).create(OperacionesApi::class.java)
    private val mindicadorApi = RetrofitProvider.externo(BuildConfig.MINDICADOR_URL, debug).create(MindicadorApi::class.java)

    val authRepository = AuthRepository(usuariosApi, db.sesionDao(), tokenHolder)
    val usuarioRepository = UsuarioRepository(usuariosApi)
    val clienteRepository = ClienteRepository(operacionesApi, db.clienteDao())
    val pedidoRepository = PedidoRepository(operacionesApi, db.pedidoDao())
    val entregaRepository = EntregaRepository(operacionesApi, db.pedidoDao())
    val indicadoresRepository = IndicadoresRepository(mindicadorApi, db.indicadorDao())
    val locationHelper = LocationHelper(context)
}
