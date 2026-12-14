# Translation uses a regex parser and does not depend on JSON reflection.
# Keep the Android TTS callback types used by platform implementations.
-keep class android.speech.tts.** { *; }
# Keep Compose font provider metadata and certificates referenced by resources.
-keep class androidx.compose.ui.text.googlefonts.** { *; }
# Room entities and generated DAO/database implementations are referenced by
# annotations and generated code; keep them available to the shrinker.
-keep class com.sayan.learnjapanese.data.local.** { *; }
-keep @androidx.room.Entity class * { *; }
# Hilt and Kotlin serialization use generated metadata and serializers.
-keep class dagger.hilt.** { *; }
-keep class kotlinx.serialization.** { *; }
# Glance discovers widget receivers and action callbacks from the manifest.
-keep class com.sayan.learnjapanese.widget.** { *; }
-keep class androidx.glance.** { *; }
# WorkManager locates Hilt workers and their generated assisted factories.
-keep class androidx.work.** { *; }
-keep class com.sayan.learnjapanese.worker.** { *; }
-keep @androidx.hilt.work.HiltWorker class * { *; }
