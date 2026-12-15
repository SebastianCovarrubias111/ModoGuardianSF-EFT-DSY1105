package cl.duoc.modoguardian.presentation.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.modoguardian.AppContainer

/** Fábrica única de ViewModels: entrega a cada uno sus repositorios. */
fun fabricaViewModels(c: AppContainer): ViewModelProvider.Factory = viewModelFactory {
    initializer { SesionViewModel(c.authRepository) }
    initializer { LoginViewModel(c.authRepository) }
    initializer { RegistroViewModel(c.authRepository) }
    initializer { RecuperarViewModel(c.authRepository) }
    initializer { PerfilViewModel(c.authRepository) }
    initializer { HomeViewModel(c.entregaRepository) }
    initializer { ClientesViewModel(c.clienteRepository) }
    initializer { ClienteFormViewModel(c.clienteRepository) }
    initializer { PedidosViewModel(c.pedidoRepository) }
    initializer { PedidoFormViewModel(c.pedidoRepository, c.clienteRepository) }
    initializer { RegistrarEntregaViewModel(c.entregaRepository, c.pedidoRepository) }
    initializer { EntregasViewModel(c.entregaRepository) }
    initializer { IndicadoresViewModel(c.indicadoresRepository) }
    initializer { UsuariosViewModel(c.usuarioRepository) }
}
