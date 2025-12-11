package io.github.ztrahmet.atacampussafety.di

/*
 * Copyright (c) 2025 AtaCampusSafety
 *
 * Authors: Ahmet Ozturk, Haci Dinc Celik
 * License: MIT License
 */

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.ztrahmet.atacampussafety.data.repository.FirestoreRepository
import io.github.ztrahmet.atacampussafety.data.repository.FirestoreRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindFirestoreRepository(
        firestoreRepositoryImpl: FirestoreRepositoryImpl
    ): FirestoreRepository
}