package dev.appoutlet.kombu.core.ksafe

import eu.anifantakis.lib.ksafe.KSafeConfig

/**
 * Shared KSafe configuration. The app namespace keeps desktop and web stores isolated from other
 * applications that might use the same file name.
 */
internal fun kombuKSafeConfig() = KSafeConfig(appNamespace = "dev.appoutlet.kombu")
