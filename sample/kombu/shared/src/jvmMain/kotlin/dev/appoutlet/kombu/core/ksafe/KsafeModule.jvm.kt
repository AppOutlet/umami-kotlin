package dev.appoutlet.kombu.core.ksafe

import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
@Configuration
actual class KsafeModule {
    @Single
    fun kSafe(): KSafe = KSafe(
        fileName = "auth",
        config = kombuKSafeConfig(),
    )
}
