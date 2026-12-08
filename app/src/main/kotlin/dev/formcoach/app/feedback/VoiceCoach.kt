package dev.formcoach.app.feedback

import android.content.Context
import android.speech.tts.TextToSpeech
import dev.formcoach.app.R
import dev.formcoach.domain.session.Cue

/** Speaks cues in the phone's language; mid-set the user rarely looks at the screen. */
class VoiceCoach(context: Context) {
    private val appContext = context.applicationContext

    @Volatile private var ready = false
    private val tts = TextToSpeech(appContext) { status -> ready = status == TextToSpeech.SUCCESS }

    fun say(cue: Cue) {
        if (!ready) return
        // Corrections cut off whatever is being said; counts queue up behind each other.
        val (text, mode) = when (cue) {
            is Cue.Rep -> cue.count.toString() to TextToSpeech.QUEUE_ADD
            is Cue.Correction -> appContext.getString(cue.issue.messageRes) to TextToSpeech.QUEUE_FLUSH
            is Cue.SetDone ->
                appContext.resources.getQuantityString(R.plurals.cue_set_done, cue.reps, cue.reps) to
                    TextToSpeech.QUEUE_FLUSH
        }
        tts.speak(text, mode, null, null)
    }

    fun shutdown() {
        tts.shutdown()
    }
}
