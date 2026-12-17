package com.example.mymap.testdi

import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint

/** Activity для UI-тестов с Hilt. Лежит в debug-сборке приложения, как ui-test-manifest у Compose. */
@AndroidEntryPoint
class TestHiltActivity : ComponentActivity()
