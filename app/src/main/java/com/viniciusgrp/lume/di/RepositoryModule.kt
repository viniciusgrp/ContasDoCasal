package com.viniciusgrp.lume.di

import com.viniciusgrp.lume.data.repository.FinanceRepository
import com.viniciusgrp.lume.data.repository.NotificationRepository
import com.viniciusgrp.lume.data.repository.RoomFinanceRepository
import com.viniciusgrp.lume.data.repository.RoomNotificationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindFinanceRepository(impl: RoomFinanceRepository): FinanceRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(impl: RoomNotificationRepository): NotificationRepository
}
