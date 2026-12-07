package com.ucdaily.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.ucdaily.R

/**
 * 首次运行隐私政策弹窗（应用商店上架合规：上架规范-应用商店上架要求）。
 *
 * - 未同意前 MainActivity 不请求任何权限、不发起应用内更新检查；
 * - 返回键 / 点击弹窗外区域一律按"未同意"处理（退出应用），绝不误判为同意；
 * - "查看完整隐私政策"在同一弹窗之上再弹一层全文对话框（只读，可随时关闭）。
 */
@Composable
fun PrivacyConsentDialog(
    onAgree: () -> Unit,
    onDecline: () -> Unit
) {
    val p = ucPalette()
    var showFullPolicy by remember { mutableStateOf(false) }

    AlertDialog(
        // 返回键 / 点外 = 未同意（退出），不给"误同意"的路径
        onDismissRequest = onDecline,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        ),
        shape = RoundedCornerShape(22.dp),
        containerColor = p.surface,
        icon = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(p.primarySoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PrivacyTip,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = p.primaryText
                )
            }
        },
        title = {
            Text(
                text = stringResource(R.string.privacy_dialog_title),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = p.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            // 固定上限 + 内部滚动：全文较长时对话框不会超出屏幕被裁剪
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = stringResource(R.string.privacy_dialog_message),
                    fontSize = 12.sp,
                    color = p.text2,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(onClick = { showFullPolicy = true }) {
                    Text(
                        text = stringResource(R.string.privacy_view_full),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = p.primary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onAgree) {
                Text(
                    text = stringResource(R.string.privacy_agree),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.primary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDecline) {
                Text(
                    text = stringResource(R.string.privacy_decline),
                    fontSize = 14.sp,
                    color = p.text2
                )
            }
        }
    )

    // "查看完整隐私政策"：在弹窗之上再弹一层全文对话框（后创建的窗口层级更高）
    if (showFullPolicy) {
        PrivacyPolicyDialog(onDismiss = { showFullPolicy = false })
    }
}

/**
 * 隐私政策全文对话框（可滚动、只读）：
 * 首次运行弹窗的"查看完整隐私政策"与"我的 → 设置 → 隐私政策"共用。
 */
@Composable
fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    val p = ucPalette()
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnClickOutside = false),
        shape = RoundedCornerShape(22.dp),
        containerColor = p.surface,
        title = {
            Text(
                text = stringResource(R.string.privacy_policy_title),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = p.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            // 固定上限 + 内部滚动：全文较长时对话框不会超出屏幕被裁剪
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = stringResource(R.string.privacy_policy_full),
                    fontSize = 12.sp,
                    color = p.text2,
                    lineHeight = 20.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.common_got_it),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = p.primary
                )
            }
        }
    )
}
