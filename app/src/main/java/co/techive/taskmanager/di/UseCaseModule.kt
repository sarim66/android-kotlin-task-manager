package co.techive.taskmanager.di

import co.techive.taskmanager.domain.usecase.FilterTasksUseCase
import co.techive.taskmanager.domain.usecase.SortTasksUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun provideFilterTasksUseCase(): FilterTasksUseCase {
        return FilterTasksUseCase()
    }

    @Provides
    @Singleton
    fun provideSortTasksUseCase(): SortTasksUseCase {
        return SortTasksUseCase()
    }
}