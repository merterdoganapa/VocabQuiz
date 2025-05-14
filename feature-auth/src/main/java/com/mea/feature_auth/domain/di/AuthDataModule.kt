package com.mea.feature_auth.domain.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.google.android.gms.auth.api.identity.Identity
import com.mea.core_data.data.TokenManager
import com.mea.core_data.data.UserManager
import com.mea.feature_auth.GoogleAuthUiClient
import com.mea.feature_auth.data.repository.AuthRepositoryImpl
import com.mea.feature_auth.domain.repository.AuthRepository
import com.mea.feature_auth.domain.usecase.CheckUserUseCase
import com.mea.feature_auth.domain.usecase.LoginUseCase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthDataModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository
}

@Module
@InstallIn(SingletonComponent::class)
object LoginModule {

    @Provides
    fun provideLoginUseCase(repository: AuthRepository): LoginUseCase {
        return LoginUseCase(repository)
    }

    @Provides
    fun provideCheckUserUseCase(): CheckUserUseCase {
        return CheckUserUseCase()
    }

    @Provides
    @Singleton
    fun provideGoogleAuthUiClient(
        @ApplicationContext context: Context,
        tokenManager: TokenManager,
        userManager: UserManager
    ): GoogleAuthUiClient {
        return GoogleAuthUiClient(
            oneTapClient = Identity.getSignInClient(context),
            tokenManager = tokenManager,
            userManager = userManager
        )
    }

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }

    @Provides
    @Singleton
    fun provideTokenManager(
        @ApplicationContext context: Context,
        dataStore: DataStore<Preferences>
    ): TokenManager {
        return TokenManager(context, dataStore)
    }

}