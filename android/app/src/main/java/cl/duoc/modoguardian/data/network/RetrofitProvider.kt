package cl.duoc.modoguardian.data.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Guarda el JWT en memoria para que el interceptor lo agregue a cada petición. */
class TokenHolder {
    @Volatile var token: String? = null
}

/** Agrega "Authorization: Bearer <token>" a las peticiones del backend propio. */
class AuthInterceptor(private val tokenHolder: TokenHolder) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenHolder.token
        val req = if (token.isNullOrBlank()) chain.request()
        else chain.request().newBuilder().header("Authorization", "Bearer $token").build()
        return chain.proceed(req)
    }
}

object RetrofitProvider {

    private fun cliente(vararg interceptores: Interceptor, debug: Boolean): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .apply {
                interceptores.forEach { addInterceptor(it) }
                if (debug) addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            }
            .build()

    /** Retrofit del backend propio (con token). */
    fun backend(baseUrl: String, tokenHolder: TokenHolder, debug: Boolean): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(cliente(AuthInterceptor(tokenHolder), debug = debug))
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    /** Retrofit de la API externa (sin token: datos separados del backend propio). */
    fun externo(baseUrl: String, debug: Boolean): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(cliente(debug = debug))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
}
