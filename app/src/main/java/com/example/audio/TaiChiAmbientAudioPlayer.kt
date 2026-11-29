package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.util.Log
import com.example.data.model.MeditativeSoundscape
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

private const val TAG = "TaiChiAmbientAudio"
private const val SAMPLE_RATE = 22050
private const val FRAMES_PER_BUFFER = 1024

class TaiChiAmbientAudioPlayer(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var playbackJob: Job? = null
    private var focusRequest: AudioFocusRequest? = null
    private var resumeAfterTransientLoss = false

    @Volatile
    private var currentTrack: MeditativeSoundscape = MeditativeSoundscape.BAMBOO_GARDEN

    @Volatile
    private var userVolume: Float = 0.55f

    @Volatile
    private var smoothedVolume: Float = 0.55f

    @Volatile
    private var duckMultiplier: Float = 1.0f

    @Volatile
    private var isCurrentlyPlaying: Boolean = false

    var onExternalPauseListener: (() -> Unit)? = null

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                resumeAfterTransientLoss = false
                pauseInternal(notifyListener = true)
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                if (isCurrentlyPlaying) {
                    resumeAfterTransientLoss = true
                    pauseInternal(notifyListener = true)
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                duckMultiplier = 0.25f
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                duckMultiplier = 1.0f
                if (resumeAfterTransientLoss && !isCurrentlyPlaying) {
                    resumeAfterTransientLoss = false
                    start()
                }
            }
        }
    }

    fun setTrack(track: MeditativeSoundscape) {
        currentTrack = track
    }

    fun setVolume(volume: Float) {
        userVolume = volume.coerceIn(0f, 1f)
    }

    fun start(): Boolean {
        if (isCurrentlyPlaying && playbackJob?.isActive == true) {
            return true
        }
        if (!requestAudioFocus()) {
            Log.w(TAG, "Audio focus not granted")
            return false
        }

        duckMultiplier = 1.0f
        smoothedVolume = userVolume
        isCurrentlyPlaying = true

        playbackJob?.cancel()
        playbackJob = scope.launch {
            runSynthesisLoop()
        }
        return true
    }

    fun pause() {
        resumeAfterTransientLoss = false
        pauseInternal(notifyListener = false)
    }

    fun release() {
        resumeAfterTransientLoss = false
        pauseInternal(notifyListener = false)
        scope.cancel()
    }

    private fun pauseInternal(notifyListener: Boolean) {
        if (!isCurrentlyPlaying && playbackJob == null) return
        isCurrentlyPlaying = false
        playbackJob?.cancel()
        playbackJob = null
        abandonAudioFocus()
        if (notifyListener) {
            onExternalPauseListener?.invoke()
        }
    }

    private fun requestAudioFocus(): Boolean {
        val manager = audioManager ?: return true
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attributes)
                .setWillPauseWhenDucked(false)
                .setOnAudioFocusChangeListener(focusChangeListener)
                .build()
            focusRequest = request
            manager.requestAudioFocus(request)
        } else {
            @Suppress("DEPRECATION")
            manager.requestAudioFocus(
                focusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            )
        }
        return result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }

    private fun abandonAudioFocus() {
        val manager = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { manager.abandonAudioFocusRequest(it) }
            focusRequest = null
        } else {
            @Suppress("DEPRECATION")
            manager.abandonAudioFocus(focusChangeListener)
        }
    }

    private fun CoroutineScope.runSynthesisLoop() {
        val minBufBytes = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(FRAMES_PER_BUFFER * 4)

        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val format = AudioFormat.Builder()
            .setSampleRate(SAMPLE_RATE)
            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .build()

        val audioTrack = try {
            AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(format)
                .setBufferSizeInBytes(minBufBytes * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create AudioTrack", e)
            isCurrentlyPlaying = false
            return
        }

        val pcmBuffer = ShortArray(FRAMES_PER_BUFFER * 2)
        val synth = MeditativeSynthEngine(SAMPLE_RATE)

        try {
            audioTrack.play()
            var sampleIndex = 0L
            val fadeInSamples = SAMPLE_RATE / 2 // 500ms gentle fade-in

            while (isActive && isCurrentlyPlaying) {
                val trackSnapshot = currentTrack
                val targetGain = userVolume * duckMultiplier

                for (i in 0 until FRAMES_PER_BUFFER) {
                    // Smooth volume changes to prevent zipper noise
                    smoothedVolume += (targetGain - smoothedVolume) * 0.0025f
                    val fadeIn = if (sampleIndex < fadeInSamples) {
                        sampleIndex.toFloat() / fadeInSamples.toFloat()
                    } else {
                        1.0f
                    }
                    val masterGain = smoothedVolume * fadeIn

                    val (leftRaw, rightRaw) = synth.nextStereoSample(trackSnapshot, sampleIndex)
                    val left = tanh((leftRaw * masterGain).toDouble()).toFloat()
                    val right = tanh((rightRaw * masterGain).toDouble()).toFloat()

                    pcmBuffer[i * 2] = (left * 32767f).toInt().coerceIn(-32767, 32767).toShort()
                    pcmBuffer[i * 2 + 1] = (right * 32767f).toInt().coerceIn(-32767, 32767).toShort()
                    sampleIndex += 1L
                }

                val written = audioTrack.write(pcmBuffer, 0, pcmBuffer.size, AudioTrack.WRITE_BLOCKING)
                if (written < 0) {
                    Log.w(TAG, "AudioTrack write error: $written")
                    break
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Synthesis loop ended with exception", e)
        } finally {
            try {
                audioTrack.pause()
                audioTrack.flush()
                audioTrack.release()
            } catch (_: Exception) {
            }
        }
    }
}

private class MeditativeSynthEngine(private val sampleRate: Int) {
    private val twoPi = 2.0 * PI

    // D major pentatonic frequencies for Bamboo Garden
    private val pentatonicNotes = doubleArrayOf(293.66, 329.63, 369.99, 440.00, 493.88, 587.33, 440.00, 369.99)
    private var noteStepIndex = 0
    private var nextNoteSample = (sampleRate * 1.2).toLong()
    private var activeNoteStartSample = -100_000L
    private var activeNoteFreq = 293.66
    private var activeNotePan = 0.5f

    // Singing bowl strike state
    private var nextBowlSample = (sampleRate * 0.8).toLong()
    private var activeBowlStartSample = -200_000L

    // Deterministic noise & filter state for Mountain Stream
    private var rngState = 0x5DEECE66DL
    private var lpStream1 = 0.0
    private var lpStream2 = 0.0
    private var lpWind = 0.0

    fun nextStereoSample(track: MeditativeSoundscape, sampleIndex: Long): Pair<Float, Float> {
        val t = sampleIndex.toDouble() / sampleRate.toDouble()
        return when (track) {
            MeditativeSoundscape.BAMBOO_GARDEN -> synthesizeBambooGarden(sampleIndex, t)
            MeditativeSoundscape.SINGING_BOWL -> synthesizeSingingBowl(sampleIndex, t)
            MeditativeSoundscape.MOUNTAIN_STREAM -> synthesizeMountainStream(t)
        }
    }

    private fun synthesizeBambooGarden(sampleIndex: Long, t: Double): Pair<Float, Float> {
        // Warm breathing drone pad (D3 + A3 + subtle D4)
        val breathLfo = 0.55 + 0.45 * sin(twoPi * 0.075 * t)
        val pad = (
            0.22 * sin(twoPi * 146.83 * t) +
                0.14 * sin(twoPi * 220.00 * t + 0.4 * sin(twoPi * 0.05 * t)) +
                0.06 * sin(twoPi * 293.66 * t)
            ) * breathLfo

        // Trigger calm spaced pentatonic notes
        if (sampleIndex >= nextNoteSample) {
            activeNoteStartSample = sampleIndex
            activeNoteFreq = pentatonicNotes[noteStepIndex % pentatonicNotes.size]
            activeNotePan = if (noteStepIndex % 2 == 0) 0.36f else 0.64f
            noteStepIndex += 1
            val gapSeconds = 3.2 + (noteStepIndex % 3) * 0.75
            nextNoteSample = sampleIndex + (sampleRate * gapSeconds).toLong()
        }

        val noteAge = (sampleIndex - activeNoteStartSample).toDouble() / sampleRate.toDouble()
        var chime = 0.0
        if (noteAge in 0.0..4.5) {
            val attack = (noteAge / 0.045).coerceIn(0.0, 1.0)
            val decay = exp(-noteAge * 1.15)
            val env = attack * decay
            chime = (
                0.30 * sin(twoPi * activeNoteFreq * noteAge) +
                    0.09 * sin(twoPi * activeNoteFreq * 2.0 * noteAge) * exp(-noteAge * 2.1)
                ) * env
        }

        val left = (pad + chime * (1.0f - activeNotePan * 0.55f)).toFloat()
        val right = (pad + chime * (0.45f + activeNotePan * 0.55f)).toFloat()
        return left to right
    }

    private fun synthesizeSingingBowl(sampleIndex: Long, t: Double): Pair<Float, Float> {
        // Gentle sustained earth resonance (174 Hz + fifth 261 Hz)
        val sustainLfo = 0.65 + 0.35 * sin(twoPi * 0.09 * t)
        val drone = (
            0.20 * sin(twoPi * 174.0 * t) +
                0.09 * sin(twoPi * 261.0 * t) +
                0.03 * sin(twoPi * 348.0 * t)
            ) * sustainLfo

        if (sampleIndex >= nextBowlSample) {
            activeBowlStartSample = sampleIndex
            nextBowlSample = sampleIndex + (sampleRate * 7.5).toLong()
        }

        val bowlAge = (sampleIndex - activeBowlStartSample).toDouble() / sampleRate.toDouble()
        var bowl = 0.0
        if (bowlAge in 0.0..7.2) {
            val attack = (bowlAge / 0.065).coerceIn(0.0, 1.0)
            val beating = 0.85 + 0.15 * sin(twoPi * 0.42 * bowlAge)
            val decay = exp(-bowlAge * 0.48)
            bowl = (
                0.28 * sin(twoPi * 174.0 * bowlAge) +
                    0.13 * sin(twoPi * 348.6 * bowlAge) * exp(-bowlAge * 0.65) +
                    0.05 * sin(twoPi * 523.5 * bowlAge) * exp(-bowlAge * 1.1)
                ) * attack * decay * beating
        }

        val shimmerPan = 0.5 + 0.12 * sin(twoPi * 0.15 * t)
        val left = (drone + bowl * (1.0 - shimmerPan * 0.25)).toFloat()
        val right = (drone + bowl * (0.75 + shimmerPan * 0.25)).toFloat()
        return left to right
    }

    private fun synthesizeMountainStream(t: Double): Pair<Float, Float> {
        val white = nextWhiteNoise()
        // Soft low-passed brownian stream noise with slow water swell
        val swell = 0.035 + 0.025 * sin(twoPi * 0.11 * t)
        lpStream1 += swell * (white - lpStream1)
        lpStream2 += 0.08 * (lpStream1 - lpStream2)

        val windWhite = nextWhiteNoise()
        val windSwell = 0.015 + 0.012 * sin(twoPi * 0.07 * t + 1.2)
        lpWind += windSwell * (windWhite - lpWind)

        val waterBed = lpStream2 * 1.45
        val breeze = lpWind * 0.65
        val warmEarth = 0.08 * sin(twoPi * 110.0 * t) + 0.04 * sin(twoPi * 165.0 * t)

        val left = (waterBed + breeze * (0.7 + 0.3 * sin(twoPi * 0.08 * t)) + warmEarth).toFloat()
        val right = (waterBed + breeze * (0.7 - 0.3 * sin(twoPi * 0.08 * t)) + warmEarth).toFloat()
        return left to right
    }

    private fun nextWhiteNoise(): Double {
        rngState = (rngState * 6364136223846793005L + 1442695040888963407L)
        val bits = ((rngState ushr 32).toInt()).toDouble() / Int.MAX_VALUE.toDouble()
        return bits.coerceIn(-1.0, 1.0)
    }
}
