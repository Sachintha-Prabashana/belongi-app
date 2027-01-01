package com.belongi.mobile.ui.layout

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Split-pane auth layout for Expanded screens (>= 840dp) matching belongi-ui.pen tb0114 / tb0166:
 * - Left brand pane (46% width) with Belongi reversed mark, ambient glows, headline, 3 trust pillars.
 * - Right form pane (54% width) centering the scrollable auth form up to [formMaxWidth].
 */
@Composable
fun AppAuthSplitLayout(
    modifier: Modifier = Modifier,
    formMaxWidth: androidx.compose.ui.unit.Dp = 420.dp,
    formContent: @Composable () -> Unit
) {
    Row(modifier = modifier.fillMaxSize()) {
        AuthBrandPane(
            modifier = Modifier
                .weight(0.46f)
                .fillMaxHeight()
        )
        Box(
            modifier = Modifier
                .weight(0.54f)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = formMaxWidth)
                    .fillMaxWidth()
            ) {
                formContent()
            }
        }
    }
}

@Composable
private fun AuthBrandPane(modifier: Modifier = Modifier) {
    val isDark = isSystemInDarkTheme()
    val paneBackground = if (isDark) DarkAuthPaneBackground else MaterialTheme.colorScheme.primary
    val topGlowColor = if (isDark) DarkAuthTopGlow else LightAuthTopGlow
    val bottomGlowColor = if (isDark) DarkAuthBottomGlow else LightAuthBottomGlow
    val badgeBg = Color.White.copy(alpha = 0.12f)
    val badgeBorder = Color.White.copy(alpha = 0.18f)
    val pillarBg = Color.White.copy(alpha = if (isDark) 0.06f else 0.08f)
    val pillarBorder = Color.White.copy(alpha = 0.12f)
    val subtleText = if (isDark) DarkAuthSubtleText else LightAuthSubtleText
    val footerText = if (isDark) DarkAuthFooterText else LightAuthFooterText
    val wordmarkAccent = if (isDark) MaterialTheme.colorScheme.primary else LightAuthAccent

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(0.dp))
            .background(paneBackground)
    ) {
        // Ambient glow ellipses matching tb0114 / tb1077
        Box(
            modifier = Modifier
                .size(340.dp)
                .align(Alignment.TopEnd)
                .offset(x = 120.dp, y = (-100).dp)
                .background(topGlowColor, CircleShape)
        )
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-100).dp, y = 90.dp)
                .background(bottomGlowColor, CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 44.dp, vertical = 40.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Logo Lockup
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = badgeBg,
                    border = BorderStroke(1.dp, badgeBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_belongi_logo_reversed),
                            contentDescription = stringResource(R.string.app_name),
                            modifier = Modifier.size(50.dp),
                            tint = Color.Unspecified
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                append("Belo")
                            }
                            withStyle(SpanStyle(color = wordmarkAccent, fontWeight = FontWeight.Bold)) {
                                append("ngi")
                            }
                        },
                        fontSize = 30.sp,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = stringResource(R.string.auth_brand_tagline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = subtleText
                    )
                }
            }

            // Middle Hero & Trust Pillars
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = stringResource(R.string.auth_brand_headline),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        lineHeight = 40.sp
                    ),
                    color = Color.White
                )
                Text(
                    text = stringResource(R.string.auth_brand_description),
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                    color = subtleText
                )

                Spacer(modifier = Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TrustPillarCard(
                        iconRes = R.drawable.ic_shield_check,
                        title = stringResource(R.string.auth_pillar_proof_title),
                        subtitle = stringResource(R.string.auth_pillar_proof_subtitle),
                        backgroundColor = pillarBg,
                        borderColor = pillarBorder,
                        accentColor = wordmarkAccent,
                        subtleTextColor = subtleText
                    )
                    TrustPillarCard(
                        iconRes = R.drawable.ic_key_round,
                        title = stringResource(R.string.auth_pillar_otp_title),
                        subtitle = stringResource(R.string.auth_pillar_otp_subtitle),
                        backgroundColor = pillarBg,
                        borderColor = pillarBorder,
                        accentColor = wordmarkAccent,
                        subtleTextColor = subtleText
                    )
                    TrustPillarCard(
                        iconRes = R.drawable.ic_circle_check,
                        title = stringResource(R.string.auth_pillar_verified_title),
                        subtitle = stringResource(R.string.auth_pillar_verified_subtitle),
                        backgroundColor = pillarBg,
                        borderColor = pillarBorder,
                        accentColor = wordmarkAccent,
                        subtleTextColor = subtleText
                    )
                }
            }

            // Bottom Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.auth_brand_footer_location),
                    style = MaterialTheme.typography.labelMedium,
                    color = footerText
                )
                Text(
                    text = stringResource(R.string.auth_brand_footer_version),
                    style = MaterialTheme.typography.labelMedium,
                    color = footerText
                )
            }
        }
    }
}

@Composable
private fun TrustPillarCard(
    iconRes: Int,
    title: String,
    subtitle: String,
    backgroundColor: Color,
    borderColor: Color,
    accentColor: Color,
    subtleTextColor: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(accentColor.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = accentColor
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = subtleTextColor
                )
            }
        }
    }
}

// Brand pane surface palette derived directly from belongi-ui.pen tb0114 / tb1077
private val DarkAuthPaneBackground = Color(0xFF0E1D2A)
private val LightAuthTopGlow = Color(0x502C73E8)
private val LightAuthBottomGlow = Color(0x2E16C9A0)
private val DarkAuthTopGlow = Color(0x3336D6C5)
private val DarkAuthBottomGlow = Color(0x241049AD)
private val LightAuthSubtleText = Color(0xFFE2EEFF)
private val DarkAuthSubtleText = Color(0xFFBFD3E6)
private val LightAuthFooterText = Color(0xFFBFD6FF)
private val DarkAuthFooterText = Color(0xFF8CA4BA)
private val LightAuthAccent = Color(0xFF5FF0DF)

@Preview(name = "AuthSplit — Tablet Light", showBackground = true, widthDp = 1180, heightDp = 820)
@Preview(
    name = "AuthSplit — Tablet Dark",
    showBackground = true,
    widthDp = 1180,
    heightDp = 820,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AppAuthSplitLayoutPreview() {
    BelongiTheme {
        AppAuthSplitLayout {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Auth Form Slot", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
