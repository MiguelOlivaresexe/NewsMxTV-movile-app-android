package com.newsmxtv.app.di

import com.newsmxtv.app.data.local.TokenStorage
import com.newsmxtv.app.data.remote.*
import com.newsmxtv.app.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthRepository(
        authApi: AuthApi,
        tokenStorage: TokenStorage,
    ): AuthRepository = AuthRepository(authApi, tokenStorage)

    @Provides
    @Singleton
    fun provideNewsRepository(newsApi: NewsApi): NewsRepository =
        NewsRepository(newsApi)

    @Provides
    @Singleton
    fun provideCategoriesRepository(categoriesApi: CategoriesApi): CategoriesRepository =
        CategoriesRepository(categoriesApi)

    @Provides
    @Singleton
    fun provideBookmarksRepository(bookmarksApi: BookmarksApi): BookmarksRepository =
        BookmarksRepository(bookmarksApi)
}
