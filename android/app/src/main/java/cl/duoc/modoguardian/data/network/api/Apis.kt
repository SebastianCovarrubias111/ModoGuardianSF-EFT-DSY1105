package cl.duoc.modoguardian.data.network.api

import cl.duoc.modoguardian.data.network.dto.*
import retrofit2.http.*

/** Endpoints del microservicio ms-usuarios (puerto 8081). */
interface UsuariosApi {
    @POST("api/auth/login") suspend fun login(@Body body: LoginRequest): AuthResponse
    @POST("api/auth/registro") suspend fun registro(@Body body: RegistroRequest): AuthResponse
    @POST("api/auth/recuperar") suspend fun recuperar(@Body body: RecuperarRequest): RecuperarResponse
    @POST("api/auth/restablecer") suspend fun restablecer(@Body body: RestablecerRequest): MensajeResponse

    @GET("api/usuarios/me") suspend fun miPerfil(): UsuarioDto
    @PUT("api/usuarios/me") suspend fun actualizarPerfil(@Body body: ActualizarPerfilRequest): UsuarioDto
    @GET("api/usuarios") suspend fun listar(): List<UsuarioDto>
    @POST("api/usuarios") suspend fun crear(@Body body: CrearUsuarioRequest): UsuarioDto
    @PUT("api/usuarios/{id}/rol") suspend fun cambiarRol(@Path("id") id: Long, @Body body: CambiarRolRequest): UsuarioDto
    @DELETE("api/usuarios/{id}") suspend fun eliminar(@Path("id") id: Long): retrofit2.Response<Unit>
}

/** Endpoints del microservicio ms-operaciones (puerto 8082). */
interface OperacionesApi {
    @GET("api/clientes") suspend fun clientes(): List<ClienteDto>
    @POST("api/clientes") suspend fun crearCliente(@Body body: ClienteRequest): ClienteDto
    @PUT("api/clientes/{id}") suspend fun actualizarCliente(@Path("id") id: Long, @Body body: ClienteRequest): ClienteDto
    @DELETE("api/clientes/{id}") suspend fun eliminarCliente(@Path("id") id: Long): retrofit2.Response<Unit>

    @GET("api/pedidos") suspend fun pedidos(): List<PedidoDto>
    @GET("api/pedidos/mios") suspend fun misPedidos(): List<PedidoDto>
    @POST("api/pedidos") suspend fun crearPedido(@Body body: PedidoRequest): PedidoDto
    @PUT("api/pedidos/{id}") suspend fun actualizarPedido(@Path("id") id: Long, @Body body: PedidoRequest): PedidoDto
    @PATCH("api/pedidos/{id}/estado") suspend fun cambiarEstado(@Path("id") id: Long, @Body body: EstadoRequest): PedidoDto
    @DELETE("api/pedidos/{id}") suspend fun eliminarPedido(@Path("id") id: Long): retrofit2.Response<Unit>

    @GET("api/entregas") suspend fun entregas(): List<EntregaDto>
    @POST("api/entregas") suspend fun registrarEntrega(@Body body: EntregaRequest): EntregaDto
    @DELETE("api/entregas/{id}") suspend fun eliminarEntrega(@Path("id") id: Long): retrofit2.Response<Unit>

    @GET("api/resumen") suspend fun resumen(): ResumenDto
}

/** API REST pública externa: https://mindicador.cl (indicadores económicos de Chile). */
interface MindicadorApi {
    @GET("api") suspend fun indicadores(): MindicadorResponse
}
