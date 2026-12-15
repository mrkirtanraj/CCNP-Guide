package com.ccnpguide.ebook.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ccnpguide.ebook.billing.BillingUiState
import com.ccnpguide.ebook.billing.RazorpayUiState
import com.ccnpguide.ebook.ui.theme.AmberBright
import com.ccnpguide.ebook.ui.theme.CobaltPrimary
import com.ccnpguide.ebook.ui.theme.DeepNavy
import com.ccnpguide.ebook.ui.theme.EmeraldUnlocked
import com.ccnpguide.ebook.ui.theme.NavyContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallSheet(
    billingState: BillingUiState,
    razorpayState: RazorpayUiState,
    isFullUnlocked: Boolean,
    isPendingPurchase: Boolean,
    onDismiss: () -> Unit,
    onRazorpayBuyClick: () -> Unit,
    onGooglePlayBuyClick: () -> Unit,
    onRestoreClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isAnyProcessing = billingState.isProcessingPurchase || razorpayState.isProcessing

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(DeepNavy, NavyContainer, Color(0xFF1A3A64))
                        )
                    )
                    .padding(20.dp)
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                        .testTag("paywall_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close unlock sheet",
                        tint = Color.White.copy(alpha = 0.85f)
                    )
                }

                Column(
                    modifier = Modifier.padding(end = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = AmberBright.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "ONE-TIME UNLOCK · NO SUBSCRIPTION",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "Master Your CCNP Routing & Switching",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = "Complete 2-eBook Combo · 24 Chapters · 247 Pages · Routing Quizzes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFCBD5E1)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PaywallFeatureRow(
                    icon = Icons.Rounded.AutoStories,
                    title = "Both Complete Guides (247 Pages)",
                    subtitle = "10 Routing chapters (EIGRP, OSPF, BGP, DMVPN, MPLS) + 14 Switching chapters (STP, MST, EtherChannel, HSRP, L2 Security)."
                )
                PaywallFeatureRow(
                    icon = Icons.Rounded.CloudOff,
                    title = "100% Offline Study & Quizzes",
                    subtitle = "All PDF pages, IOS CLI cheatsheets, and 34 Routing exam review questions stay saved offline."
                )
                PaywallFeatureRow(
                    icon = Icons.Rounded.Terminal,
                    title = "UPI, Cards, Netbanking & Google Play",
                    subtitle = "Pay ₹149 once via Razorpay or Google Play Billing."
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            val statusText = razorpayState.statusMessage
                ?: billingState.statusMessage
                ?: if (isPendingPurchase) {
                    "Your payment is pending. Full offline access unlocks automatically once confirmed."
                } else null
            val isErrorStatus = if (razorpayState.statusMessage != null) {
                razorpayState.isError
            } else {
                billingState.isError
            }

            if (statusText != null) {
                Surface(
                    color = if (isErrorStatus) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isErrorStatus) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (isFullUnlocked) {
                Surface(
                    color = EmeraldUnlocked.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Unlocked",
                            tint = EmeraldUnlocked
                        )
                        Column {
                            Text(
                                text = "Full Combo Unlocked",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldUnlocked
                            )
                            Text(
                                text = razorpayState.lastPaymentId?.let {
                                    "Unlocked via Razorpay ($it) · Ready offline."
                                } ?: "All 247 pages and Routing quizzes are ready offline.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                Button(
                    onClick = onRazorpayBuyClick,
                    enabled = !isAnyProcessing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CobaltPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("razorpay_pay_button")
                ) {
                    if (razorpayState.isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Opening Razorpay Checkout…")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CreditCard,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Pay ${razorpayState.displayAmountInr} via Razorpay (UPI / Cards)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedButton(
                    onClick = onGooglePlayBuyClick,
                    enabled = !isAnyProcessing,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("unlock_purchase_button")
                ) {
                    if (billingState.isProcessingPurchase) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Opening Google Play…")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Or Pay ${billingState.displayPrice} via Google Play",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                TextButton(
                    onClick = onRestoreClick,
                    enabled = !isAnyProcessing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("restore_purchase_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Restore Previous Google Play Purchase")
                }
            }
        }
    }
}

@Composable
private fun PaywallFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
