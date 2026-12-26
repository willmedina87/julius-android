package com.willmedina.julius.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.willmedina.julius.data.cloud.CloudSyncStatus
import com.willmedina.julius.ui.theme.EmeraldPrimary
import com.willmedina.julius.ui.theme.ExpenseCoral
import com.willmedina.julius.ui.theme.JuliusAmber
import com.willmedina.julius.ui.theme.JuliusAmberContainer
import com.willmedina.julius.ui.theme.OnJuliusAmberContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CloudSyncPanel(
    status: CloudSyncStatus,
    onJoinByInviteCode: (String) -> Unit,
    onRegenerateInviteCode: () -> Unit,
    onLeaveSharedLedger: () -> Unit,
    onShowMessage: (String) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: (clearLocalData: Boolean) -> Unit = {},
    isDeletingAccount: Boolean = false,
    showDeleteAccount: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var inviteInput by remember { mutableStateOf("") }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var clearLocalDataOnDelete by remember { mutableStateOf(true) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Connected account & real-time status card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (status.isConnected) Icons.Filled.CloudDone else Icons.Filled.CloudSync,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = status.ledgerName.ifBlank { "Meu Espaço" },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = status.userEmail.ifBlank { status.userDisplayName.ifBlank { "Conta Google conectada" } },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (status.isConnected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            JuliusAmberContainer
                        }
                    ) {
                        Text(
                            text = when {
                                status.isSyncing -> "Sincronizando"
                                status.isConnected -> "Tempo real"
                                else -> "Offline"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (status.isConnected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                OnJuliusAmberContainer
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                if (!status.errorMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = status.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // Members list
                if (status.memberNames.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Group,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Participantes conectados (${status.memberUids.size})",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            status.memberNames.values.forEach { memberName ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Person,
                                            contentDescription = null,
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = memberName,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Share invite code card
        if (status.inviteCode.isNotBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Convidar 2º aparelho",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "No outro celular, faça login com a outra conta Google, abra Gerenciar > Sincronizar e digite este código:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = status.inviteCode,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                letterSpacing = 6.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.testTag("display_invite_code")
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("Código Julius", status.inviteCode))
                                onShowMessage("Código ${status.inviteCode} copiado!")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_invite_code_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copiar")
                        }
                        Button(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Entre nas minhas finanças no app Julius usando o código de convite: ${status.inviteCode}"
                                    )
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(sendIntent, "Compartilhar código"))
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("share_invite_code_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Enviar")
                        }
                    }
                    if (status.isLedgerOwner) {
                        TextButton(
                            onClick = onRegenerateInviteCode,
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("regenerate_invite_code_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Gerar novo código")
                        }
                    }
                }
            }
        }

        // Join another device card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Link,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Conectar a outro aparelho",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    text = "Digite o código de 6 dígitos gerado no outro aparelho para ver e editar os mesmos lançamentos em tempo real.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = inviteInput,
                    onValueChange = { raw ->
                        inviteInput = raw.uppercase().filter { it.isLetterOrDigit() }.take(6)
                    },
                    label = { Text("Código de convite (6 caracteres)") },
                    placeholder = { Text("Ex.: JUL7X9") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("invite_code_input")
                )
                Button(
                    onClick = {
                        onJoinByInviteCode(inviteInput)
                        inviteInput = ""
                    },
                    enabled = inviteInput.length == 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("join_invite_button")
                ) {
                    Text("Conectar ao espaço compartilhado")
                }

                if (status.isInForeignLedger) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = JuliusAmberContainer,
                        border = BorderStroke(1.dp, JuliusAmber.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Você está conectado ao espaço compartilhado '${status.ledgerName}'.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnJuliusAmberContainer
                            )
                            OutlinedButton(
                                onClick = onLeaveSharedLedger,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("leave_shared_ledger_button")
                            ) {
                                Text("Voltar ao meu espaço pessoal")
                            }
                        }
                    }
                }
            }
        }

        // Sign out card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sessão Google",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Trocar de conta ou desconectar este aparelho",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    enabled = !isDeletingAccount,
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = ExpenseCoral,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sair", color = ExpenseCoral)
                }
            }
        }

        // Zona de Privacidade da Conta (Exclusão obrigatória Google Play / LGPD)
        if (showDeleteAccount) {
            Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = ExpenseCoral.copy(alpha = 0.06f),
            border = BorderStroke(1.dp, ExpenseCoral.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Zona de Privacidade da Conta",
                    style = MaterialTheme.typography.titleSmall,
                    color = ExpenseCoral
                )
                Text(
                    text = "Exclua permanentemente sua conta Google vinculada e todos os dados armazenados na nuvem (Firebase). Essa ação não pode ser desfeita.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { showDeleteAccountDialog = true },
                    enabled = !isDeletingAccount,
                    border = BorderStroke(1.dp, ExpenseCoral.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_account_button")
                ) {
                    if (isDeletingAccount) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = ExpenseCoral,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Excluindo conta...", color = ExpenseCoral)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.DeleteForever,
                            contentDescription = null,
                            tint = ExpenseCoral,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Excluir conta e dados na nuvem", color = ExpenseCoral)
                    }
                }
            }
        }
        }
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeletingAccount) showDeleteAccountDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.DeleteForever,
                    contentDescription = null,
                    tint = ExpenseCoral
                )
            },
            title = { Text("Excluir conta definitivamente?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Todos os lançamentos, cadastros, convites e o perfil vinculados à sua conta Google serão removidos permanentemente da nuvem.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = clearLocalDataOnDelete,
                            onCheckedChange = { clearLocalDataOnDelete = it },
                            modifier = Modifier.testTag("delete_account_clear_local_checkbox")
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Também apagar dados locais deste aparelho",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAccount(clearLocalDataOnDelete)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ExpenseCoral,
                        contentColor = androidx.compose.ui.graphics.Color.White
                    ),
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text("Excluir definitivamente")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteAccountDialog = false },
                    modifier = Modifier.testTag("cancel_delete_account_button")
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
