package com.arzobispado.redpatrimonial.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.arzobispado.redpatrimonial.RedPatrimonialApp
import com.arzobispado.redpatrimonial.util.Notificador

/**
 * Fábrica de ViewModels: entrega a cada ViewModel sus repositorios.
 * Uso en una pantalla: viewModel<MiViewModel>(factory = AppViewModelProvider.Factory)
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            SesionViewModel(c().authRepository, c().patrimonioRepository, c().agendaRepository,
                c().favoritoRepository, c().notificacionRepository, Notificador(this[APPLICATION_KEY] as RedPatrimonialApp))
        }
        initializer { AuthViewModel(c().authRepository) }
        initializer { PerfilViewModel(c().authRepository) }
        initializer { ExplorarViewModel(c().patrimonioRepository, c().authRepository, c().notificacionRepository) }
        initializer { RecintoDetalleViewModel(createSavedStateHandle(), c().patrimonioRepository, c().favoritoRepository, c().authRepository) }
        initializer { EventosViewModel(c().patrimonioRepository) }
        initializer { EventoDetalleViewModel(createSavedStateHandle(), c().patrimonioRepository, c().favoritoRepository) }
        initializer { RutasViewModel(c().patrimonioRepository, c().authRepository) }
        initializer { RutaDetalleViewModel(createSavedStateHandle(), c().patrimonioRepository, c().favoritoRepository) }
        initializer { CrearRutaViewModel(createSavedStateHandle(), c().patrimonioRepository) }
        initializer { FavoritosViewModel(c().favoritoRepository) }
        initializer { DocenteViewModel(c().authRepository, c().agendaRepository, c().patrimonioRepository) }
        initializer { AgendarVisitaViewModel(createSavedStateHandle(), c().authRepository, c().agendaRepository, c().patrimonioRepository) }
        initializer { VisitaDetalleViewModel(createSavedStateHandle(), c().authRepository, c().agendaRepository) }
        initializer { EncargadoViewModel(c().authRepository, c().patrimonioRepository, c().agendaRepository) }
        initializer { RecintoFormViewModel(createSavedStateHandle(), c().patrimonioRepository) }
        initializer { EventoFormViewModel(createSavedStateHandle(), c().authRepository, c().patrimonioRepository) }
        initializer { GuiaViewModel(c().authRepository, c().agendaRepository) }
        initializer { AdminViewModel(c().patrimonioRepository, c().agendaRepository) }
    }
}

private fun CreationExtras.c() = (this[APPLICATION_KEY] as RedPatrimonialApp).container
