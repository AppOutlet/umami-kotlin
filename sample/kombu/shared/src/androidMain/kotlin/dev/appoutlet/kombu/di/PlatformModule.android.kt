package dev.appoutlet.kombu.di

import android.content.Context
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@Configuration
actual class PlatformModule {
    @Single
    fun kSafe(context: Context): KSafe = KSafe(
        context = context,
        fileName = "auth",
        config = kombuKSafeConfig(),
    )
}
