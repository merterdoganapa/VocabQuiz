package com.mea.feature_auth.domain.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.google.android.gms.auth.api.identity.Identity
import com.google.firebase.auth.FirebaseAuth
import com.mea.core_data.data.TokenCleaner
import com.mea.core_data.data.TokenManager
import com.mea.core_data.data.UserManager
import com.mea.core_data.isInternetAvailable
import com.mea.feature_auth.AuthClient
import com.mea.feature_auth.ConnectivityInfo
import com.mea.feature_auth.GoogleAuthUiClient
import com.mea.feature_auth.ui.SessionChecker
import com.mea.feature_auth.data.repository.AuthRepositoryImpl
import com.mea.feature_auth.domain.repository.AuthRepository
import com.mea.feature_auth.domain.usecase.CheckUserUseCase
import com.mea.feature_auth.domain.usecase.LoginUseCase
import com.mea.core_network.IdTokenProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.tasks.await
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

    @Provides
    fun provideAuthClient(client: GoogleAuthUiClient): AuthClient = client

    @Provides
    fun provideSessionChecker(useCase: CheckUserUseCase): SessionChecker = useCase

    @Provides
    fun provideTokenCleaner(tokenManager: TokenManager): TokenCleaner = tokenManager

    @Provides
    fun provideConnectivityInfo(@ApplicationContext context: Context): ConnectivityInfo =
        object : ConnectivityInfo {
            override fun isOnline() = context.isInternetAvailable()
            override fun offlineMessage() =
                context.getString(com.mea.core_data.R.string.check_internet_connection)
        }
    @Provides
    @Singleton
    fun provideIdTokenProvider(): IdTokenProvider = IdTokenProvider {
        FirebaseAuth.getInstance().currentUser?.getIdToken(false)?.await()?.token
    }
}
