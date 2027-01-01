package com.belongi.mobile.feature.claim.presentation.myclaims

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.belongi.mobile.feature.claim.presentation.labelRes
import com.belongi.mobile.feature.claim.presentation.toPillStyle
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.ui.components.AppAlertBanner
import com.belongi.mobile.ui.components.AppBannerVariant
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppEmptyState
import com.belongi.mobile.ui.components.AppFilterChipItem
import com.belongi.mobile.ui.components.AppFilterChipRow
import com.belongi.mobile.ui.components.AppRemoteImage
import com.belongi.mobile.ui.components.AppStatusPill
import com.belongi.mobile.ui.layout.LocalAppWindowSize
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun MyClaimsTabRoute(
    refreshSignal: Int = 0,
    onOpenClaimDetail: (Long) -> Unit,
    onBrowseFoundItemsClick: () -> Unit,
    viewModel: MyClaimsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(refreshSignal) {
        if (refreshSignal > 0) {
            viewModel.loadFirstPage(scrollToTop = false)
        }
    }

    MyClaimsTabContent(
        uiState = uiState,
        onFilterSelected = viewModel::onFilterSelected,
        onClaimClick = onOpenClaimDetail,
        onBrowseFoundItemsClick = onBrowseFoundItemsClick,
        onLoadMore = viewModel::loadNextPage,
        onRetryClick = { viewModel.loadFirstPage(scrollToTop = false) }
    )
}

@Composable
fun MyClaimsTabContent(
    uiState: MyClaimsUiState,
    onFilterSelected: (MyClaimsFilter) -> Unit,
    onClaimClick: (Long) -> Unit,
    onBrowseFoundItemsClick: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
    val listState = rememberLazyListState()
    val windowSize = LocalAppWindowSize.current
    val columns = if (windowSize.isTabletOrLarger) 2 else 1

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

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 3-Column Stats Strip (Pending, Pickup ready, Recovered — matches clm02L / clm02D)
        item(key = "my_claims_stats") {
            val isZero = uiState.totalCount == 0L
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ClaimStatTile(
                    value = uiState.pendingCount.toString(),
                    label = stringResource(R.string.my_claims_stat_pending),
                    containerColor = if (isZero) {
                        colorScheme.surfaceVariant
                    } else {
                        colorScheme.tertiaryContainer
                    },
                    contentColor = if (isZero) {
                        colorScheme.onSurfaceVariant
                    } else {
                        colorScheme.onTertiaryContainer
                    },
                    modifier = Modifier.weight(1f)
                )
                ClaimStatTile(
                    value = uiState.approvedCount.toString(),
                    label = stringResource(R.string.my_claims_stat_approved),
                    containerColor = if (isZero) {
                        colorScheme.surfaceVariant
                    } else {
                        colorScheme.secondaryContainer
                    },
                    contentColor = if (isZero) {
                        colorScheme.onSurfaceVariant
                    } else {
                        colorScheme.onSecondaryContainer
                    },
                    modifier = Modifier.weight(1f)
                )
                ClaimStatTile(
                    value = uiState.completedCount.toString(),
                    label = stringResource(R.string.my_claims_stat_completed),
                    containerColor = if (isZero) {
                        colorScheme.surfaceVariant
                    } else {
                        colorScheme.primaryContainer
                    },
                    contentColor = if (isZero) {
                        colorScheme.onSurfaceVariant
                    } else {
                        colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Status Filter Chips
        item(key = "my_claims_filters") {
            val filterChips = listOf(
                AppFilterChipItem(
                    id = MyClaimsFilter.ALL.name,
                    label = stringResource(R.string.my_claims_filter_all),
                    isSelected = uiState.selectedFilter == MyClaimsFilter.ALL
                ),
                AppFilterChipItem(
                    id = MyClaimsFilter.APPROVED.name,
                    label = stringResource(R.string.my_claims_filter_approved),
                    isSelected = uiState.selectedFilter == MyClaimsFilter.APPROVED
                ),
                AppFilterChipItem(
                    id = MyClaimsFilter.PENDING.name,
                    label = stringResource(R.string.my_claims_filter_pending),
                    isSelected = uiState.selectedFilter == MyClaimsFilter.PENDING
                ),
                AppFilterChipItem(
                    id = MyClaimsFilter.COMPLETED.name,
                    label = stringResource(R.string.my_claims_filter_completed),
                    isSelected = uiState.selectedFilter == MyClaimsFilter.COMPLETED
                ),
                AppFilterChipItem(
                    id = MyClaimsFilter.REJECTED.name,
                    label = stringResource(R.string.my_claims_filter_rejected),
                    isSelected = uiState.selectedFilter == MyClaimsFilter.REJECTED
                )
            )

            AppFilterChipRow(
                chips = filterChips,
                onChipSelected = { id ->
                    MyClaimsFilter.entries.firstOrNull { it.name == id }?.let(onFilterSelected)
                },
                contentPadding = PaddingValues(horizontal = 20.dp)
            )
        }

        when {
            uiState.isLoading -> {
                item(key = "my_claims_loading") {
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
                item(key = "my_claims_error") {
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
                val hasNoClaimsAtAll = uiState.totalCount == 0L &&
                    uiState.selectedFilter == MyClaimsFilter.ALL

                item(key = "my_claims_empty") {
                    if (hasNoClaimsAtAll) {
                        AppEmptyState(
                            icon = painterResource(R.drawable.ic_shield_check),
                            title = stringResource(R.string.my_claims_empty_title),
                            subtitle = stringResource(R.string.my_claims_empty_subtitle),
                            primaryActionLabel = stringResource(R.string.my_claims_empty_explore_cta),
                            primaryActionIcon = painterResource(R.drawable.ic_search),
                            onPrimaryActionClick = onBrowseFoundItemsClick
                        )
                    } else {
                        AppEmptyState(
                            icon = painterResource(R.drawable.ic_shield_check),
                            title = stringResource(R.string.my_claims_filter_empty_title),
                            subtitle = stringResource(R.string.my_claims_filter_empty_subtitle),
                            secondaryActionLabel = stringResource(R.string.my_claims_show_all_cta),
                            onSecondaryActionClick = { onFilterSelected(MyClaimsFilter.ALL) }
                        )
                    }
                }
            }

            else -> {
                val rows = uiState.claims.chunked(columns)
                items(
                    items = rows,
                    key = { row -> "my_claim_row_${row.first().id}" }
                ) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { claim ->
                            MyClaimSummaryCard(
                                claim = claim,
                                border = border,
                                onClick = { onClaimClick(claim.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        if (uiState.isLoadingMore) {
            item(key = "my_claims_load_more_spinner") {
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
            item(key = "my_claims_load_more_error") {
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

@Composable
private fun MyClaimSummaryCard(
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
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppRemoteImage(
                    model = claim.item.thumbnailUrl,
                    contentDescription = claim.item.title,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(MaterialTheme.shapes.small),
                    fallbackIconSize = 22.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = claim.item.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(
                            R.string.my_claims_card_meta,
                            claim.id,
                            proofLabel,
                            claim.item.city
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AppStatusPill(
                    text = statusPill.label,
                    containerColor = statusPill.containerColor,
                    contentColor = statusPill.contentColor
                )

                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = colorScheme.onSurfaceVariant
                )
            }

            if (claim.status == ClaimStatus.APPROVED) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small,
                    color = colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_key_round),
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = stringResource(R.string.my_claims_pickup_ready_strip),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClaimStatTile(
    value: String,
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Preview(name = "MyClaims Populated — Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "MyClaims Populated — Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun MyClaimsTabContentPreview() {
    BelongiTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            MyClaimsTabContent(
                uiState = MyClaimsUiState(
                    isLoading = false,
                    totalCount = 3L,
                    pendingCount = 1L,
                    approvedCount = 1L,
                    completedCount = 1L,
                    claims = listOf(
                        ClaimSummary(
                            id = 1042L,
                            status = ClaimStatus.APPROVED,
                            ownershipProofType = OwnershipProofType.RECEIPT,
                            item = ClaimItemPreview(
                                id = 101L,
                                title = "Black leather wallet",
                                itemType = ItemType.FOUND,
                                status = ItemStatus.OPEN,
                                city = "Colombo 07"
                            ),
                            claimant = ClaimParty(id = 20L, fullName = "Sachintha")
                        ),
                        ClaimSummary(
                            id = 1048L,
                            status = ClaimStatus.PENDING,
                            ownershipProofType = OwnershipProofType.ORIGINAL_PHOTO,
                            item = ClaimItemPreview(
                                id = 102L,
                                title = "Sony WF-1000XM5 case",
                                itemType = ItemType.FOUND,
                                status = ItemStatus.OPEN,
                                city = "Colombo 03"
                            ),
                            claimant = ClaimParty(id = 20L, fullName = "Sachintha")
                        )
                    )
                ),
                onFilterSelected = {},
                onClaimClick = {},
                onBrowseFoundItemsClick = {},
                onLoadMore = {},
                onRetryClick = {}
            )
        }
    }
}
