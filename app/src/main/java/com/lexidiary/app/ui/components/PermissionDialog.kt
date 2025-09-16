package com.lexidiary.app.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.lexidiary.app.R

/**
 * Dialog for explaining microphone permission requirements.
 * 
 * Provides clear rationale for why the app needs microphone access
 * and reassures users about data privacy.
 */
@Composable
fun PermissionDialog(
    onDismiss: () -> Unit,
    onGrantPermission: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.permission_rationale_title))
        },
        text = {
            Text(stringResource(R.string.permission_rationale_message))
        },
        confirmButton = {
            TextButton(onClick = onGrantPermission) {
                Text(stringResource(R.string.permission_grant))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.permission_deny))
            }
        }
    )
}
