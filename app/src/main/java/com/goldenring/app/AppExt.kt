package com.goldenring.app

import android.content.Context

/** Быстрый доступ к DI-контейнеру из любого контекста. */
fun Context.app(): GoldenRingApp = applicationContext as GoldenRingApp
