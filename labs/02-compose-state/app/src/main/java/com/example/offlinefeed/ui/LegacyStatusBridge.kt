package com.example.offlinefeed.ui

import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Small View interop boundary for a legacy status widget.
 *
 * The factory creates the View once for this AndroidView node. Updates are
 * idempotent and only assign when the rendered value changes. The release
 * callback is the place to unregister listeners/observers owned by a richer
 * legacy widget before Compose drops the View.
 */
@Composable
fun LegacyStatusBridge(
    status: String,
    modifier: Modifier = Modifier,
    onReleased: (() -> Unit)? = null,
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            TextView(context).apply {
                textSize = 14f
                contentDescription = "Legacy status"
            }
        },
        update = { view ->
            if (view.text.toString() != status) {
                view.text = status
            }
        },
        onRelease = {
            // A real legacy widget would detach its observers/listeners here.
            onReleased?.invoke()
        },
    )
}
