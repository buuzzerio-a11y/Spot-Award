package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RedeemableReward
import com.example.ui.SpotAwardViewModel
import com.example.ui.theme.*

@Composable
fun WalletAndStoreScreen(viewModel: SpotAwardViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val rewards by viewModel.allRewards.collectAsState()
    val allAudits by viewModel.allAudits.collectAsState()

    var activeTab by remember { mutableStateOf("store") } // store, wallet-log

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightSurface)
            .testTag("wallet_store_parent")
    ) {
        
        // 1. Digital Coin Counter Summary Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(CorporateBlue, Color(0xFF003780))
                    )
                )
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = "Spot Coins Logo",
                        tint = CorporateYellow,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${profile?.coins ?: 0}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontSize = 32.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "YOUR SPOT COINS BALANCE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = CorporateYellow,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Compete daily, answer scenario-based question sets under 10 seconds, and secure streak multipliers to earn coins.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp).padding(top = 4.dp)
                )
            }
        }

        // 2. Dual Sub-Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(BorderStroke(1.dp, LightBorder))
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { activeTab = "store" }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "COIN SHOP STORE",
                    fontWeight = FontWeight.Bold,
                    color = if (activeTab == "store") CorporateBlue else TextMedium
                )
                if (activeTab == "store") {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.width(60.dp).height(3.dp).background(CorporateBlue))
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { activeTab = "wallet-log" }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "COINS AUDIT WALLET",
                    fontWeight = FontWeight.Bold,
                    color = if (activeTab == "wallet-log") CorporateBlue else TextMedium
                )
                if (activeTab == "wallet-log") {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.width(60.dp).height(3.dp).background(CorporateBlue))
                }
            }
        }

        // Toggle Views
        if (activeTab == "store") {
            // Coin Shop Cards listing
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(rewards.size) { index ->
                    val reward = rewards[index]
                    RewardItemCard(reward = reward, userCoins = profile?.coins ?: 0) {
                        viewModel.redeemItem(reward.id)
                    }
                }
            }
        } else {
            // Coins logs / credits histories
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Intro header
                item {
                    Text(
                        text = "Spot Coins Transaction Records",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                }

                val rewardLogs = allAudits.filter { it.eventType == "REWARD_REDEEM" }

                if (rewardLogs.isEmpty() && (profile?.coins ?: 0) <= 120) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, LightBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.CreditCard, "Empty card history", tint = TextMedium, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "No custom redemption records yet today.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMedium
                                )
                            }
                        }
                    }
                } else {
                    // Prepopulated credit records
                    item {
                        CoinsTransactionRow(
                            title = "Initial professional verification bonus",
                            date = "June 20, 2026",
                            value = "+120 Spot Coins",
                            isCredit = true
                        )
                    }

                    item {
                        CoinsTransactionRow(
                            title = "Daily Streak Milestone (4 Days hit)",
                            date = "June 22, 2026",
                            value = "+50 Spot Coins",
                            isCredit = true
                        )
                    }

                    // Display all local reactive Room model redemptions
                    items(rewardLogs.size) { i ->
                        val log = rewardLogs[i]
                        CoinsTransactionRow(
                            title = log.description,
                            date = "June 22, 2026",
                            value = "Redeemed cost deducted",
                            isCredit = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RewardItemCard(
    reward: RedeemableReward,
    userCoins: Int,
    onRedeem: () -> Unit
) {
    val canAfford = userCoins >= reward.coinCost
    val isRedeemed = reward.isRedeemed

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reward_item_${reward.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            1.dp,
            if (isRedeemed) ColorSuccess else if (canAfford) CorporateYellow else LightBorder
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = CorporateBlue.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = reward.itemType.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CorporateBlue,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Coin cost indicator tag
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = "Coin cost icon",
                        tint = ColorCoin,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${reward.coinCost} Coins",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = ColorCoin
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Text(
                text = reward.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Text(
                text = "Provided by: ${reward.provider}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMedium,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Description
            Text(
                text = reward.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Sponsor Placement Rule (No Popups!)
            Surface(
                color = LightSurface,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Campaign, "Campaign Sponsor", tint = CorporateBlue, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sponsor campaign: ${reward.sponsorName}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!isRedeemed) {
                Button(
                    onClick = { onRedeem() },
                    enabled = canAfford,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("redeem_btn_${reward.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CorporateBlue,
                        disabledContainerColor = LightBorder
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (canAfford) "CLAIM VOUCHER REWARD" else "INSUFFICIENT SPOT COINS",
                        fontWeight = FontWeight.Bold,
                        color = if (canAfford) Color.White else TextMedium
                    )
                }
            } else {
                // REDEEMED FLOW WITH UNLOCKED VOUCHER TOKEN
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ColorSuccess.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .border(1.dp, ColorSuccess, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, "Checked", tint = ColorSuccess)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Reward Unlocked!",
                            style = MaterialTheme.typography.bodySmall,
                            color = ColorSuccess,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Voucher Code:",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextDark,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        text = reward.redeemedCode ?: "CODE-GENERATION-ERROR",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDark,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .background(Color.White)
                            .border(1.dp, LightBorder, RoundedCornerShape(4.dp))
                            .fillMaxWidth()
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CoinsTransactionRow(
    title: String,
    date: String,
    value: String,
    isCredit: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, LightBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Text(
                    text = date,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMedium,
                    fontSize = 11.sp
                )
            }

            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (isCredit) ColorSuccess else ColorError
            )
        }
    }
}
