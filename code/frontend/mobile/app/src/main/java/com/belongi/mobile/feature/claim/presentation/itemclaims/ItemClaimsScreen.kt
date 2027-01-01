package com.belongi.mobile.feature.claim.presentation.itemclaims

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.belongi.mobile.feature.claim.domain.model.ClaimItemPreview
import com.belongi.mobile.feature.claim.domain.model.ClaimParty
import com.belongi.mobile.feature.claim.domain.model.ClaimStatus
import com.belongi.mobile.feature.claim.domain.model.ClaimSummary
import com.belongi.mobile.feature.claim.domain.model.OwnershipProofType
import com.belongi.mobile.feature.claim.presentation.detail.ClaimDetailRoute
import com.belongi.mobile.feature.claim.presentation.labelRes
import com.belongi.mobile.feature.claim.presentation.toPillStyle
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.presentation.rememberRelativeTimeLabel
import com.belongi.mobile.ui.components.AppAlertBanner
import com.belongi.mobile.ui.components.AppBannerVariant
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppEmptyState
import com.belongi.mobile.ui.components.AppFilterChipItem
import com.belongi.mobile.ui.components.AppFilterChipRow
import com.belongi.mobile.ui.components.AppStatusPill
import com.belongi.mobile.ui.components.AppTopBar
import com.belongi.mobile.ui.layout.AppDetailEmptyPane
import com.belongi.mobile.ui.layout.AppSplitPane
import com.belongi.mobile.ui.layout.LocalAppWindowSize
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun ItemClaimsRoute(
    itemId: Long,
    itemTitle: String,
    refreshSignal: Int = 0,
    onBackClick: () -> Unit,
    onOpenClaimDetail: (Long) -> Unit,
    viewModel: ItemClaimsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val windowSize = LocalAppWindowSize.current
    var selectedClaimId by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(itemId) {
        viewModel.initialize(itemId = itemId, itemTitle = itemTitle)
    }

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            viewModel.loadFirstPage(scrollToTop = false)
        }
    }

    LaunchedEffect(windowSize.isExpanded, uiState.claims) {
        if (windowSize.isExpanded && selectedClaimId == null && uiState.claims.isNotEmpty()) {
            selectedClaimId = uiState.claims.first().id
        }
    }

    val detailPaneContent: @Composable () -> Unit = {
        val activeId = selectedClaimId
        if (activeId != null) {
            ClaimDetailRoute(
                claimId = activeId,
                showBackButton = false,
                onBackClick = { hasMutated ->
                    if (hasMutated) {
                        viewModel.loadFirstPage(scrollToTop = false)
                    }
                },
                onOpenItemDetail = {}
            )
        } else {
            AppDetailEmptyPane(
                icon = painterResource(R.drawable.ic_shield_check),
                title = stringResource(R.string.item_claims_detail_empty_title),
                subtitle = stringResource(R.string.item_claims_detail_empty_subtitle)
            )
        }
    }

    ItemClaimsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onFilterSelected = viewModel::onFilterSelected,
        onClaimClick = { clickedId ->
            if (windowSize.isExpanded) {
                selectedClaimId = clickedId
            } else {
                onOpenClaimDetail(clickedId)
            }
        },
        onLoadMore = viewModel::loadNextPage,
        onRetryClick = { viewModel.loadFirstPage(scrollToTop = false) },
        detailPane = if (windowSize.isExpanded) detailPaneContent else null
    )
}

@Composable
fun ItemClaimsScreen(
    uiState: ItemClaimsUiState,
    onBackClick: () -> Unit,
    onFilterSelected: (ItemClaimsFilter) -> Unit,
    onClaimClick: (Long) -> Unit,
    onLoadMore: () -> Unit,
    onRetryClick: () -> Unit,
    detailPane: (@Composable () -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
    val listState = rememberLazyListState()

    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisible >= totalItems - 2
        }
    }

    LaunchedEffect(
        shouldLoadMore,
        uiState.hasNextPage,
        uiState.isLoading,
        uiState.isLoadingMore,
        uiState.loadMoreErrorRes
    ) {
        if (
            shouldLoadMore &&
            uiState.hasNextPage &&
            !uiState.isLoading &&
            !uiState.isLoadingMore &&
            uiState.loadMoreErrorRes == null
        ) {
            onLoadMore()
        }
    }

    LaunchedEffect(uiState.scrollToTopSignal) {
        if (uiState.scrollToTopSignal > 0) {
            listState.animateScrollToItem(0)
        }
    }

    val listContent: @Composable () -> Unit = {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "item_claims_filters") {
                val filterChips = listOf(
                    AppFilterChipItem(
                        id = ItemClaimsFilter.ALL.name,
                        label = stringResource(R.string.my_claims_filter_all),
                        isSelected = uiState.selectedFilter == ItemClaimsFilter.ALL
                    ),
                    AppFilterChipItem(
                        id = ItemClaimsFilter.PENDING.name,
                        label = stringResource(R.string.my_claims_filter_pending),
                        isSelected = uiState.selectedFilter == ItemClaimsFilter.PENDING
                    ),
                    AppFilterChipItem(
                        id = ItemClaimsFilter.APPROVED.name,
                        label = stringResource(R.string.my_claims_filter_approved),
                        isSelected = uiState.selectedFilter == ItemClaimsFilter.APPROVED
                    ),
                    AppFilterChipItem(
                        id = ItemClaimsFilter.COMPLETED.name,
                        label = stringResource(R.string.my_claims_filter_completed),
                        isSelected = uiState.selectedFilter == ItemClaimsFilter.COMPLETED
                    ),
                    AppFilterChipItem(
                        id = ItemClaimsFilter.REJECTED.name,
                        label = stringResource(R.string.my_claims_filter_rejected),
                        isSelected = uiState.selectedFilter == ItemClaimsFilter.REJECTED
                    )
                )

                AppFilterChipRow(
                    chips = filterChips,
                    onChipSelected = { id ->
                        ItemClaimsFilter.entries.firstOrNull { it.name == id }?.let(onFilterSelected)
                    },
                    contentPadding = PaddingValues(horizontal = 20.dp)
                )
            }

            when {
                uiState.isLoading -> {
                    item(key = "item_claims_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 72.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = colorScheme.primary)
                        }
                    }
                }

                uiState.loadErrorRes != null -> {
                    item(key = "item_claims_error") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AppAlertBanner(
                                message = stringResource(uiState.loadErrorRes),
                                variant = AppBannerVariant.ERROR
                            )
                            AppButton(
                                text = stringResource(R.string.admin_category_retry),
                                onClick = onRetryClick,
                                variant = AppButtonVariant.SECONDARY,
                                leadingIcon = painterResource(R.drawable.ic_refresh_cw)
                            )
                        }
                    }
                }

                uiState.claims.isEmpty() -> {
                    item(key = "item_claims_empty") {
                        if (uiState.selectedFilter == ItemClaimsFilter.ALL) {
                            AppEmptyState(
                                icon = painterResource(R.drawable.ic_shield_check),
                                title = stringResource(R.string.item_claims_empty_title),
                                subtitle = stringResource(R.string.item_claims_empty_subtitle)
                            )
                        } else {
                            AppEmptyState(
                                icon = painterResource(R.drawable.ic_shield_check),
                                title = stringResource(R.string.my_claims_filter_empty_title),
                                subtitle = stringResource(R.string.my_claims_filter_empty_subtitle),
                                secondaryActionLabel = stringResource(R.string.my_claims_show_all_cta),
                                onSecondaryActionClick = { onFilterSelected(ItemClaimsFilter.ALL) }
                            )
                        }
                    }
                }

                else -> {
                    items(
                        items = uiState.claims,
                        key = { it.id }
                    ) { claim ->
                        IncomingClaimCard(
                            claim = claim,
                            border = border,
                            onClick = { onClaimClick(claim.id) },
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                }
            }

            if (uiState.isLoadingMore) {
                item(key = "item_claims_load_more") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
                }
            } else if (uiState.loadMoreErrorRes != null) {
                item(key = "item_claims_load_more_error") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.my_claims_load_more_error),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.error
                        )
                        AppButton(
                            text = stringResource(R.string.admin_category_load_more_retry),
                            onClick = onLoadMore,
                            variant = AppButtonVariant.SECONDARY
                        )
                    }
                }
            }
        }
    }

    if (detailPane != null) {
        AppSplitPane(
            listPaneWidth = 410.dp,
            listPane = {
                Scaffold(
                    containerColor = colorScheme.background,
                    topBar = {
                        AppTopBar(
                            title = stringResource(R.string.item_claims_top_title),
                            subtitle = stringResource(
                                R.string.item_claims_top_subtitle,
                                uiState.itemTitle,
                                uiState.totalElements.toInt()
                            ),
                            onBackClick = onBackClick
                        )
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        listContent()
                    }
                }
            },
            detailPane = detailPane
        )
    } else {
        Scaffold(
            containerColor = colorScheme.background,
            topBar = {
                AppTopBar(
                    title = stringResource(R.string.item_claims_top_title),
                    subtitle = stringResource(
                        R.string.item_claims_top_subtitle,
                        uiState.itemTitle,
                        uiState.totalElements.toInt()
                    ),
                    onBackClick = onBackClick
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                listContent()
            }
        }
    }
}

@Composable
private fun IncomingClaimCard(
    claim: ClaimSummary,
    border: BorderStroke?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val statusPill = claim.status.toPillStyle()
    val proofLabel = claim.ownershipProofType
        ?.let { stringResource(it.labelRes()) }
        ?: stringResource(R.string.claim_proof_other)
    val relTime = rememberRelativeTimeLabel(
        createdAtIso = claim.createdAt,
        fallbackEventDate = ""
    )

    val proofHeader = when {
        claim.attachmentCount > 1 -> stringResource(
            R.string.item_claims_proof_header_with_photos,
            proofLabel.uppercase(),
            claim.attachmentCount
        )
        claim.attachmentCount == 1 -> stringResource(
            R.string.item_claims_proof_header_single_photo,
            proofLabel.uppercase()
        )
        else -> stringResource(
            R.string.item_claims_proof_header_no_photos,
            proofLabel.uppercase()
        )
    }

    val snippet = claim.identifyingDetails.ifBlank { claim.description }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = colorScheme.surface,
        border = border
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = claim.claimant.initials,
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
                        text = claim.claimant.fullName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(
                            R.string.item_claims_card_meta,
                            claim.id,
                            relTime
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                AppStatusPill(
                    text = statusPill.label,
                    containerColor = statusPill.containerColor,
                    contentColor = statusPill.contentColor
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                color = colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = proofHeader,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorScheme.primary
                    )
                    if (snippet.isNotBlank()) {
                        Text(
                            text = snippet,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        if (claim.lostItemId != null) {
                            R.string.item_claims_linked_lost_note
                        } else {
                            R.string.item_claims_no_linked_lost_note
                        }
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.item_claims_review_cta),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = colorScheme.primary
                )
            }
        }
    }
}

@Preview(name = "ItemClaims — Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "ItemClaims — Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ItemClaimsScreenPreview() {
    BelongiTheme {
        ItemClaimsScreen(
            uiState = ItemClaimsUiState(
                itemId = 101L,
                itemTitle = "Black leather wallet",
                isLoading = false,
                totalElements = 2L,
                claims = listOf(
                    ClaimSummary(
                        id = 1042L,
                        status = ClaimStatus.PENDING,
                        ownershipProofType = OwnershipProofType.RECEIPT,
                        identifyingDetails = "2 cm scratch near inner fold, blue university sticker & BOC debit card ending 4821.",
                        attachmentCount = 2,
                        lostItemId = 201L,
                        item = ClaimItemPreview(
                            id = 101L,
                            title = "Black leather wallet",
                            itemType = ItemType.FOUND,
                            status = ItemStatus.OPEN,
                            city = "Colombo 07"
                        ),
                        claimant = ClaimParty(id = 20L, fullName = "Sachintha Prabash"),
                        createdAt = "2026-12-30T10:00:00Z"
                    )
                )
            ),
            onBackClick = {},
            onFilterSelected = {},
            onClaimClick = {},
            onLoadMore = {},
            onRetryClick = {}
        )
    }
}
