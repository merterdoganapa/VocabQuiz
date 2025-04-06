package com.mea.vocabquiz

import com.mea.core_navigation.Navigator
import com.mea.vocabquiz.navigation.DefaultNavigator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object AppModule {

    @Provides
    @Singleton
    fun provideProvider(): com.mea.core_navigation.Navigator.Provider {
        return DefaultNavigator()
    }
}