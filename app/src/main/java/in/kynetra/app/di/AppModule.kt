package `in`.kynetra.app.di

import android.content.Context
import androidx.room.Room
import `in`.kynetra.app.data.local.database.AppDatabase
import `in`.kynetra.app.data.local.prefs.SecurePrefs
import `in`.kynetra.app.data.remote.api.KynetraApi
import `in`.kynetra.app.data.repository.BookmarkRepositoryImpl
import `in`.kynetra.app.data.repository.NoticeRepositoryImpl
import `in`.kynetra.app.data.repository.UpdateRepositoryImpl
import `in`.kynetra.app.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.newCoroutineContext
import javax.inject.Singleton
import retrofit2.Retrofit
import retrofit2.converter.kotlin.serialization.jsonConverterFactory
import kotlinx.serialization.json.Json

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Singleton
    @Provides
    fun provideSecurePrefs(@ApplicationContext context: Context): SecurePrefs {
        return SecurePrefs(context)
    }

    @Singleton
    @Provides
    fun provideCoroutineScope(): CoroutineScope {
        @OptIn(ExperimentalCoroutinesApi::class)
        val context = SupervisorJob() + Dispatchers.Default
        return CoroutineScope(context)
    }

    @Singleton
    @Provides
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://kynetra.in")
            .addConverterFactory(jsonConverterFactory(Json { ignoreUnknownKeys = true }))
            .build()
    }

    @Singleton
    @Provides
    fun provideApi(retrofit: Retrofit): KynetraApi {
        return retrofit.create(KynetraApi::class.java)
    }

    @Singleton
    @Provides
    fun provideGetNotices(
        repo: NoticeRepositoryImpl
    ): GetNotices = repo

    @Singleton
    @Provides
    fun provideGetNoticeDetail(
        repo: NoticeRepositoryImpl
    ): GetNoticeDetail = repo

    @Singleton
    @Provides
    fun provideSearchNotices(
        repo: NoticeRepositoryImpl
    ): SearchNotices = repo

    @Singleton
    @Provides
    fun provideToggleBookmark(
        repo: BookmarkRepositoryImpl
    ): ToggleBookmark = repo

    @Singleton
    @Provides
    fun provideGetBookmarks(
        repo: BookmarkRepositoryImpl
    ): GetBookmarks = repo

    @Singleton
    @Provides
    fun provideCheckForUpdates(
        repo: UpdateRepositoryImpl
    ): CheckForUpdates = repo
}
