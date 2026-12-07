package dev.appoutlet.kombu.core.umami

import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@Configuration
internal class UmamiModule {
    @Single
    fun provideHeaders(kSafe: KSafe) = KSafeHeaders(kSafe)
}
