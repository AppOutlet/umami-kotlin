package dev.appoutlet.kombu.core.ksafe

import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module

/**
 * Platform-specific Koin definitions. Every target provides the KSafe instance, because Android
 * needs an application `Context` while the other targets do not.
 */
@Module
@Configuration
expect class KsafeModule
