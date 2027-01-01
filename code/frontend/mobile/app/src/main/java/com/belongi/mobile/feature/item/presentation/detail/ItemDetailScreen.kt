package com.belongi.mobile.feature.item.presentation.detail

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.belongi.mobile.R
import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemImage
import com.belongi.mobile.feature.item.domain.model.ItemReporter
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.presentation.formatRawDateLabel
import com.belongi.mobile.feature.item.presentation.rememberRelativeTimeLabel
import com.belongi.mobile.feature.item.presentation.toPillStyle
import com.belongi.mobile.ui.components.AppAlertBanner
import com.belongi.mobile.ui.components.AppBannerVariant
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppCircularIconButton
import com.belongi.mobile.ui.components.AppRemoteImage
import com.belongi.mobile.ui.components.AppStatusPill
import com.belongi.mobile.ui.components.AppTopBar
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun ItemDetailRoute(
    itemId: Long,
    refreshAfterEdit: Boolean = false,
    refreshClaimsSignal: Boolean = false,
    showBackButton: Boolean = true,
    onConsumedRefreshAfterEdit: () -> Unit = {},
    onConsumedRefreshClaims: () -> Unit = {},
    onBackClick: () -> Unit,
    onEditClick: (Long) -> Unit,
    onClaimItemClick: (itemId: Long, itemTitle: String, itemCity: String) -> Unit = { _, _, _ -> },
    onOpenItemClaimsClick: (itemId: Long, itemTitle: String) -> Unit = { _, _ -> },
    onItemDeleted: () -> Unit,
    viewModel: ItemDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(itemId) {
        viewModel.loadItem(itemId = itemId, forceRefresh = false)
    }

    LaunchedEffect(refreshAfterEdit) {
        if (refreshAfterEdit) {
            onConsumedRefreshAfterEdit()
            viewModel.loadItem(
                itemId = itemId,
                forceRefresh = true,
                showUpdatedBanner = true
            )
        }
    }

    LaunchedEffect(refreshClaimsSignal) {
        if (refreshClaimsSignal) {
            onConsumedRefreshClaims()
            viewModel.loadItem(
                itemId = itemId,
                forceRefresh = true,
                showUpdatedBanner = false
            )
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                ItemDetailEvent.ItemDeleted -> onItemDeleted()
            }
        }
    }

    ItemDetailScreen(
        uiState = uiState,
        showBackButton = showBackButton,
        onBackClick = onBackClick,
        onRetryClick = { viewModel.loadItem(itemId = itemId, forceRefresh = true) },
        onEditClick = { onEditClick(itemId) },
        onToggleStatusClick = viewModel::onToggleStatusClicked,
        onRequestDeleteClick = viewModel::onRequestDelete,
        onDismissDeleteDialog = viewModel::onDismissDeleteDialog,
        onConfirmDeleteClick = viewModel::onConfirmDelete,
        onClaimItemClick = {
            uiState.item?.let { detail ->
                onClaimItemClick(detail.id, detail.title, detail.city)
            }
        },
        onOpenItemClaimsClick = {
            uiState.item?.let { detail ->
                onOpenItemClaimsClick(detail.id, detail.title)
            }
        },
        onContactReporterClick = { phone ->
            if (!phone.isNullOrBlank()) {
                runCatching {
                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.trim()}"))
                    context.startActivity(dialIntent)
                }.onFailure {
                    viewModel.onShowNoPhoneInfo()
                }
            } else {
                viewModel.onShowNoPhoneInfo()
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ItemDetailScreen(
    uiState: ItemDetailUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onEditClick: () -> Unit,
    onToggleStatusClick: () -> Unit,
    onRequestDeleteClick: () -> Unit,
    onDismissDeleteDialog: () -> Unit,
    onConfirmDeleteClick: () -> Unit,
    onContactReporterClick: (String?) -> Unit,
    showBackButton: Boolean = true,
    onClaimItemClick: () -> Unit = {},
    onOpenItemClaimsClick: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
    val item = uiState.item

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.item_detail_top_title),
                onBackClick = if (showBackButton) onBackClick else null,
                actions = {
                    if (item != null) {
                        val statusStyle = item.status.toPillStyle()
                        AppStatusPill(
                            text = statusStyle.label,
                            containerColor = statusStyle.containerColor,
                            contentColor = statusStyle.contentColor
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (item != null) {
                Surface(
                    color = if (isDark) colorScheme.surfaceContainerLow else colorScheme.surface,
                    border = border
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (item.isOwner) {
                            if (item.status != ItemStatus.RESOLVED) {
                                AppButton(
                                    text = stringResource(R.string.item_detail_action_edit),
                                    onClick = onEditClick,
                                    variant = AppButtonVariant.SECONDARY,
                                    leadingIcon = painterResource(R.drawable.ic_pencil),
                                    enabled = !uiState.isMutatingStatus && !uiState.isDeleting,
                                    modifier = Modifier.weight(1f)
                                )

                                AppButton(
                                    text = stringResource(
                                        if (item.status == ItemStatus.OPEN) {
                                            R.string.item_detail_action_mark_closed
                                        } else {
                                            R.string.item_detail_action_reopen
                                        }
                                    ),
                                    onClick = onToggleStatusClick,
                                    variant = if (item.status == ItemStatus.OPEN) {
                                        AppButtonVariant.PRIMARY
                                    } else {
                                        AppButtonVariant.ACCENT
                                    },
                                    isLoading = uiState.isMutatingStatus,
                                    enabled = !uiState.isDeleting,
                                    modifier = Modifier.weight(1.2f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            AppCircularIconButton(
                                icon = painterResource(R.drawable.ic_trash_2),
                                contentDescription = stringResource(R.string.item_detail_action_delete),
                                onClick = onRequestDeleteClick,
                                tint = colorScheme.error
                            )
                        } else {
                            val hasPhone = !item.contactPhone.isNullOrBlank()
                            val canVisitorClaim = item.itemType == ItemType.FOUND &&
                                item.status == ItemStatus.OPEN &&
                                !uiState.isAdminViewer

                            if (canVisitorClaim) {
                                AppButton(
                                    text = stringResource(R.string.item_detail_action_claim_item),
                                    onClick = onClaimItemClick,
                                    variant = AppButtonVariant.PRIMARY,
                                    leadingIcon = painterResource(R.drawable.ic_shield_check),
                                    modifier = Modifier.weight(1f)
                                )
                                AppCircularIconButton(
                                    icon = painterResource(
                                        if (hasPhone) R.drawable.ic_phone else R.drawable.ic_message_circle
                                    ),
                                    contentDescription = stringResource(
                                        if (hasPhone) {
                                            R.string.item_detail_action_call_reporter
                                        } else {
                                            R.string.item_detail_action_contact_reporter
                                        }
                                    ),
                                    onClick = { onContactReporterClick(item.contactPhone) },
                                    tint = colorScheme.primary
                                )
                            } else {
                                AppButton(
                                    text = stringResource(
                                        if (hasPhone) {
                                            R.string.item_detail_action_call_reporter
                                        } else {
                                            R.string.item_detail_action_contact_reporter
                                        }
                                    ),
                                    onClick = { onContactReporterClick(item.contactPhone) },
                                    variant = AppButtonVariant.ACCENT,
                                    leadingIcon = painterResource(
                                        if (hasPhone) R.drawable.ic_phone else R.drawable.ic_message_circle
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colorScheme.primary)
                }
            }

            uiState.loadErrorRes != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AppAlertBanner(
                        message = stringResource(uiState.loadErrorRes),
                        variant = AppBannerVariant.ERROR
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    AppButton(
                        text = stringResource(R.string.admin_category_retry),
                        onClick = onRetryClick,
                        variant = AppButtonVariant.SECONDARY
                    )
                }
            }

            item != null -> {
                val typeStyle = item.itemType.toPillStyle()
                val relativeTime = rememberRelativeTimeLabel(
                    createdAtIso = item.createdAt,
                    fallbackEventDate = item.eventDate
                )
                val formattedEventDate = formatRawDateLabel(item.eventDate)
                val eventPrefix = stringResource(
                    if (item.itemType == ItemType.LOST) {
                        R.string.item_detail_event_lost_prefix
                    } else {
                        R.string.item_detail_event_found_prefix
                    }
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (uiState.errorBannerRes != null) {
                        AppAlertBanner(
                            message = stringResource(uiState.errorBannerRes),
                            variant = AppBannerVariant.ERROR
                        )
                    }
                    if (uiState.successBannerRes != null) {
                        AppAlertBanner(
                            message = stringResource(uiState.successBannerRes),
                            variant = AppBannerVariant.SUCCESS
                        )
                    }
                    if (uiState.infoBannerRes != null) {
                        AppAlertBanner(
                            message = stringResource(uiState.infoBannerRes),
                            variant = AppBannerVariant.INFO
                        )
                    }

                    // Hero Photo Gallery (HorizontalPager with gallery indicator dots)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(236.dp)
                            .clip(MaterialTheme.shapes.large)
                    ) {
                        if (item.images.isEmpty()) {
                            AppRemoteImage(
                                model = null,
                                contentDescription = item.title,
                                modifier = Modifier.fillMaxSize(),
                                fallbackIconSize = 68.dp
                            )
                        } else {
                            val pagerState = rememberPagerState(pageCount = { item.images.size })
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                AppRemoteImage(
                                    model = item.images[page].imageUrl,
                                    contentDescription = item.title,
                                    modifier = Modifier.fillMaxSize(),
                                    fallbackIconSize = 54.dp
                                )
                            }

                            if (item.images.size > 1) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 12.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.scrim.copy(alpha = 0.45f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(item.images.size) { idx ->
                                        val isActive = pagerState.currentPage == idx
                                        Box(
                                            modifier = Modifier
                                                .size(if (isActive) 8.dp else 6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isActive) {
                                                        colorScheme.onPrimary
                                                    } else {
                                                        colorScheme.onPrimary.copy(alpha = 0.45f)
                                                    }
                                                )
                                        )
                                    }
                                }
                            }
                        }

                        AppStatusPill(
                            text = typeStyle.label,
                            containerColor = typeStyle.containerColor,
                            contentColor = typeStyle.contentColor,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        )
                    }

                    // Title & Timestamp
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(
                                R.string.item_detail_reported_meta,
                                relativeTime,
                                item.city
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }

                    // Category Breadcrumb & Event Date Tags
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!item.parentCategoryName.isNullOrBlank()) {
                            DetailMetaTag(
                                text = item.parentCategoryName,
                                isHighlighted = true
                            )
                        }
                        DetailMetaTag(
                            text = item.categoryName,
                            isHighlighted = item.parentCategoryName.isNullOrBlank()
                        )
                        DetailMetaTag(
                            text = stringResource(
                                R.string.item_detail_event_date_tag,
                                eventPrefix,
                                formattedEventDate
                            ),
                            isHighlighted = false
                        )
                    }

                    // Location Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = colorScheme.surface,
                        border = border
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_map_pin),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = colorScheme.onPrimaryContainer
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = item.locationName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = item.city,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Description
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.item_detail_description_heading),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = colorScheme.onBackground
                        )
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurface
                        )
                    }

                    // Incoming Ownership Claims Card for Finder / Admin on FOUND items
                    if (item.itemType == ItemType.FOUND && (item.isOwner || uiState.isAdminViewer)) {
                        val claimsSubText = when (val count = uiState.incomingClaimsCount) {
                            0L -> stringResource(R.string.item_detail_incoming_claims_empty)
                            1L -> stringResource(R.string.item_detail_incoming_claims_single)
                            else -> stringResource(R.string.item_detail_incoming_claims_plural, count.toInt())
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable(role = Role.Button, onClick = onOpenItemClaimsClick),
                            shape = MaterialTheme.shapes.medium,
                            color = colorScheme.surface,
                            border = border
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_shield_check),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = colorScheme.onSecondaryContainer
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.item_detail_incoming_claims_heading),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = colorScheme.onSurface
                                    )
                                    Text(
                                        text = claimsSubText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }

                                Icon(
                                    painter = painterResource(R.drawable.ic_chevron_right),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = colorScheme.primary
                                )
                            }
                        }
                    }

                    // Reported By Card (matches updated non-AI lwSYa / dk00884)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.item_detail_reported_by_heading),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = colorScheme.onBackground
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = colorScheme.surface,
                            border = border
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = item.reporter.initials,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = colorScheme.onPrimaryContainer
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = item.reporter.fullName,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.item_detail_reporter_verified_sub
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                    if (!item.contactPhone.isNullOrBlank()) {
                                        Text(
                                            text = stringResource(
                                                R.string.item_detail_contact_phone_label,
                                                item.contactPhone
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    if (uiState.isDeleteDialogVisible) {
        AlertDialog(
            onDismissRequest = onDismissDeleteDialog,
            title = {
                Text(
                    text = stringResource(R.string.item_detail_delete_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.item_detail_delete_body),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmDeleteClick,
                    enabled = !uiState.isDeleting
                ) {
                    Text(
                        text = stringResource(R.string.item_detail_delete_confirm),
                        color = colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissDeleteDialog,
                    enabled = !uiState.isDeleting
                ) {
                    Text(text = stringResource(R.string.item_detail_delete_cancel))
                }
            }
        )
    }
}

@Composable
private fun DetailMetaTag(
    text: String,
    isHighlighted: Boolean
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (isHighlighted) cs.primaryContainer else cs.surfaceVariant
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (isHighlighted) cs.onPrimaryContainer else cs.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Preview(name = "ItemDetail Owner — Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "ItemDetail Visitor — Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ItemDetailScreenPreview() {
    BelongiTheme {
        val isDark = isSystemInDarkTheme()
        ItemDetailScreen(
            uiState = ItemDetailUiState(
                isLoading = false,
                item = ItemDetail(
                    id = 101L,
                    title = "Black leather wallet",
                    description = "Black leather bifold wallet with a Sri Lankan ID card and two bank cards inside. Found on the bench near the fountain.",
                    itemType = ItemType.FOUND,
                    status = ItemStatus.OPEN,
                    categoryId = 11L,
                    categoryName = "Bifold Wallets",
                    parentCategoryId = 1L,
                    parentCategoryName = "Wallets & Purses",
                    locationName = "Colombo City Park",
                    city = "Colombo 07",
                    eventDate = "2026-12-30",
                    contactPhone = "+94 77 123 4567",
                    images = listOf(
                        ItemImage(id = 1L, imageUrl = "", displayOrder = 0),
                        ItemImage(id = 2L, imageUrl = "", displayOrder = 1)
                    ),
                    reporter = ItemReporter(id = 7L, fullName = "Kasun Silva"),
                    isOwner = !isDark
                )
            ),
            onBackClick = {},
            onRetryClick = {},
            onEditClick = {},
            onToggleStatusClick = {},
            onRequestDeleteClick = {},
            onDismissDeleteDialog = {},
            onConfirmDeleteClick = {},
            onContactReporterClick = {}
        )
    }
}
