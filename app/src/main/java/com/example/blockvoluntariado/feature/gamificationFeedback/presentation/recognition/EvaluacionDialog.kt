package com.example.blockvoluntariado.feature.gamificationFeedback.presentation.recognition

import com.example.blockvoluntariado.core.ui.theme.bvText

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blockvoluntariado.core.ui.theme.BVOrange

@Composable
fun EvaluacionDialog(
    targetName: String,
    onDismiss: () -> Unit,
    onSubmit: (Int, String?) -> Unit
) {
    var selectedScore by remember { mutableIntStateOf(5) }
    var feedbackText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = bvText("Evaluar Desempeño"),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = bvText("¿Cómo calificarías tu experiencia con $targetName?"),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Star rating row
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (star in 1..5) {
                        IconButton(onClick = { selectedScore = star }) {
                            Icon(
                                imageVector = if (star <= selectedScore) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = "$star/5",
                                tint = if (star <= selectedScore) BVOrange else MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                Text(
                    text = bvText(
                        when (selectedScore) {
                            5 -> "Excelente (5/5)"
                            4 -> "Muy Bueno (4/5)"
                            3 -> "Bueno (3/5)"
                            2 -> "Regular (2/5)"
                            else -> "Deficiente (1/5)"
                        }
                    ),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    label = { Text(bvText("Comentarios y Recomendaciones")) },
                    placeholder = { Text(bvText("Escribe un breve testimonio o retroalimentación...")) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    minLines = 3,
                    maxLines = 5
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedScore, feedbackText.ifBlank { null }) },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(bvText("Enviar Calificación"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(bvText("Cancelar"))
            }
        }
    )
}
