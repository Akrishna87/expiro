package com.akrishna87.expiro.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.result.ActivityResult

/** Voice input through Android's built-in speech recognizer (no extra permission needed). */
object Voice {
    fun intent(prompt: String): Intent =
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

    /** The spoken text, or null if the user cancelled or nothing was heard. */
    fun text(result: ActivityResult): String? =
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()?.trim()?.takeIf { it.isNotEmpty() }
        } else null
}

fun ManagedActivityResultLauncher<Intent, ActivityResult>.launchVoice(context: Context, prompt: String) {
    try {
        launch(Voice.intent(prompt))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Voice input isn't available on this phone", Toast.LENGTH_LONG).show()
    }
}
