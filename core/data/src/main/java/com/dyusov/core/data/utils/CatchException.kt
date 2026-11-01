package com.dyusov.core.data.utils

import com.dyusov.core.common.utils.GeneralError
import com.dyusov.core.common.utils.MyResult
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal suspend fun Throwable.toGeneralErrorOrRethrowCancellation(): MyResult.Error<GeneralError> {
    if (this is CancellationException) throw this
    currentCoroutineContext().ensureActive()
    return MyResult.Error(GeneralError.UNKNOWN)
}