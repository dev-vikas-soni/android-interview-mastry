package com.example.offlinesync

import android.app.AlertDialog
import android.content.Context

enum class ConflictResolutionChoice {
    USE_SERVER,
    KEEP_LOCAL,
}

/**
 * Small host-embeddable confirmation UI. The caller performs the selected DAO operation
 * in its own coroutine and refreshes the screen from Room; this dialog never mutates data.
 */
fun showConflictResolutionDialog(
    context: Context,
    serverTitle: String,
    localTitle: String,
    onChoice: (ConflictResolutionChoice) -> Unit,
): AlertDialog {
    return AlertDialog.Builder(context)
        .setTitle("Resolve sync conflict")
        .setMessage(
            "Server version:\n$serverTitle\n\nYour local version:\n$localTitle\n\n" +
                "Choose which version should be kept.",
        )
        .setNegativeButton("Cancel", null)
        .setNeutralButton("Use server") { _, _ ->
            onChoice(ConflictResolutionChoice.USE_SERVER)
        }
        .setPositiveButton("Keep my changes") { _, _ ->
            onChoice(ConflictResolutionChoice.KEEP_LOCAL)
        }
        .create()
        .also(AlertDialog::show)
}
