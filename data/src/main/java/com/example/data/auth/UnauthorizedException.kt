package com.example.data.auth

import java.io.IOException

/** Сессию не удалось восстановить после ответа 401. */
class UnauthorizedException : IOException("Session could not be restored")
