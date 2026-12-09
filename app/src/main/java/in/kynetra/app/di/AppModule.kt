package `in`.kynetra.app.di

import android.content.Context
import androidx.room.Room
import `in`.kynetra.app.data.local.database.AppDatabase
import `in`.kynetra.app.data.local.database.dao.RecentSearchDao
import `in`.kynetra.app.data.local.prefs.SecurePrefs
import `in`.kynetra.app.data.remote.api.KynetraApi
import `in`.kynetra.app.data.repository.BookmarkRepositoryImpl
import `in`.kynetra.app.data.repository.NoticeRepositoryImpl
import `in`.kynetra.app.data.repository.SearchRepositoryImpl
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
import okhttp3.Cache
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import `in`.kynetra.app.security.CertificatePinning
import javax.inject.Singleton
import kotlin.concurrent.thread
import retrofit2.Retrofit
import retrofit2.converter.kotlin.serialization.jsonConverterFactory
import kotlinx.serialization.json.Json
import java.io.File
import java.util.concurrent.TimeUnit

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val DISK_CACHE_SIZE = 50 * 1024 * 1024L // 50 MB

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
    fun provideOkHttpClient(@ApplicationContext context: Context): OkHttpClient {
        val cacheDir = File(context.cacheDir, "http_cache")
        val cache = Cache(cacheDir, DISK_CACHE_SIZE)

        val client = OkHttpClient.Builder()
            .cache(cache)
            .connectionPool(ConnectionPool(maxIdleConnections = 5, keepAliveDuration = 300L, TimeUnit.SECONDS))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
            .addInterceptor { chain ->
                val request = chain.request()
                    .newBuilder()
                    .header("Accept", "application/json")
                    .header("Accept-Encoding", "gzip")
                    .header("Cache-Control", "max-stale=86400")
                    .build()
                chain.proceed(request)
            }
            .build()

        return CertificatePinning.createPinnedOkHttpClient(client)
    }

    @Singleton
    @Provides
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://kynetra.in")
            .client(okHttpClient)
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
    fun provideGetNotices(repo: NoticeRepositoryImpl): GetNotices = repo

    @Singleton
    @Provides
    fun provideGetNoticeDetail(repo: NoticeRepositoryImpl): GetNoticeDetail = repo

    @Singleton
    @Provides
    fun provideSearchNotices(repo: NoticeRepositoryImpl): SearchNotices = repo

    @Singleton
    @Provides
    fun provideSaveRecentSearch(repo: SearchRepositoryImpl): SaveRecentSearch = repo

    @Singleton
    @Provides
    fun provideGetRecentSearches(repo: SearchRepositoryImpl): GetRecentSearches = repo

    @Singleton
    @Provides
    fun provideClearRecentSearches(repo: SearchRepositoryImpl): ClearRecentSearches = repo

    @Singleton
    @Provides
    fun provideToggleBookmark(repo: BookmarkRepositoryImpl): ToggleBookmark = repo

    @Singleton
    @Provides
    fun provideGetBookmarks(repo: BookmarkRepositoryImpl): GetBookmarks = repo

    @Singleton
    @Provides
    fun provideCheckForUpdates(repo: UpdateRepositoryImpl): CheckForUpdates = repo
}
