package com.fahad.wijha.di

import javax.inject.Qualifier

/** A process-wide scope for work that must finish even after the caller (screen, service) is gone. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
