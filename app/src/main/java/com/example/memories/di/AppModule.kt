package com.example.memories.di

import android.content.Context
import android.util.Log
import androidx.room.Room
import androidx.work.WorkManager
import com.example.memories.BuildConfig
import com.example.memories.core.data.data_source.CameraSettingsDatastore
import com.example.memories.core.data.data_source.media.MediaManager
import com.example.memories.core.data.data_source.OtherSettingsDatastore
import com.example.memories.core.data.data_source.notification.NotificationService
import com.example.memories.core.data.data_source.room.dao.MediaDao
import com.example.memories.core.data.data_source.room.dao.MemoryDao
import com.example.memories.core.data.data_source.room.dao.MemoryTagCrossRefDao
import com.example.memories.core.data.data_source.room.dao.SearchDao
import com.example.memories.core.data.data_source.room.dao.TagDao
import com.example.memories.core.data.data_source.room.database.MemoryDatabase
import com.example.memories.core.data.data_source.room.migrations.MEMORY_MIGRATION_1_2
import com.example.memories.core.data.data_source.room.migrations.MEMORY_MIGRATION_2_3
import com.example.memories.core.data.data_source.room.migrations.MEMORY_MIGRATION_3_4
import com.example.memories.core.data.data_source.room.migrations.MEMORY_MIGRATION_4_5
import com.example.memories.core.domain.repository.TagRepository
import com.example.memories.core.domain.usecase.GetThemeUseCase
import com.example.memories.core.domain.usecase.SetThemeUseCase
import com.example.memories.core.domain.usecase.ThemeUseCase
import com.example.memories.feature.feature_other.data.repository.CameraSettingsRepositoryImpl
import com.example.memories.feature.feature_other.domain.repository.CameraSettingsRepository
import com.example.memories.feature.feature_other.domain.usecase.CameraSettingsUseCase
import com.example.memories.feature.feature_camera.data.data_source.CameraManager
import com.example.memories.feature.feature_camera.data.repository.CameraRepositoryImpl
import com.example.memories.feature.feature_camera.domain.repository.CameraRepository
import com.example.memories.feature.feature_camera.domain.usecase.BindToCameraUseCase
import com.example.memories.feature.feature_camera.domain.usecase.CameraUseCases
import com.example.memories.feature.feature_camera.domain.usecase.CancelRecordingUseCase
import com.example.memories.feature.feature_camera.domain.usecase.GetCameraSettingsUseCase
import com.example.memories.feature.feature_camera.domain.usecase.GetZoomRangeUseCase
import com.example.memories.feature.feature_camera.domain.usecase.PauseRecordingUseCase
import com.example.memories.feature.feature_camera.domain.usecase.ResumeRecordingUseCase
import com.example.memories.feature.feature_camera.domain.usecase.SetAspectRatioUseCase
import com.example.memories.feature.feature_camera.domain.usecase.SetSurfaceCallbackUseCase
import com.example.memories.feature.feature_camera.domain.usecase.StopRecordingUseCase
import com.example.memories.feature.feature_camera.domain.usecase.TakeMediaUseCase
import com.example.memories.feature.feature_camera.domain.usecase.TapToFocusUseCase
import com.example.memories.feature.feature_camera.domain.usecase.TorchToggleUseCase
import com.example.memories.feature.feature_camera.domain.usecase.ZoomUseCase
import com.example.memories.feature.feature_feed.data.repository.RecentSearchRepositoryImpl
import com.example.memories.feature.feature_feed.domain.repository.RecentSearchRepository
import com.example.memories.feature.feature_feed.domain.usecase.feed_usecase.FeedUseCaseWrapper
import com.example.memories.feature.feature_feed.domain.usecase.feed_usecase.GetFeedUseCase
import com.example.memories.feature.feature_feed.domain.usecase.feed_usecase.DeleteUseCase
import com.example.memories.core.domain.usecase.GetMemoryByIdUseCase
import com.example.memories.feature.feature_feed.domain.usecase.feed_usecase.SearchByTitleUseCase
import com.example.memories.feature.feature_feed.domain.usecase.feed_usecase.ToggleFavouriteUseCase
import com.example.memories.feature.feature_feed.domain.usecase.feed_usecase.ToggleHiddenUseCase
import com.example.memories.feature.feature_feed.domain.usecase.search_usecase.FetchRecentSearchUseCase
import com.example.memories.feature.feature_feed.domain.usecase.search_usecase.SaveSearchIdUseCase
import com.example.memories.core.data.repository.MediaRepositoryImpl
import com.example.memories.core.domain.repository.MediaRepository
import com.example.memories.core.domain.usecase.DownloadVideoUseCase
import com.example.memories.core.domain.usecase.DownloadWithBitmapUseCase
import com.example.memories.feature.feature_media_edit.domain.usecase.MediaUseCases
import com.example.memories.feature.feature_media_edit.domain.usecase.SaveBitmapToInternalStorageUseCase
import com.example.memories.feature.feature_media_edit.domain.usecase.UriToBitmapUseCase
import com.example.memories.core.data.repository.MemoryRepositoryImpl
import com.example.memories.core.domain.repository.MemoryRepository
import com.example.memories.core.domain.repository.MemoryMediaRepository
import com.example.memories.core.data.repository.MemoryMediaRepositoryImpl
import com.example.memories.core.domain.usecase.AddTagUseCase
import com.example.memories.core.domain.usecase.GetSyncSummaryUseCase
import com.example.memories.core.domain.usecase.FetchTagUseCase
import com.example.memories.core.domain.usecase.FetchTagsByLabelUseCase
import com.example.memories.core.data.repository.TagRepositoryImpl
import com.example.memories.core.domain.usecase.DeleteTagUseCase
import com.example.memories.core.domain.usecase.UpdateTagUseCase
import com.example.memories.feature.feature_feed.domain.usecase.TagWithMemoryUseCaseWrapper
import com.example.memories.feature.feature_feed.domain.usecase.search_usecase.FetchMemoryByTagUseCase
import com.example.memories.feature.feature_feed.domain.usecase.search_usecase.FetchOnThisDayUseCase
import com.example.memories.feature.feature_feed.domain.usecase.tag_usecase.GetTagsWithMemoryCountBySearchUseCase
import com.example.memories.feature.feature_feed.domain.usecase.tag_usecase.GetTagMemoryCountUseCase
import com.example.memories.feature.feature_feed.domain.usecase.tag_usecase.GetTagsWithMemoryCountUseCase
import com.example.memories.feature.feature_feed.domain.usecase.tag_usecase.TagUseCaseWrapper
import com.example.memories.feature.feature_media_edit.domain.usecase.ComposeShaderUseCase
import com.example.memories.feature.feature_media_edit.domain.usecase.DownloadBitmapToSharedUseCase
import com.example.memories.feature.feature_media_edit.domain.usecase.SaveBitmapToCacheUseCase
import com.example.memories.feature.feature_media_edit.domain.usecase.SaveToCacheStorageWithBitmapUseCase
import com.example.memories.feature.feature_memory.domain.usecase.MemoryCreateUseCase
import com.example.memories.feature.feature_memory.domain.usecase.MemoryUpdateUseCase
import com.example.memories.feature.feature_memory.data.data_source.ImageTagSuggester
import com.example.memories.feature.feature_memory.data.repository.TagSuggestionRepositoryImpl
import com.example.memories.feature.feature_memory.domain.repository.TagSuggestionRepository
import com.example.memories.feature.feature_memory.domain.usecase.MemoryUseCase
import com.example.memories.feature.feature_memory.domain.usecase.SuggestTagsUseCase
import com.example.memories.feature.feature_other.domain.usecase.AnalyticsUseCases
import com.example.memories.feature.feature_other.domain.usecase.GetDailyStatsUseCase
import com.example.memories.feature.feature_other.domain.usecase.GetMediaBreakdownUseCase
import com.example.memories.feature.feature_other.domain.usecase.GetTopTagsUseCase
import com.example.memories.feature.feature_other.domain.usecase.GetTotalMemoryCountUseCase
import com.example.memories.core.data.data_source.alarm.AlarmManagerService
import com.example.memories.core.data.data_source.notification.MemoryNotificationSchedulerImpl
import com.example.memories.core.data.data_source.remote.ApiKeyInterceptor
import com.example.memories.core.data.data_source.remote.RemoteMediaService
import com.example.memories.core.data.data_source.room.migrations.MEMORY_MIGRATION_5_6
import com.example.memories.core.data.data_source.room.migrations.MEMORY_MIGRATION_6_7
import com.example.memories.core.data.data_source.room.migrations.MEMORY_MIGRATION_7_8
import com.example.memories.core.data.data_source.room.migrations.MEMORY_MIGRATION_8_9
import com.example.memories.core.data.data_source.room.migrations.MEMORY_MIGRATION_9_10
import com.example.memories.core.data.data_source.room.migrations.MEMORY_MIGRATION_10_11
import com.example.memories.core.data.repository.AppSettingRepositoryImpl
import com.example.memories.core.domain.repository.AppSettingRepository
import com.example.memories.core.domain.repository.MemoryNotificationScheduler
import com.example.memories.core.domain.usecase.FetchRemoteImagesUseCase
import com.example.memories.core.domain.usecase.FetchRemoteVideosUseCase
import com.example.memories.core.domain.usecase.InvokeNotificationUseCase
import com.example.memories.feature.feature_feed.domain.usecase.feed_usecase.SaveToCacheStorageWithUriUseCase
import com.example.memories.feature.feature_feed.domain.usecase.hidden_usecase.GetHiddenFeedUseCase
import com.example.memories.feature.feature_feed.domain.usecase.hidden_usecase.GetHiddenMemoryCountUseCase
import com.example.memories.feature.feature_feed.domain.usecase.hidden_usecase.DeleteAllHiddenMemoriesUseCase
import com.example.memories.feature.feature_feed.domain.usecase.hidden_usecase.HiddenUseCase
import com.example.memories.feature.feature_feed.domain.usecase.history_usecase.FetchTodayMemoriesUseCase
import com.example.memories.feature.feature_feed.domain.usecase.search_usecase.DeleteAllSearchUseCase
import com.example.memories.feature.feature_feed.domain.usecase.search_usecase.DeleteSearchByIdUseCase
import com.example.memories.feature.feature_feed.domain.usecase.search_usecase.FetchMemoryByIdsUseCase
import com.example.memories.feature.feature_feed.domain.usecase.search_usecase.SearchMemoriesPagedUseCase
import com.example.memories.feature.feature_feed.domain.usecase.search_usecase.FetchRecentMemoriesUseCase
import com.example.memories.feature.feature_feed.domain.usecase.search_usecase.SearchUseCase
import com.example.memories.feature.feature_feed.presentation.common.MemoryActionHandler
import com.example.memories.core.domain.usecase.GenerateSharableUriUseCase
import com.example.memories.core.domain.usecase.SaveRemoteMediaUseCase
import com.example.memories.feature.feature_feed.domain.usecase.history_usecase.HistoryUseCaseWrapper
import com.example.memories.feature.feature_notifications.domain.usecase.NotificationUseCase
import com.example.memories.feature.feature_notifications.domain.usecase.SetAllNotificationsUseCase
import com.example.memories.feature.feature_notifications.domain.usecase.SetOnThisDayNotificationUseCase
import com.example.memories.feature.feature_notifications.domain.usecase.SetReminderNotificationUseCase
import com.example.memories.feature.feature_notifications.domain.usecase.SetReminderTimeUseCase
import com.example.memories.feature.feature_other.data.remote.GithubCacheInterceptor
import com.example.memories.feature.feature_other.data.remote.GithubService
import com.example.memories.feature.feature_other.data.repository.GithubServiceImpl
import com.example.memories.feature.feature_other.data.repository.SystemRepositoryImpl
import com.example.memories.feature.feature_other.data.repository.data_source.SystemManager
import com.example.memories.feature.feature_other.domain.repository.RemoteUserService
import com.example.memories.feature.feature_other.domain.repository.SystemRepository
import com.example.memories.feature.feature_other.domain.usecase.DeleteCacheUseCase
import com.example.memories.feature.feature_other.domain.usecase.GetMediaPagedUseCase
import com.example.memories.feature.feature_other.domain.usecase.GetMediaSizeByMonthUseCase
import com.example.memories.feature.feature_other.domain.usecase.GetVideoDurationUseCase
import com.example.memories.feature.feature_other.domain.usecase.GetStorageStatsUseCase
import com.example.memories.feature.feature_other.domain.usecase.MediaManagementUseCaseWrapper
import com.example.memories.feature.feature_other.domain.usecase.SystemUseCaseWrapper
import com.example.memories.core.domain.usecase.ToggleMediaFavouriteUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import okhttp3.Cache
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.io.File
import javax.inject.Singleton
import kotlin.jvm.java
import retrofit2.converter.gson.GsonConverterFactory


@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideCameraManager(
        @ApplicationContext context: Context
    ) = CameraManager(context)

    @Provides
    @Singleton
    fun provideCameraRepository(
        cameraManager: CameraManager,
        cameraSettingsDatastore: CameraSettingsDatastore,
        mediaManager: MediaManager
    ): CameraRepository {
        return CameraRepositoryImpl(cameraManager,mediaManager, cameraSettingsDatastore)
    }

    @Provides
    @Singleton
    fun provideUseCase(repository: CameraRepository): CameraUseCases {
        return CameraUseCases(
            SetSurfaceCallbackUseCase(repository),
            BindToCameraUseCase(repository),
            TorchToggleUseCase(repository),
            ZoomUseCase(repository),
            GetZoomRangeUseCase(repository),
            TakeMediaUseCase(repository),
            SetAspectRatioUseCase(repository),
            TapToFocusUseCase(repository),
            ResumeRecordingUseCase(repository),
            PauseRecordingUseCase(repository),
            StopRecordingUseCase(repository),
            CancelRecordingUseCase(repository),
            GetCameraSettingsUseCase(repository)
        )
    }

    @Provides
    @Singleton
    fun provideMediaManager(
        @ApplicationContext context: Context
    ) = MediaManager(context)

    @Provides
    @Singleton
    fun provideMediaRepository(mediaManager: MediaManager, remoteMediaService: RemoteMediaService): MediaRepository {
        return MediaRepositoryImpl(
            mediaManager,
            remoteMediaService = remoteMediaService
        )
    }

    @Provides
    @Singleton
    fun provideRecentSearchRepository(search: SearchDao): RecentSearchRepository {
        return RecentSearchRepositoryImpl(search)
    }

    @Provides
    @Singleton
    fun provideSearchDao(
        database: MemoryDatabase
    ): SearchDao = database.searchDao


    @Provides
    @Singleton
    fun provideMediaUseCase(repository: MediaRepository): MediaUseCases {
        return MediaUseCases(
            uriToBitmapUseCase = UriToBitmapUseCase(repository),
            downloadWithBitmap = DownloadWithBitmapUseCase(repository),
            saveBitmapToInternalStorageUseCase = SaveBitmapToInternalStorageUseCase(repository),
            downloadVideoUseCase = DownloadVideoUseCase(repository),
            composeShaderUseCase = ComposeShaderUseCase(repository),
            saveToCacheStorageWithBitmapUseCase = SaveToCacheStorageWithBitmapUseCase(repository),
            generateSharableUriUseCase = GenerateSharableUriUseCase(repository),
            fetchRemoteImagesUseCase = FetchRemoteImagesUseCase(repository),
            fetchRemoteVideosUseCase = FetchRemoteVideosUseCase(repository),
            saveRemoteMediaUseCase = SaveRemoteMediaUseCase(repository)
        )
    }

//    @Provides
//    @Singleton
//    fun provideMediaFeedRepository(mediaManager: MediaManager): MediaFeedRepository {
//        return MediaFeedRepositoryImpl(mediaManager)
//    }

//    @Provides
//    @Singleton
//    fun provideFeedMediaUseCase(repository: MediaFeedRepository): MediaFeedUseCases {
//        return MediaFeedUseCases(
//            fetchMediaFromSharedUseCase = FetchMediaFromSharedUseCase(repository),
//            deleteMediaUseCase = DeleteMediaUseCase(repository),
//            deleteMediasUseCase = DeleteMediasUseCase(repository),
//            sharedUriToInternalUriUseCase = SharedUriToInternalUriUseCase(repository),
//            getMediaThumbnailUseCase = GetMediaThumbnailUseCase(repository)
//        )
//    }

    @Provides
    @Singleton
    fun providesCameraSettingsDatastore(
        @ApplicationContext context: Context
    ): CameraSettingsDatastore {
        return CameraSettingsDatastore(context)
    }

    @Provides
    @Singleton
    fun provideCameraSettingsRepository(cameraSettingsDatastore: CameraSettingsDatastore): CameraSettingsRepository {
        return CameraSettingsRepositoryImpl(cameraSettingsDatastore)
    }

    @Provides
    @Singleton
    fun providesCameraSettingsUseCase(repository: CameraSettingsRepository): CameraSettingsUseCase {
        return CameraSettingsUseCase(repository)
    }

    @Provides
    @Singleton
    fun providesOtherSettingsDatastore(
        @ApplicationContext context: Context
    ): OtherSettingsDatastore {
        return OtherSettingsDatastore(context)
    }


    @Provides
    @Singleton
    fun providesThemeUseCase(repository: AppSettingRepository): ThemeUseCase {
        return ThemeUseCase(
            getThemeUseCase = GetThemeUseCase(repository),
            setThemeUseCase = SetThemeUseCase(repository)
        )
    }

    @Provides
    @Singleton
    fun providesMemoryDatabase(
        @ApplicationContext context: Context
    ): MemoryDatabase {
        return Room.databaseBuilder(
            context,
            MemoryDatabase::class.java,
            "memory-db"
        ).setQueryCallback(
            { sqlQuery, bindArgs ->
                Log.i("MemoryDatabase", "providesMemoryDatabase: ${sqlQuery.toString()}")
            },
            Dispatchers.IO.asExecutor()
        )
            .addMigrations(
                MEMORY_MIGRATION_1_2,
                MEMORY_MIGRATION_2_3,
                MEMORY_MIGRATION_3_4,
                MEMORY_MIGRATION_4_5,
                MEMORY_MIGRATION_5_6,
                MEMORY_MIGRATION_6_7,
                MEMORY_MIGRATION_7_8,
                MEMORY_MIGRATION_8_9,
                MEMORY_MIGRATION_9_10,
                MEMORY_MIGRATION_10_11
            )
            .build()
    }

    @Provides
    @Singleton
    fun providesMemoryDao(
        database: MemoryDatabase
    ): MemoryDao = database.memoryDao


    @Provides
    @Singleton
    fun providesMediaDao(
        database: MemoryDatabase
    ): MediaDao = database.mediaDao


    @Provides
    @Singleton
    fun providesTagDao(
        database: MemoryDatabase
    ): TagDao = database.tagDao

    @Provides
    @Singleton
    fun providesMemoryTagCrossRefDao(
        database: MemoryDatabase
    ): MemoryTagCrossRefDao = database.memoryTagCrossRefDao

    @Provides
    @Singleton
    fun providesMemoryRepository(
        mediaManager: MediaManager,
        memoryDao: MemoryDao,
        tagDao: TagDao,
        mediaDao: MediaDao,
    ): MemoryRepository {
        return MemoryRepositoryImpl(
            mediaManager = mediaManager,
            memoryDao = memoryDao,
            tagDao = tagDao,
            mediaDao = mediaDao,
        )
    }


    @Provides
    @Singleton
    fun providesTagRepository(
        tagDao: TagDao
    ): TagRepository {
        return TagRepositoryImpl(tagDao)
    }

    @Provides
    @Singleton
    fun providesMemoryMediaRepository(
        mediaDao: MediaDao
    ): MemoryMediaRepository {
        return MemoryMediaRepositoryImpl(mediaDao)
    }

    @Provides
    @Singleton
    fun providesMemoryUseCase(
        memoryRepository: MemoryRepository,
        tagRepository: TagRepository,
        mediaRepository: MediaRepository,
        tagSuggestionRepository: TagSuggestionRepository
    ): MemoryUseCase {
        return MemoryUseCase(
            createMemoryUseCase = MemoryCreateUseCase(memoryRepository),
            fetchTagUseCase = FetchTagUseCase(tagRepository),
            addTagUseCase = AddTagUseCase(tagRepository),
            fetchTagsByLabelUseCase = FetchTagsByLabelUseCase(tagRepository),
            fetchMemoryByIdUseCase = GetMemoryByIdUseCase(memoryRepository),
            updateMemoryUseCase = MemoryUpdateUseCase(memoryRepository),
            tagDeleteTagUseCase = DeleteTagUseCase(tagRepository),
            generateSharableUriUseCase = GenerateSharableUriUseCase(mediaRepository),
            suggestTagsUseCase = SuggestTagsUseCase(tagSuggestionRepository),
            fetchRemoteImagesUseCase = FetchRemoteImagesUseCase(mediaRepository),
            fetchRemoteVideosUseCase = FetchRemoteVideosUseCase(mediaRepository),
            saveRemoteMediaUseCase = SaveRemoteMediaUseCase(mediaRepository)
        )
    }

    @Provides
    @Singleton
    fun provideAnalyticsUseCases(
        memoryRepository: MemoryRepository,
        tagRepository: TagRepository
    ): AnalyticsUseCases {
        return AnalyticsUseCases(
            getDailyStats = GetDailyStatsUseCase(memoryRepository),
            getMediaBreakdown = GetMediaBreakdownUseCase(memoryRepository),
            getTotalMemoryCount = GetTotalMemoryCountUseCase(memoryRepository),
            getTopTags = GetTopTagsUseCase(tagRepository)
        )
    }

    @Provides
    @Singleton
    fun provideTagSuggestionRepository(
        imageTagSuggester: ImageTagSuggester
    ): TagSuggestionRepository {
        return TagSuggestionRepositoryImpl(imageTagSuggester)
    }

    @Provides
    @Singleton
    fun provideImageTagSuggester(
        @ApplicationContext context : Context
    ) : ImageTagSuggester {
        return ImageTagSuggester(context)
    }

    @Provides
    @Singleton
    fun providesGetSyncSummaryUseCase(
        appSettingRepository: AppSettingRepository,
        memoryRepository: MemoryRepository
    ): GetSyncSummaryUseCase {
        return GetSyncSummaryUseCase(appSettingRepository, memoryRepository)
    }

    @Provides
    @Singleton
    fun providesFeedUseCases(
        repository: MemoryRepository,
        tagRepository: TagRepository,
        mediaRepository: MediaRepository,
        getSyncSummaryUseCase: GetSyncSummaryUseCase,
    ): FeedUseCaseWrapper {
        return FeedUseCaseWrapper(
            getFeedUseCase = GetFeedUseCase(repository),
            toggleFavouriteUseCase = ToggleFavouriteUseCase(repository),
            toggleHiddenUseCase = ToggleHiddenUseCase(repository),
            getMemoryByIdUseCase = GetMemoryByIdUseCase(repository),
            deleteMemoryUseCase = DeleteUseCase(repository, mediaRepository),
            searchByTitleUseCase = SearchByTitleUseCase(repository),
            fetchTagUseCase = FetchTagUseCase(tagRepository),
            fetchMemoryByTagUseCase = FetchMemoryByTagUseCase(repository),
            fetchOnThisDataUseCase = FetchOnThisDayUseCase(repository),
            downloadWithBitmapUseCase = DownloadWithBitmapUseCase(mediaRepository),
            saveToCacheStorageWithUriUseCase = SaveToCacheStorageWithUriUseCase(mediaRepository),
            getShareableUriUseCase = GenerateSharableUriUseCase(mediaRepository),
            downloadVideoUseCase = DownloadVideoUseCase(mediaRepository),
            saveBitmapToCacheUseCase = SaveBitmapToCacheUseCase(mediaRepository),
            downloadBitmapToSharedUseCase = DownloadBitmapToSharedUseCase(mediaRepository),
            getSyncSummaryUseCase = getSyncSummaryUseCase,
        )

    }

    @Provides
    @Singleton
    fun providesHistoryUseCaseWrapper(
        repository: MemoryRepository
    ): HistoryUseCaseWrapper {
        return HistoryUseCaseWrapper(
            fetchTodayMemoriesUseCase = FetchTodayMemoriesUseCase(repository),
            fetchAllMemories = GetFeedUseCase(repository)
        )
    }

    @Provides
    @Singleton
    fun provideTagsUseCaseWrapper(
        repository: TagRepository
    ): TagUseCaseWrapper {
        return TagUseCaseWrapper(
            getTagsWithMemoryCountUseCase = GetTagsWithMemoryCountUseCase(repository),
            deleteTagUseCase = DeleteTagUseCase(repository),
            getTagsWithMemoryCountBySearchUseCase = GetTagsWithMemoryCountBySearchUseCase(repository),
            addTagUseCase = AddTagUseCase(repository),
            updateTagUseCase = UpdateTagUseCase(repository)
        )
    }

    @Provides
    @Singleton
    fun provideTagWithMemoryUseCaseWrapper(
        tagRepository: TagRepository,
        memoryRepository: MemoryRepository
    ): TagWithMemoryUseCaseWrapper {
        return TagWithMemoryUseCaseWrapper(
            fetchMemoryByTagUseCase = FetchMemoryByTagUseCase(memoryRepository),
            deleteTagUseCase = DeleteTagUseCase(tagRepository),
            getTagMemoryCountUseCase = GetTagMemoryCountUseCase(tagRepository)
        )
    }


    @Provides
    @Singleton
    fun provideNotificationUseCase(
        repository: AppSettingRepository,
        scheduler: MemoryNotificationScheduler
    ): NotificationUseCase {
        return NotificationUseCase(
            setAllNotificationsUseCase = SetAllNotificationsUseCase(repository, scheduler),
            setReminderNotificationUseCase = SetReminderNotificationUseCase(repository, scheduler),
            setOnThisDayNotificationUseCase = SetOnThisDayNotificationUseCase(
                repository,
                scheduler
            ),
            setReminderTimeUseCase = SetReminderTimeUseCase(repository, scheduler)
        )

    }

    @Provides
    @Singleton
    fun provideInvokeNotificationUseCase(
        repository: AppSettingRepository,
        scheduler: MemoryNotificationScheduler
    ): InvokeNotificationUseCase {
        return InvokeNotificationUseCase(repository, scheduler)
    }

    @Provides
    @Singleton
    fun provideMemoryNotificationScheduler(
        workManager: WorkManager,
        alarmManagerService: AlarmManagerService,
        notificationService: NotificationService
    ): MemoryNotificationScheduler {
        return MemoryNotificationSchedulerImpl(
            workManager = workManager,
            alarmManagerService = alarmManagerService,
            notificationService = notificationService
        )

    }

    @Provides
    @Singleton
    fun provideAlarmManagerService(
        @ApplicationContext context: Context
    ): AlarmManagerService {
        return AlarmManagerService(context)
    }

    @Provides
    @Singleton
    fun provideNotificationService(
        @ApplicationContext context: Context
    ): NotificationService {
        return NotificationService(
            context = context
        )
    }

    @Provides
    @Singleton
    fun provideWorkManager(
        @ApplicationContext context: Context
    ): WorkManager {
        return WorkManager.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideContext(
        @ApplicationContext context: Context
    ): Context {
        return context;
    }


    @Provides
    @Singleton
    fun provideSearchUseCase(
        memoryRepository: MemoryRepository,
        tagRepository: TagRepository,
        recentSearchRepository: RecentSearchRepository
    ): SearchUseCase {
        return SearchUseCase(
            fetchMemoryByTagUseCase = FetchMemoryByTagUseCase(memoryRepository),
            fetchOnThisDayUseCase = FetchOnThisDayUseCase(memoryRepository),
            fetchRecentSearchUseCase = FetchRecentSearchUseCase(recentSearchRepository),
            saveSearchIdUseCase = SaveSearchIdUseCase(recentSearchRepository),
            searchByTitleUseCase = SearchByTitleUseCase(memoryRepository),
            fetchTagUseCase = FetchTagUseCase(tagRepository),
            getMemoryByIdUseCase = GetMemoryByIdUseCase(memoryRepository),
            fetchRecentMemoriesUseCase = FetchRecentMemoriesUseCase(memoryRepository),
            deleteSearchByIdUseCase = DeleteSearchByIdUseCase(recentSearchRepository),
            deleteAllSearchUseCase = DeleteAllSearchUseCase(recentSearchRepository),
            fetchMemoryByIdsUseCase = FetchMemoryByIdsUseCase(memoryRepository),
            searchMemoriesPagedUseCase = SearchMemoriesPagedUseCase(memoryRepository)
        )
    }

    @Provides
    @Singleton
    fun provideOkhttpClient() : OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(ApiKeyInterceptor(BuildConfig.apiKey))
            .build()
    }

    @Provides
    @Singleton
    @GithubApi
    fun provideGithubRetrofit(@ApplicationContext context: Context): Retrofit {
        val client = OkHttpClient.Builder()
            .cache(Cache(File(context.cacheDir, "github"), maxSize = 1024L * 1024L))
            .addInterceptor(GithubCacheInterceptor())
            .build()

        return Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    @PexelsApi
    fun proviePexelsRetrofit(
        client : OkHttpClient
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.pexels.com/v1/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }



    @Provides
    @Singleton
    fun provideGitHubApi(@GithubApi retrofit: Retrofit): GithubService =
        retrofit.create(GithubService::class.java)

    @Provides
    @Singleton
    fun providePexelsApi(@PexelsApi retrofit: Retrofit): RemoteMediaService =
        retrofit.create(RemoteMediaService::class.java)


    @Provides
    @Singleton
    fun provideRemoteUseService(
        service: GithubService
    ): RemoteUserService {
        return GithubServiceImpl(service)
    }


    @Provides
    @Singleton
    fun provideAppSettingRepository(
        otherSettingsDatastore: OtherSettingsDatastore
    ): AppSettingRepository {
        return AppSettingRepositoryImpl(otherSettingsDatastore)
    }

    @Provides
    @Singleton
    fun provideHiddenUseCase(
        memoryRepository: MemoryRepository,
        mediaRepository : MediaRepository
    ): HiddenUseCase {
        return HiddenUseCase(
            getHiddenFeedUseCase = GetHiddenFeedUseCase(memoryRepository),
            getHiddenMemoryCountUseCase = GetHiddenMemoryCountUseCase(memoryRepository),
            toggleHiddenUseCase = ToggleHiddenUseCase(memoryRepository),
            toggleFavouriteUseCase = ToggleFavouriteUseCase(memoryRepository),
            deleteMemoryUseCase = DeleteUseCase(memoryRepository,mediaRepository),
            deleteAllHiddenMemoriesUseCase = DeleteAllHiddenMemoriesUseCase(memoryRepository, mediaRepository)
        )
    }

    @Provides
    @Singleton
    fun provideMemoryActionHandler(
        memoryRepository: MemoryRepository,
        mediaRepository: MediaRepository
    ) : MemoryActionHandler {
        return MemoryActionHandler(
            ToggleFavouriteUseCase(memoryRepository),
            ToggleHiddenUseCase(memoryRepository),
            DeleteUseCase(memoryRepository,mediaRepository)
        )
    }

    @Provides
    @Singleton
    fun provideSystemRepositoryImpl(
        systemManager: SystemManager
    ) : SystemRepository {
        return SystemRepositoryImpl(systemManager)
    }

    @Provides
    @Singleton
    fun provideSystemManager(
        @ApplicationContext context : Context
    ) : SystemManager = SystemManager(context)

    @Provides
    @Singleton
    fun provideSystemUseCaseWrapper(
        repository: SystemRepository
    ): SystemUseCaseWrapper {
        return SystemUseCaseWrapper(
            getStorageStatsUseCase = GetStorageStatsUseCase(repository),
            deleteCacheUseCase = DeleteCacheUseCase(repository)
        )
    }

    @Provides
    @Singleton
    fun provideMediaManagementUseCaseWrapper(
        memoryRepository: MemoryRepository,
        mediaRepository: MediaRepository
    ): MediaManagementUseCaseWrapper {
        return MediaManagementUseCaseWrapper(
            getMediaPagedUseCase = GetMediaPagedUseCase(memoryRepository),
            getMediaSizeByMonthUseCase = GetMediaSizeByMonthUseCase(memoryRepository),
            getVideoDurationUseCase = GetVideoDurationUseCase(mediaRepository),
            toggleMediaFavouriteUseCase = ToggleMediaFavouriteUseCase(memoryRepository),
            downloadWithBitmapUseCase = DownloadWithBitmapUseCase(mediaRepository),
            downloadVideoUseCase = DownloadVideoUseCase(mediaRepository),
            generateShareableUriUseCase = GenerateSharableUriUseCase(mediaRepository),
            getMemoryByIdUseCase = GetMemoryByIdUseCase(memoryRepository)
        )
    }


}