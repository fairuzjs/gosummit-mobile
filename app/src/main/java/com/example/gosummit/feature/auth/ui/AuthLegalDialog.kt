package com.example.gosummit.feature.auth.ui

import com.example.gosummit.core.common.GoSummitDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.gosummit.R
import com.example.gosummit.ui.theme.LiquidGlassTier
import com.example.gosummit.ui.theme.liquidGlass

@Composable
internal fun AuthLegalDialog(document: String, onDismiss: () -> Unit) {
    val resources = LocalContext.current.resources
    val isPrivacy = document == "privacy"
    val resourceId = if (isPrivacy) R.raw.gosummit_privacy else R.raw.gosummit_terms
    val documentText = remember(resourceId, resources) {
        resources.openRawResource(resourceId).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }
    val dialogShape = RoundedCornerShape(24.dp)
    GoSummitDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = dialogShape, tier = LiquidGlassTier.Overlay),
            shape = dialogShape,
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(Modifier.fillMaxWidth().heightIn(max = 640.dp).padding(24.dp)) {
                Text(if (isPrivacy) "Kebijakan Privasi" else "Syarat Penggunaan",
                    style = MaterialTheme.typography.headlineSmall)
                Text("GoSummit • Draf versi demo • 4 November 2026",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp, bottom = 16.dp))
                // Each document owns its scroll state when switching between the two links.
                androidx.compose.runtime.key(document) {
                    SelectionContainer(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                        Text(documentText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Text("Tutup")
                }
            }
        }
    }
}
