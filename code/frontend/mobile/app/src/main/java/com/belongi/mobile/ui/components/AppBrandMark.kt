package com.belongi.mobile.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.belongi.mobile.R
import com.belongi.mobile.ui.theme.BelongiTheme

/**
 * Belongi logo mark backed by XML vector drawables.
 * Automatically swaps between res/drawable/ic_belongi_logo.xml (light) and
 * res/drawable-night/ic_belongi_logo.xml (dark); set reversed = true on always-dark
 * surfaces such as the navy Splash screen.
 */
@Composable
fun AppBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    reversed: Boolean = false,
    contentDescription: String? = stringResource(R.string.cd_belongi_logo)
) {
    val logoRes = if (reversed) R.drawable.ic_belongi_logo_reversed else R.drawable.ic_belongi_logo

    Image(
        painter = painterResource(logoRes),
        contentDescription = contentDescription,
        modifier = modifier.size(size)
    )
}

/**
 * Compact horizontal lockup used on Login, Register, and About Belongi.
 */
@Composable
fun AppBrandRow(
    modifier: Modifier = Modifier,
    markSize: Dp = 26.dp,
    wordmark: String = stringResource(R.string.app_name),
    reversed: Boolean = false,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        AppBrandMark(
            size = markSize,
            reversed = reversed,
            contentDescription = null
        )
        Text(
            text = wordmark,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            ),
            color = textColor
        )
    }
}

@Preview(name = "AppBrandMark — Light", showBackground = true)
@Preview(name = "AppBrandMark — Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppBrandMarkPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AppBrandRow(modifier = Modifier.padding(16.dp))
        }
    }
}
