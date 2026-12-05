package com.ahmedsamy.alzaker.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.ahmedsamy.alzaker.R
import kotlin.random.Random

/**
 * Low-latency player for the tasbih bead click. A [SoundPool] with
 * sonification usage lets rapid taps overlap cleanly (two streams) without
 * taking audio focus, so background media keeps playing. One instance per
 * mounted counter; call [release] when the counter leaves composition.
 */
class TasbihSoundPlayer(context: Context) {

    private val soundPool: SoundPool
    private val clickSoundId: Int

    @Volatile
    private var loaded = false

    @Volatile
    private var released = false

    init {
        soundPool = SoundPool.Builder()
            .setMaxStreams(MAX_STREAMS)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .build()
        soundPool.setOnLoadCompleteListener { _, _, status ->
            if (!released && status == 0) loaded = true
        }
        clickSoundId = soundPool.load(context.applicationContext, R.raw.tasbih_click, 1)
    }

    /** Plays one click with a slight random pitch shift so long sessions do not
     *  sound mechanically repetitive. */
    fun play() {
        if (released || !loaded) return
        val rate = 0.95f + Random.nextFloat() * 0.10f
        soundPool.play(clickSoundId, VOLUME, VOLUME, 1, 0, rate)
    }

    /** Releases the underlying [SoundPool]; safe to call more than once. */
    fun release() {
        if (released) return
        released = true
        loaded = false
        soundPool.release()
    }

    private companion object {
        const val MAX_STREAMS = 2
        const val VOLUME = 1f
    }
}
