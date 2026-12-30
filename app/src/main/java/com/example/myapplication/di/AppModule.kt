package com.example.myapplication.di

import com.example.myapplication.core.data.ReminderLocalDataSource
import com.example.myapplication.core.data.coroutines.DefaultDispatchersProvider
import com.example.myapplication.core.firstrun.FirstRunManager
import com.example.myapplication.core.messages.MessagesLocalDataSource
import com.example.myapplication.core.notifications.NotificationChannelManager
import com.example.myapplication.domain.coroutines.IDispatchersProvider
import com.example.myapplication.domain.messages.IMessagesRepository
import com.example.myapplication.domain.messages.MessagesRepository
import com.example.myapplication.domain.usecase.AddMessageUseCase
import com.example.myapplication.domain.usecase.CreateReminderUseCase
import com.example.myapplication.domain.usecase.CreateReminderWithSFXUseCase
import com.example.myapplication.domain.usecase.CreateReminderWithTimePickerUseCase
import com.example.myapplication.domain.usecase.DeleteMessageUseCase
import com.example.myapplication.domain.usecase.DeleteSelectedMessageUseCase
import com.example.myapplication.domain.usecase.GetFavoriteMessageUseCase
import com.example.myapplication.domain.usecase.GetMessagesUseCase
import com.example.myapplication.domain.usecase.GetSelectedMessageUseCase
import com.example.myapplication.domain.usecase.GetSelectedSoundUseCase
import com.example.myapplication.domain.usecase.SaveSelectedMessageUseCase
import com.example.myapplication.domain.usecase.UpdateMessageUseCase
import com.example.myapplication.model.data.provider.NotificationProvider
import com.example.myapplication.model.data.ReminderPreferences
import com.example.myapplication.model.data.ReminderScheduler
import com.example.myapplication.model.data.ReminderWorker
import com.example.myapplication.model.data.repository.ReminderRepository
import com.example.myapplication.viewmodel.HistoryViewModel
import com.example.myapplication.viewmodel.MainViewModel
import com.example.myapplication.viewmodel.MessagesPickerViewModel
import com.example.myapplication.viewmodel.MessagesViewModel
import com.example.myapplication.viewmodel.PermissionViewModel
import com.example.myapplication.viewmodel.SoundPickerViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.androidx.workmanager.dsl.worker
import org.koin.dsl.module

val appModule = module {
    factory { AddMessageUseCase(get()) }
    factory { CreateReminderUseCase(get()) }
    factory { CreateReminderWithTimePickerUseCase(get()) }
    factory { CreateReminderWithSFXUseCase(get()) }
    single<IDispatchersProvider> { DefaultDispatchersProvider() }
    factory { DeleteMessageUseCase(get()) }
    factory { DeleteSelectedMessageUseCase(get()) }
    single { FirstRunManager(androidContext()) }
    factory { GetMessagesUseCase(get()) }
    factory { GetFavoriteMessageUseCase(get()) }
    factory { GetSelectedMessageUseCase(get()) }
    factory { GetSelectedSoundUseCase(get()) }
    single { MessagesLocalDataSource(androidContext()) }
    single { ReminderLocalDataSource(androidContext()) }

    single<IMessagesRepository> { MessagesRepository(get()) }
    single { NotificationProvider() }
    single(createdAtStart = true) { NotificationChannelManager(androidContext()).createChannels() }
    // Preferences
    single { ReminderPreferences(androidContext()) }

    // Scheduler
    single { ReminderScheduler(androidContext(),get()) }

    // Repository
    single { ReminderRepository(get(), get(), get()) }
    factory { UpdateMessageUseCase(get()) }
    factory { SaveSelectedMessageUseCase(get()) }
    worker { ReminderWorker(androidContext(), get(), get()) }
    // ViewModel
    viewModel { MainViewModel(get(),get(), get(), get(), get(),get(),get(),get(), get()) }
    viewModel { MessagesViewModel(get(), get(), get(),get()) }
    viewModel { MessagesPickerViewModel(get(), get()) }
    viewModel { SoundPickerViewModel(get()) }
    viewModel { PermissionViewModel(get(), get()) }
    viewModel { HistoryViewModel(get()) }
}