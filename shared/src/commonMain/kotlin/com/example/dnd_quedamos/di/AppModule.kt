package com.example.dnd_quedamos.di

import com.example.dnd_quedamos.core.network.createFakeApiEngine
import com.example.dnd_quedamos.core.notificaciones.RecordatorioEventos
import com.example.dnd_quedamos.core.notificaciones.RecordatorioEventosVacio
import com.example.dnd_quedamos.core.network.createHttpClient
import com.example.dnd_quedamos.features.evento.data.remote.EventoApi
import com.example.dnd_quedamos.features.evento.data.repository.RepositoryEvento
import com.example.dnd_quedamos.features.evento.domain.repository.IRepositoryEvento
import com.example.dnd_quedamos.features.evento.domain.usecase.ManagerEventoUseCase
import com.example.dnd_quedamos.features.evento.presentation.EventoViewModel
import com.example.dnd_quedamos.features.evento.presentation.DetalleEventoViewModel
import com.example.dnd_quedamos.features.evento.presentation.FormularioEventoViewModel
import com.example.dnd_quedamos.features.evento.presentation.GestionViewModel
import com.example.dnd_quedamos.core.session.MutableCurrentUserProvider
import com.example.dnd_quedamos.core.session.CurrentUserProvider
import com.example.dnd_quedamos.core.session.FakeCurrentUserProvider
import com.example.dnd_quedamos.features.NFC.domain.usecase.ManagerNfcUseCase
import com.example.dnd_quedamos.features.NFC.presentation.NfcViewModel
import com.example.dnd_quedamos.features.usuario.domain.repository.IRepositoryUsuario
import com.example.dnd_quedamos.features.usuario.presentation.ViewUserViewModel
import com.example.dnd_quedamos.features.usuario.presentation.EditUserViewModel
import com.example.dnd_quedamos.features.usuario.presentation.RegisterUserViewModel
import com.example.dnd_quedamos.features.usuario.presentation.LoginUserViewModel
import com.example.dnd_quedamos.features.usuario.domain.usecase.ViewUserUseCase
import com.example.dnd_quedamos.features.usuario.domain.usecase.EditUserUseCase
import com.example.dnd_quedamos.features.usuario.domain.usecase.RegisterUserUseCase
import com.example.dnd_quedamos.features.usuario.domain.usecase.LoginUserUseCase
import com.example.dnd_quedamos.features.usuario.domain.usecase.DeleteUserUseCase
import com.example.dnd_quedamos.features.chat.data.remote.ChatApi
import com.example.dnd_quedamos.features.chat.data.repository.RepositoryChat
import com.example.dnd_quedamos.features.chat.domain.repository.IRepositoryChat
import com.example.dnd_quedamos.features.chat.domain.usecase.ManagerChatUseCase
import com.example.dnd_quedamos.features.chat.presentation.ChatListViewModel
import com.example.dnd_quedamos.features.chat.presentation.ChatViewModel
import com.example.dnd_quedamos.features.chat.presentation.NuevoChatViewModel
import com.example.dnd_quedamos.features.usuario.data.remote.AuthApi
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import com.example.dnd_quedamos.features.usuario.data.remote.PermisosUsuarioApi
import com.example.dnd_quedamos.features.usuario.data.repository.RepositoryPermisosUsuario
import com.example.dnd_quedamos.features.usuario.domain.repository.IRepositoryPermisosUsuario
import com.example.dnd_quedamos.features.usuario.domain.usecase.UserPermissionsUseCase
import com.example.dnd_quedamos.features.usuario.data.remote.UsuarioApi
import com.example.dnd_quedamos.features.usuario.data.repository.RepositoryUsuarioApi
import com.example.dnd_quedamos.features.mapa.domain.usecase.ManagerMapaUseCase
import com.example.dnd_quedamos.features.mapa.presentation.MapaViewModel
import com.example.dnd_quedamos.features.insignia.domain.usecase.InsigniasUseCase
import com.example.dnd_quedamos.features.mapa.presentation.MapaSeleccionarViewModel

/**
 * true  -> las peticiones las contesta el servidor falso (core/network/FakeApiEngine.kt)
 * false -> las peticiones van a la API real (BASE_URL en core/network/HttpClientFactory.kt)
 */
const val USE_FAKE_API = false

// Red: un único HttpClient compartido por todas las Api de la app
val networkModule = module {
    single<HttpClient> {
        if (USE_FAKE_API) createHttpClient(createFakeApiEngine(get<CurrentUserProvider>()))
        else createHttpClient(currentUserProvider = get<CurrentUserProvider>())
    }
}

val eventoModule = module {
    singleOf(::EventoApi)                                       // recibe el HttpClient de networkModule
    singleOf(::RepositoryEvento) bind IRepositoryEvento::class // una única instancia, expuesta como interfaz
    factoryOf(::ManagerEventoUseCase)                          // nueva instancia en cada petición
    viewModelOf(::EventoViewModel)                             // ligado al ciclo de vida de la pantalla
    // DetalleEventoViewModel necesita el eventoId: se pasa con koinViewModel { parametersOf(eventoId) }
    viewModel { (eventoId: Int) -> DetalleEventoViewModel(eventoId, get(), get(), get()) }
    viewModelOf(::GestionViewModel)
    // eventoId = -1 -> crear evento; otro valor -> editar ese evento
    viewModel { (eventoId: Int) -> FormularioEventoViewModel(eventoId, get()) }
}

// Sesión: quién es el usuario actual (falso hasta que exista login)
val sessionModule = module {
    single<MutableCurrentUserProvider> { FakeCurrentUserProvider() }
    single<CurrentUserProvider> { get<MutableCurrentUserProvider>() }
}

// Recordatorios de eventos: por defecto no hacen nada. Android lo sobrescribe con su propio módulo
// (ver DndApplication), por eso initKoin carga la configuración de la plataforma DESPUÉS de appModules.
val notificacionesModule = module {
    single<RecordatorioEventos> { RecordatorioEventosVacio() }
}

val chatModule = module {
    singleOf(::ChatApi)
    singleOf(::RepositoryChat) bind IRepositoryChat::class
    factoryOf(::ManagerChatUseCase)
    viewModelOf(::ChatListViewModel)
    viewModelOf(::NuevoChatViewModel)
    // ChatViewModel necesita el chatId: se pasa con koinViewModel { parametersOf(chatId) }
    viewModel { ChatViewModel(get(), get()) }
}


val usuarioModule = module {

    // API encargada del registro e inicio de sesión
    singleOf(::AuthApi)

    // Gestión de usuarios existente
    singleOf(::UsuarioApi)
    singleOf(::RepositoryUsuarioApi) bind IRepositoryUsuario::class



    // Gestión de permisos de usuario
    singleOf(::PermisosUsuarioApi)
    singleOf(::RepositoryPermisosUsuario) bind IRepositoryPermisosUsuario::class
    factoryOf(::UserPermissionsUseCase)

    // Casos de uso separados por operaciones de cada pantalla
    factoryOf(::ViewUserUseCase)
    factoryOf(::EditUserUseCase)
    factoryOf(::RegisterUserUseCase)
    factoryOf(::LoginUserUseCase)
    factoryOf(::DeleteUserUseCase)

    // Un ViewModel para cada pantalla, un solo ViewUserRoot
    viewModel { (userID: Int) -> ViewUserViewModel(userID, get(), get(), get(), get()) }
    viewModelOf(::EditUserViewModel)
    viewModelOf(::RegisterUserViewModel)
    viewModelOf(::LoginUserViewModel)
}

val mapaModule = module {
    factoryOf(::ManagerMapaUseCase)
    viewModelOf(::MapaViewModel)
    viewModelOf(::MapaSeleccionarViewModel)
}

val nfcModule = module{
    factoryOf(::ManagerNfcUseCase)
    viewModel { (eventoId: Int) ->
        NfcViewModel(eventoId = eventoId, managerNfcUseCase = get())
    }
}

val insigniaModule = module {
    factoryOf(::InsigniasUseCase)
}

val appModules = listOf(networkModule, sessionModule, eventoModule, chatModule, usuarioModule, notificacionesModule, mapaModule, insigniaModule, nfcModule)
