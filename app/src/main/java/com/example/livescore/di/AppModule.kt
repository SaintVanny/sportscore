package com.example.livescore.di

import android.content.Context
import android.preference.PreferenceManager
import androidx.room.Room
import com.chuckerteam.chucker.api.Chucker
import com.chuckerteam.chucker.api.ChuckerCollector
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.chuckerteam.chucker.api.RetentionManager
import com.example.livescore.data.local.converters.Converters
import com.example.livescore.data.local.db.LivescoreDatabase
import com.example.livescore.data.remote.api.LivescoreApi
import com.example.livescore.data.remote.repository.MatchesRepositoryImpl
import com.example.livescore.domain.repository.MatchesRepository
import com.example.livescore.util.Constants
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlin.coroutines.coroutineContext

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideGson() = Gson()

    @Provides
    @Singleton
    fun provideConverters(gson: Gson) = Converters(gson)

    @Provides
    @Singleton
    fun provideForbesDatabase(
        @ApplicationContext context: Context,
        converters: Converters
    ): LivescoreDatabase {
        return Room.databaseBuilder(
            context,
            LivescoreDatabase::class.java,
            "livescore_db"
        )
            .addTypeConverter(converters)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideLIvescoreRepository(
        livescoreApi: LivescoreApi,
        livescoreDatabase: LivescoreDatabase,
        apiFootballApi: com.example.livescore.data.remote.api.ApiFootballApi,
        apiBasketballApi: com.example.livescore.data.remote.api.ApiBasketballApi,
        apiHockeyApi: com.example.livescore.data.remote.api.ApiHockeyApi,
        apiBaseballApi: com.example.livescore.data.remote.api.ApiBaseballApi,
        apiVolleyballApi: com.example.livescore.data.remote.api.ApiVolleyballApi
    ): MatchesRepository {
        return MatchesRepositoryImpl(
            livescoreApi = livescoreApi,
            matchesDao = livescoreDatabase.MatchesDao(),
            matchDetailsDao = livescoreDatabase.MatchDetailsDao(),
            apiFootballApi = apiFootballApi,
            apiBasketballApi = apiBasketballApi,
            apiHockeyApi = apiHockeyApi,
            apiBaseballApi = apiBaseballApi,
            apiVolleyballApi = apiVolleyballApi
        )
    }

    @Singleton
    @Provides
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)
    }



    @Provides
    @Singleton
    fun provideForbesListApi(okHttpClient: OkHttpClient): LivescoreApi {
        return Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
            .create(LivescoreApi::class.java)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(httpLoggingInterceptor: HttpLoggingInterceptor): OkHttpClient {
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(httpLoggingInterceptor)
            .callTimeout(15, TimeUnit.SECONDS)
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
        return okHttpClient.build()
    }

    // === API-Football v3 Configuration ===

    /**
     * Предоставить ApiFootballInterceptor для добавления x-apisports-key заголовка
     */
    @Provides
    @Singleton
    fun provideApiFootballInterceptor(): com.example.livescore.data.remote.interceptors.ApiFootballInterceptor {
        return com.example.livescore.data.remote.interceptors.ApiFootballInterceptor()
    }

    /**
     * Предоставить OkHttpClient для API-Football с interceptor
     */
    @Provides
    @Singleton
    @Named("ApiFootballClient")
    fun provideApiFootballOkHttpClient(
        httpLoggingInterceptor: HttpLoggingInterceptor,
        apiFootballInterceptor: com.example.livescore.data.remote.interceptors.ApiFootballInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(httpLoggingInterceptor)
            .addInterceptor(apiFootballInterceptor) // Добавляем interceptor для API-key
            .callTimeout(15, TimeUnit.SECONDS)
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Предоставить ApiFootballApi для работы с API-Football v3
     */
    @Provides
    @Singleton
    fun provideApiFootballApi(@Named("ApiFootballClient") okHttpClient: OkHttpClient): com.example.livescore.data.remote.api.ApiFootballApi {
        return Retrofit.Builder()
            .baseUrl(Constants.API_FOOTBALL_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
            .create(com.example.livescore.data.remote.api.ApiFootballApi::class.java)
    }

    // === API-Basketball v1 Configuration ===

    /**
     * Предоставить ApiBasketballInterceptor для добавления x-apisports-key заголовка
     */
    @Provides
    @Singleton
    fun provideApiBasketballInterceptor(): com.example.livescore.data.remote.interceptors.ApiBasketballInterceptor {
        return com.example.livescore.data.remote.interceptors.ApiBasketballInterceptor()
    }

    /**
     * Предоставить OkHttpClient для API-Basketball с interceptor
     */
    @Provides
    @Singleton
    @Named("ApiBasketballClient")
    fun provideApiBasketballOkHttpClient(
        httpLoggingInterceptor: HttpLoggingInterceptor,
        apiBasketballInterceptor: com.example.livescore.data.remote.interceptors.ApiBasketballInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(httpLoggingInterceptor)
            .addInterceptor(apiBasketballInterceptor) // Добавляем interceptor для API-key
            .callTimeout(15, TimeUnit.SECONDS)
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Предоставить ApiBasketballApi для работы с API-Basketball v1
     */
    @Provides
    @Singleton
    fun provideApiBasketballApi(@Named("ApiBasketballClient") okHttpClient: OkHttpClient): com.example.livescore.data.remote.api.ApiBasketballApi {
        return Retrofit.Builder()
            .baseUrl(Constants.API_BASKETBALL_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
            .create(com.example.livescore.data.remote.api.ApiBasketballApi::class.java)
    }

    // === API-Hockey v1 Configuration ===

    /**
     * Предоставить ApiHockeyInterceptor для добавления x-apisports-key заголовка
     */
    @Provides
    @Singleton
    fun provideApiHockeyInterceptor(): com.example.livescore.data.remote.interceptors.ApiHockeyInterceptor {
        return com.example.livescore.data.remote.interceptors.ApiHockeyInterceptor()
    }

    /**
     * Предоставить OkHttpClient для API-Hockey с interceptor
     */
    @Provides
    @Singleton
    @Named("ApiHockeyClient")
    fun provideApiHockeyOkHttpClient(
        httpLoggingInterceptor: HttpLoggingInterceptor,
        apiHockeyInterceptor: com.example.livescore.data.remote.interceptors.ApiHockeyInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(httpLoggingInterceptor)
            .addInterceptor(apiHockeyInterceptor) // Добавляем interceptor для API-key
            .callTimeout(15, TimeUnit.SECONDS)
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Предоставить ApiHockeyApi для работы с API-Hockey v1
     */
    @Provides
    @Singleton
    fun provideApiHockeyApi(@Named("ApiHockeyClient") okHttpClient: OkHttpClient): com.example.livescore.data.remote.api.ApiHockeyApi {
        return Retrofit.Builder()
            .baseUrl(Constants.API_HOCKEY_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
            .create(com.example.livescore.data.remote.api.ApiHockeyApi::class.java)
    }

    // === API-Baseball v1.0.9 Configuration ===

    /**
     * Предоставить ApiBaseballInterceptor для добавления x-apisports-key заголовка
     */
    @Provides
    @Singleton
    fun provideApiBaseballInterceptor(): com.example.livescore.data.remote.interceptors.ApiBaseballInterceptor {
        return com.example.livescore.data.remote.interceptors.ApiBaseballInterceptor()
    }

    /**
     * Предоставить OkHttpClient для API-Baseball с interceptor
     */
    @Provides
    @Singleton
    @Named("ApiBaseballClient")
    fun provideApiBaseballOkHttpClient(
        httpLoggingInterceptor: HttpLoggingInterceptor,
        apiBaseballInterceptor: com.example.livescore.data.remote.interceptors.ApiBaseballInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(httpLoggingInterceptor)
            .addInterceptor(apiBaseballInterceptor) // Добавляем interceptor для API-key
            .callTimeout(15, TimeUnit.SECONDS)
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Предоставить ApiBaseballApi для работы с API-Baseball v1.0.9
     */
    @Provides
    @Singleton
    fun provideApiBaseballApi(@Named("ApiBaseballClient") okHttpClient: OkHttpClient): com.example.livescore.data.remote.api.ApiBaseballApi {
        return Retrofit.Builder()
            .baseUrl(Constants.API_BASEBALL_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
            .create(com.example.livescore.data.remote.api.ApiBaseballApi::class.java)
    }

    // === API-Volleyball v1.0.1 Configuration ===

    /**
     * Предоставить ApiVolleyballInterceptor для добавления x-apisports-key заголовка
     */
    @Provides
    @Singleton
    fun provideApiVolleyballInterceptor(): com.example.livescore.data.remote.interceptors.ApiVolleyballInterceptor {
        return com.example.livescore.data.remote.interceptors.ApiVolleyballInterceptor()
    }

    /**
     * Предоставить OkHttpClient для API-Volleyball с interceptor
     */
    @Provides
    @Singleton
    @Named("ApiVolleyballClient")
    fun provideApiVolleyballOkHttpClient(
        httpLoggingInterceptor: HttpLoggingInterceptor,
        apiVolleyballInterceptor: com.example.livescore.data.remote.interceptors.ApiVolleyballInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(httpLoggingInterceptor)
            .addInterceptor(apiVolleyballInterceptor) // Добавляем interceptor для API-key
            .callTimeout(15, TimeUnit.SECONDS)
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Предоставить ApiVolleyballApi для работы с API-Volleyball v1.0.1
     */
    @Provides
    @Singleton
    fun provideApiVolleyballApi(@Named("ApiVolleyballClient") okHttpClient: OkHttpClient): com.example.livescore.data.remote.api.ApiVolleyballApi {
        return Retrofit.Builder()
            .baseUrl(Constants.API_VOLLEYBALL_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
            .create(com.example.livescore.data.remote.api.ApiVolleyballApi::class.java)
    }

    // === Favourites DAO providers ===

    /**
     * Предоставить FavouriteTeamsDao для работы с избранными командами
     */
    @Provides
    @Singleton
    fun provideFavouriteTeamsDao(database: LivescoreDatabase) = database.FavouriteTeamsDao()

    /**
     * Предоставить FavouritePlayersDao для работы с избранными игроками
     */
    @Provides
    @Singleton
    fun provideFavouritePlayersDao(database: LivescoreDatabase) = database.FavouritePlayersDao()

    /**
     * Предоставить FavouriteTournamentsDao для работы с избранными турнирами
     */
    @Provides
    @Singleton
    fun provideFavouriteTournamentsDao(database: LivescoreDatabase) = database.FavouriteTournamentsDao()

    // === Favourites Repository ===

    /**
     * Предоставить FavouritesRepository для работы с избранным
     */
    @Provides
    @Singleton
    fun provideFavouritesRepository(
        teamsDao: com.example.livescore.data.local.dao.FavouriteTeamsDao,
        playersDao: com.example.livescore.data.local.dao.FavouritePlayersDao,
        tournamentsDao: com.example.livescore.data.local.dao.FavouriteTournamentsDao
    ): com.example.livescore.domain.repository.FavouritesRepository {
        return com.example.livescore.data.remote.repository.FavouritesRepositoryImpl(
            teamsDao = teamsDao,
            playersDao = playersDao,
            tournamentsDao = tournamentsDao
        )
    }
}
