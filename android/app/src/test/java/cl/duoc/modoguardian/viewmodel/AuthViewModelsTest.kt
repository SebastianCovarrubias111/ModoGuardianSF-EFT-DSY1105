package cl.duoc.modoguardian.viewmodel

import cl.duoc.modoguardian.Fixtures
import cl.duoc.modoguardian.MainDispatcherRule
import cl.duoc.modoguardian.data.network.dto.RecuperarResponse
import cl.duoc.modoguardian.domain.model.AppError
import cl.duoc.modoguardian.domain.model.Resultado
import cl.duoc.modoguardian.domain.model.Sesion
import cl.duoc.modoguardian.presentation.viewmodel.*
import cl.duoc.modoguardian.repository.AuthRepository
import io.mockk.*
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<AuthRepository>()

    @Test fun formularioVacioMuestraErroresYNoLlamaAlRepositorio() {
        val vm = LoginViewModel(repo)
        vm.ingresar()
        assertNotNull(vm.ui.value.errorEmail)
        assertNotNull(vm.ui.value.errorPassword)
        coVerify(exactly = 0) { repo.login(any(), any()) }
    }

    @Test fun loginExitoso() {
        coEvery { repo.login("ana@mail.cl", "Clave1234") } returns Resultado.Exito(Fixtures.usuario)
        val vm = LoginViewModel(repo)
        vm.onEmail("ana@mail.cl"); vm.onPassword("Clave1234")
        vm.ingresar()
        assertTrue(vm.ui.value.exito)
        assertFalse(vm.ui.value.cargando)
    }

    @Test fun loginFallidoMuestraMensajeYLoLimpiaAlEscribir() {
        coEvery { repo.login(any(), any()) } returns Resultado.Error(AppError.Servidor(401, "Correo o contraseña incorrectos"))
        val vm = LoginViewModel(repo)
        vm.onEmail("ana@mail.cl"); vm.onPassword("mala")
        vm.ingresar()
        assertEquals("Correo o contraseña incorrectos", vm.ui.value.error)
        vm.onPassword("otra")
        assertNull(vm.ui.value.error)
    }
}

class RegistroViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<AuthRepository>()

    private fun completo() = RegistroViewModel(repo).apply {
        onNombre("Sebastián Covarrubias"); onEmail("seba@mail.cl"); onTelefono("9 1234-5678")
        onPassword("Clave1234"); onConfirmacion("Clave1234"); onTerminos(true)
    }

    @Test fun validaTodosLosCampos() {
        val vm = RegistroViewModel(repo)
        vm.onPassword("Clave1234"); vm.onConfirmacion("Otra1234")
        assertFalse(vm.validar())
        assertEquals(setOf("nombre", "email", "confirmacion", "terminos"), vm.ui.value.errores.keys)
        vm.onNombre("Ana Pérez")
        assertFalse("nombre" in vm.ui.value.errores)
    }

    @Test fun telefonoSoloDigitos() {
        assertEquals("912345678", completo().ui.value.telefono)
    }

    @Test fun registroExitoso() {
        coEvery { repo.registrar("Sebastián Covarrubias", "seba@mail.cl", "Clave1234", "912345678") } returns Resultado.Exito(Fixtures.usuario)
        val vm = completo()
        vm.registrar()
        assertTrue(vm.ui.value.exito)
    }

    @Test fun erroresDelServidorSeMuestranPorCampo() {
        coEvery { repo.registrar(any(), any(), any(), any()) } returns
            Resultado.Error(AppError.Validacion("Datos inválidos", mapOf("email" to "Ya existe")))
        val vm = completo()
        vm.registrar()
        assertEquals("Ya existe", vm.ui.value.errores["email"])
        assertEquals("Datos inválidos", vm.ui.value.error)
    }
}

class RecuperarViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<AuthRepository>()

    @Test fun flujoCompletoEnDosPasos() {
        coEvery { repo.solicitarRecuperacion("ana@mail.cl") } returns Resultado.Exito(RecuperarResponse("Enviado", "654321", 15))
        coEvery { repo.restablecer("ana@mail.cl", "654321", "Nueva1234") } returns Resultado.Exito("Contraseña actualizada")
        val vm = RecuperarViewModel(repo)
        vm.solicitarCodigo()
        assertEquals("email", vm.ui.value.errores.keys.single())
        vm.onEmail("ana@mail.cl")
        vm.solicitarCodigo()
        assertEquals(PasoRecuperacion.RESTABLECER, vm.ui.value.paso)
        assertEquals("654321", vm.ui.value.codigoInformado)
        vm.restablecer()
        assertEquals(setOf("codigo", "password", "confirmacion"), vm.ui.value.errores.keys)
        vm.onCodigo("65a4321"); vm.onPassword("Nueva1234"); vm.onConfirmacion("Nueva1234")
        assertEquals("654321", vm.ui.value.codigo)
        vm.restablecer()
        assertEquals(PasoRecuperacion.LISTO, vm.ui.value.paso)
    }

    @Test fun erroresDeRed() {
        coEvery { repo.solicitarRecuperacion(any()) } returns Resultado.Error(AppError.SinConexion)
        val vm = RecuperarViewModel(repo)
        vm.onEmail("ana@mail.cl"); vm.solicitarCodigo()
        assertEquals(AppError.SinConexion.mensaje, vm.ui.value.error)
        assertEquals(PasoRecuperacion.SOLICITAR, vm.ui.value.paso)
        coEvery { repo.restablecer(any(), any(), any()) } returns Resultado.Error(AppError.Validacion("Código inválido"))
        vm.onCodigo("111111"); vm.onPassword("Nueva1234"); vm.onConfirmacion("Nueva1234")
        vm.restablecer()
        assertEquals("Código inválido", vm.ui.value.error)
        vm.volver()
        assertEquals("", vm.ui.value.codigo)
    }
}

class PerfilYSesionViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<AuthRepository>(relaxed = true)
    private val sesion = MutableStateFlow<Sesion?>(Sesion("t", Fixtures.usuario))

    @Test fun perfilCargaDatosDeLaSesionYGuarda() {
        every { repo.sesion } returns sesion
        coEvery { repo.actualizarPerfil("Ana María", "912345678", "", "") } returns Resultado.Exito(Fixtures.usuario)
        val vm = PerfilViewModel(repo)
        assertEquals("Ana Pérez", vm.ui.value.nombre)
        assertEquals("Supervisor", vm.ui.value.rol)
        vm.onNombre("Ana María")
        vm.guardar()
        assertEquals("Perfil actualizado correctamente", vm.ui.value.mensaje)
        vm.mensajeMostrado()
        assertNull(vm.ui.value.mensaje)
    }

    @Test fun cambiarPasswordExigeLaActual() {
        every { repo.sesion } returns sesion
        val vm = PerfilViewModel(repo)
        vm.onPasswordNueva("Nueva1234")
        vm.onTelefono("12")
        vm.guardar()
        assertEquals(setOf("passwordActual", "telefono"), vm.ui.value.errores.keys)
        coEvery { repo.actualizarPerfil(any(), any(), any(), any()) } returns Resultado.Error(AppError.Validacion("La contraseña actual no es correcta"))
        vm.onPasswordActual("Mala1234"); vm.onTelefono("912345678")
        vm.guardar()
        assertEquals("La contraseña actual no es correcta", vm.ui.value.error)
    }

    @Test fun sesionActivaYCierre() {
        val flujo = MutableStateFlow<Sesion?>(null)
        every { repo.sesion } returns flujo
        coEvery { repo.restaurarSesion() } returns null
        val vm = SesionViewModel(repo)
        assertEquals(EstadoSesion.SinSesion, vm.estado.value)
        flujo.value = Sesion("t", Fixtures.usuario)
        assertEquals(EstadoSesion.Activa(Fixtures.usuario), vm.estado.value)
        vm.cerrarSesion()
        coVerify { repo.cerrarSesion() }
    }
}
