package com.ppk.easytopup.feature.topup.presentation.contact

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Opens the system phone-number picker and returns the selected number.
 * Requests [Manifest.permission.READ_CONTACTS] first — required on several OEMs (e.g. MIUI)
 * even after ACTION_PICK grants a temporary URI.
 */
@Composable
fun rememberContactPhonePicker(
    onPhonePicked: (String) -> Unit,
): () -> Unit {
    val context = LocalContext.current

    val pickLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val number = result.data?.data?.let { uri -> readPhoneNumber(context, uri) }
        if (!number.isNullOrBlank()) onPhonePicked(number)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) launchPhonePicker(context, pickLauncher)
    }

    return remember(pickLauncher, permissionLauncher) {
        {
            when {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_CONTACTS,
                ) == PackageManager.PERMISSION_GRANTED -> {
                    launchPhonePicker(context, pickLauncher)
                }
                else -> permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
            }
        }
    }
}

private fun launchPhonePicker(
    context: Context,
    launcher: ManagedActivityResultLauncher<Intent, ActivityResult>,
) {
    val intent = Intent(Intent.ACTION_PICK).apply {
        type = ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE
    }
    val canResolve = intent.resolveActivity(context.packageManager) != null
    if (canResolve) {
        launcher.launch(intent)
    } else {
        // Fallback used by some OEM contact apps.
        launcher.launch(
            Intent(
                Intent.ACTION_PICK,
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            ),
        )
    }
}

private fun readPhoneNumber(context: Context, uri: Uri): String? {
    val projection = arrayOf(
        ContactsContract.CommonDataKinds.Phone.NUMBER,
        ContactsContract.CommonDataKinds.Phone.NORMALIZED_NUMBER,
    )
    val cursor = runCatching {
        context.contentResolver.query(uri, projection, null, null, null)
    }.getOrNull() ?: return null

    return cursor.use { c ->
        if (!c.moveToFirst()) return@use null
        val normalizedIndex =
            c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NORMALIZED_NUMBER)
        val numberIndex =
            c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
        val normalized = normalizedIndex.takeIf { it >= 0 }?.let(c::getString)
        val raw = numberIndex.takeIf { it >= 0 }?.let(c::getString)
        normalized?.takeIf { it.isNotBlank() } ?: raw
    }
}
