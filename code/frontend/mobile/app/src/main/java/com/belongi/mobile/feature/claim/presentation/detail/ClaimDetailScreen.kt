package com.belongi.mobile.feature.claim.presentation.detail

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.belongi.mobile.R
import com.belongi.mobile.feature.claim.domain.model.ClaimAttachment
import com.belongi.mobile.feature.claim.domain.model.ClaimDetail
import com.belongi.mobile.feature.claim.domain.model.ClaimItemPreview
import com.belongi.mobile.feature.claim.domain.model.ClaimParty
import com.belongi.mobile.feature.claim.domain.model.ClaimStatus
import com.belongi.mobile.feature.claim.domain.model.OwnershipProofType
import com.belongi.mobile.feature.claim.presentation.components.ClaimRecoveryStepper
import com.belongi.mobile.feature.claim.presentation.labelRes
import com.belongi.mobile.feature.claim.presentation.toPillStyle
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
import com.belongi.mobile.ui.components.AppItemRowCard
import com.belongi.mobile.ui.components.AppOtpInput
import com.belongi.mobile.ui.components.AppRemoteImage
import com.belongi.mobile.ui.components.AppStatusPill
import com.belongi.mobile.ui.components.AppTextField
import com.belongi.mobile.ui.components.AppTopBar
import com.belongi.mobile.ui.theme.BelongiTheme

@Composable
fun ClaimDetailRoute(
    claimId: Long,
    showBackButton: Boolean = true,
    onBackClick: (hasMutatedState: Boolean) -> Unit,
    onOpenItemDetail: (Long) -> Unit,
    viewModel: ClaimDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(claimId) {
        viewModel.loadClaim(claimId = claimId)
    }

    BackHandler(enabled = showBackButton) {
        onBackClick(uiState.hasMutatedState)
    }

    ClaimDetailScreen(
        uiState = uiState,
        showBackButton = showBackButton,
        onBackClick = { onBackClick(uiState.hasMutatedState) },
        onRetryClick = { viewModel.loadClaim(claimId = claimId, forceRefresh = true) },
        onOpenItemClick = onOpenItemDetail,
        onReviewNoteChange = viewModel::onReviewNoteChanged,
        onApproveClick = { viewModel.onSubmitReview(ClaimStatus.APPROVED) },
        onRejectClick = { viewModel.onSubmitReview(ClaimStatus.REJECTED) },
        onGenerateCodeClick = viewModel::onGenerateHandoverCodeClicked,
        onOtpInputChange = viewModel::onOtpInputChanged,
        onConfirmHandoverClick = viewModel::onConfirmHandoverClicked,
        onRequestWithdrawClick = viewModel::onRequestWithdraw,
        onDismissWithdrawDialog = viewModel::onDismissWithdrawDialog,
        onConfirmWithdrawClick = viewModel::onConfirmWithdraw,
        onDeleteAttachmentClick = viewModel::onDeleteAttachmentClicked
    )
}

@Composable
fun ClaimDetailScreen(
    uiState: ClaimDetailUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    onOpenItemClick: (Long) -> Unit,
    onReviewNoteChange: (String) -> Unit,
    onApproveClick: () -> Unit,
    onRejectClick: () -> Unit,
    onGenerateCodeClick: () -> Unit,
    onOtpInputChange: (String) -> Unit,
    onConfirmHandoverClick: () -> Unit,
    onRequestWithdrawClick: () -> Unit,
    onDismissWithdrawDialog: () -> Unit,
    onConfirmWithdrawClick: () -> Unit,
    onDeleteAttachmentClick: (Long) -> Unit,
    showBackButton: Boolean = true
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
    val claim = uiState.claim
    val canReviewAsFinderOrAdmin = claim != null && (!claim.isClaimant || claim.isFinder)

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            AppTopBar(
                title = stringResource(
                    R.string.claim_detail_top_title,
                    claim?.id ?: 0L
                ),
                onBackClick = if (showBackButton) onBackClick else null,
                actions = {
                    if (claim != null) {
                        val pill = claim.status.toPillStyle()
                        AppStatusPill(
                            text = pill.label,
                            containerColor = pill.containerColor,
                            contentColor = pill.contentColor
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (claim != null && claim.status == ClaimStatus.PENDING && canReviewAsFinderOrAdmin) {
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
                        AppButton(
                            text = stringResource(R.string.claim_detail_action_reject),
                            onClick = onRejectClick,
                            variant = AppButtonVariant.DESTRUCTIVE,
                            leadingIcon = painterResource(R.drawable.ic_x),
                            enabled = !uiState.isActionInProgress,
                            modifier = Modifier.weight(0.85f)
                        )
                        AppButton(
                            text = stringResource(R.string.claim_detail_action_approve),
                            onClick = onApproveClick,
                            variant = AppButtonVariant.PRIMARY,
                            leadingIcon = painterResource(R.drawable.ic_shield_check),
                            isLoading = uiState.isActionInProgress,
                            modifier = Modifier.weight(1.3f)
                        )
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

            claim != null -> {
                val relTime = rememberRelativeTimeLabel(
                    createdAtIso = claim.createdAt,
                    fallbackEventDate = claim.lostDate.orEmpty()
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

                    // 4-Step Recovery Progress Stepper (clm04L..clm06L)
                    ClaimRecoveryStepper(status = claim.status)

                    // Completed verified recovery banner
                    if (claim.status == ClaimStatus.COMPLETED && uiState.successBannerRes == null) {
                        AppAlertBanner(
                            message = stringResource(R.string.claim_completed_banner),
                            variant = AppBannerVariant.SUCCESS
                        )
                    }

                    // Claimant waiting banner while PENDING
                    if (claim.status == ClaimStatus.PENDING && claim.isClaimant) {
                        AppAlertBanner(
                            message = stringResource(R.string.claim_detail_waiting_finder_banner),
                            variant = AppBannerVariant.INFO
                        )
                    }

                    // APPROVED — Claimant 6-Digit Pickup Pass (clm05L / clm05D)
                    if (claim.status == ClaimStatus.APPROVED && claim.isClaimant) {
                        ClaimantPickupPassCard(
                            plaintextOtp = uiState.generatedPlaintextOtp,
                            hasActiveServerCode = claim.hasActiveHandoverCode,
                            isGenerating = uiState.isGeneratingCode,
                            onGenerateCodeClick = onGenerateCodeClick,
                            border = border
                        )
                    }

                    // APPROVED — Finder / Admin 6-Digit OTP Verification (clm06L / clm06D)
                    if (claim.status == ClaimStatus.APPROVED && canReviewAsFinderOrAdmin) {
                        FinderVerifyOtpCard(
                            claimantName = claim.claimant.fullName,
                            otpValue = uiState.finderOtpInput,
                            otpErrorRes = uiState.otpErrorRes,
                            isVerifying = uiState.isVerifyingOtp,
                            onOtpChange = onOtpInputChange,
                            onConfirmHandoverClick = onConfirmHandoverClick,
                            border = border
                        )

                        AppAlertBanner(
                            message = stringResource(R.string.claim_verify_atomic_info),
                            variant = AppBannerVariant.INFO
                        )
                    }

                    // Reviewer Note Card (when reviewed)
                    if (!claim.reviewNote.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = colorScheme.surface,
                            border = border
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.claim_detail_reviewer_note_heading,
                                        (claim.reviewedBy?.fullName ?: claim.finder.fullName).uppercase()
                                    ),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = colorScheme.primary
                                )
                                Text(
                                    text = claim.reviewNote,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Parties Card (Claimant & Finder)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = colorScheme.surface,
                        border = border
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PartyMiniColumn(
                                party = claim.claimant,
                                roleLabel = stringResource(R.string.claim_detail_parties_claimant_role),
                                subMeta = relTime,
                                modifier = Modifier.weight(1f)
                            )
                            PartyMiniColumn(
                                party = claim.finder,
                                roleLabel = stringResource(R.string.claim_detail_parties_finder_role),
                                subMeta = claim.item.city,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Claimed Found Item Card
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.claim_detail_item_section),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = colorScheme.onBackground
                        )
                        val itemStatusPill = claim.item.status.toPillStyle()
                        AppItemRowCard(
                            title = claim.item.title,
                            subtitle = claim.item.city,
                            badgeText = itemStatusPill.label,
                            badgeContainerColor = itemStatusPill.containerColor,
                            badgeContentColor = itemStatusPill.contentColor,
                            thumbnailModel = claim.item.thumbnailUrl,
                            showChevron = true,
                            onClick = { onOpenItemClick(claim.item.id) }
                        )
                    }

                    // Optional Linked Lost Report Card
                    val linkedLost = claim.lostItem
                    if (linkedLost != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.claim_detail_linked_lost_section),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colorScheme.onBackground
                            )
                            val lostPill = linkedLost.status.toPillStyle()
                            AppItemRowCard(
                                title = linkedLost.title,
                                subtitle = linkedLost.city,
                                badgeText = lostPill.label,
                                badgeContainerColor = lostPill.containerColor,
                                badgeContentColor = lostPill.contentColor,
                                thumbnailModel = linkedLost.thumbnailUrl,
                                showChevron = true,
                                onClick = { onOpenItemClick(linkedLost.id) }
                            )
                        }
                    }

                    // Private Ownership Proof Card (clm04L / clm04D)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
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
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.claim_detail_proof_section),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = colorScheme.onSurface
                                )
                                val proofTypeLabel = claim.ownershipProofType
                                    ?.let { stringResource(it.labelRes()) }
                                    ?: stringResource(R.string.claim_proof_other)
                                AppStatusPill(
                                    text = proofTypeLabel.uppercase(),
                                    containerColor = colorScheme.primaryContainer,
                                    contentColor = colorScheme.onPrimaryContainer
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
                                        text = stringResource(R.string.claim_detail_identifying_heading),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = colorScheme.primary
                                    )
                                    Text(
                                        text = claim.identifyingDetails,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colorScheme.onSurface
                                    )
                                }
                            }

                            Text(
                                text = claim.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurface
                            )

                            if (!claim.lostLocation.isNullOrBlank() || !claim.lostDate.isNullOrBlank()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!claim.lostLocation.isNullOrBlank()) {
                                        Text(
                                            text = stringResource(
                                                R.string.claim_detail_lost_context_meta,
                                                claim.lostLocation
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (!claim.lostDate.isNullOrBlank()) {
                                        Text(
                                            text = stringResource(
                                                R.string.claim_detail_lost_date_meta,
                                                formatRawDateLabel(claim.lostDate)
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // Proof Attachments Gallery
                            if (claim.attachments.isNotEmpty()) {
                                ClaimAttachmentsGallery(
                                    attachments = claim.attachments,
                                    canDelete = claim.isClaimant && claim.status == ClaimStatus.PENDING,
                                    deletingAttachmentId = uiState.deletingAttachmentId,
                                    onDeleteAttachmentClick = onDeleteAttachmentClick
                                )
                            }
                        }
                    }

                    // Optional Review Note Input when Finder/Admin is reviewing a PENDING claim
                    if (claim.status == ClaimStatus.PENDING && canReviewAsFinderOrAdmin) {
                        AppTextField(
                            value = uiState.reviewNoteInput,
                            onValueChange = onReviewNoteChange,
                            label = stringResource(R.string.claim_detail_review_note_label),
                            placeholder = stringResource(R.string.claim_detail_review_note_placeholder),
                            enabled = !uiState.isActionInProgress
                        )
                    }

                    // Claimant Withdraw Action (PENDING or APPROVED)
                    if (claim.isClaimant &&
                        (claim.status == ClaimStatus.PENDING || claim.status == ClaimStatus.APPROVED)
                    ) {
                        AppButton(
                            text = stringResource(R.string.claim_detail_action_withdraw),
                            onClick = onRequestWithdrawClick,
                            variant = AppButtonVariant.DESTRUCTIVE,
                            enabled = !uiState.isActionInProgress,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Finder Cancel Approval Fallback while APPROVED (if claimant doesn't show up)
                    if (claim.status == ClaimStatus.APPROVED && canReviewAsFinderOrAdmin) {
                        Text(
                            text = stringResource(R.string.claim_detail_action_cancel_approval),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .clickable(
                                    enabled = !uiState.isActionInProgress && !uiState.isVerifyingOtp,
                                    role = Role.Button,
                                    onClick = onRejectClick
                                )
                                .padding(vertical = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    if (uiState.isWithdrawDialogVisible) {
        AlertDialog(
            onDismissRequest = onDismissWithdrawDialog,
            title = {
                Text(
                    text = stringResource(R.string.claim_withdraw_dialog_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.claim_withdraw_dialog_body),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmWithdrawClick,
                    enabled = !uiState.isActionInProgress
                ) {
                    Text(
                        text = stringResource(R.string.claim_withdraw_dialog_confirm),
                        color = colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissWithdrawDialog,
                    enabled = !uiState.isActionInProgress
                ) {
                    Text(text = stringResource(R.string.claim_withdraw_dialog_cancel))
                }
            }
        )
    }
}

@Composable
private fun PartyMiniColumn(
    party: ClaimParty,
    roleLabel: String,
    subMeta: String,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = party.initials,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = colorScheme.onPrimaryContainer
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = roleLabel,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.primary
            )
            Text(
                text = party.fullName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subMeta.isNotBlank()) {
                Text(
                    text = subMeta,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ClaimAttachmentsGallery(
    attachments: List<ClaimAttachment>,
    canDelete: Boolean,
    deletingAttachmentId: Long?,
    onDeleteAttachmentClick: (Long) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.claim_detail_attachments_heading, attachments.size),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colorScheme.onSurface
        )

        val pagerState = rememberPagerState(pageCount = { attachments.size })
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(MaterialTheme.shapes.medium)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val att = attachments[page]
                Box(modifier = Modifier.fillMaxSize()) {
                    AppRemoteImage(
                        model = att.fileUrl,
                        contentDescription = att.fileName ?: stringResource(R.string.cd_item_photo),
                        modifier = Modifier.fillMaxSize(),
                        fallbackIconSize = 48.dp
                    )

                    if (canDelete) {
                        AppCircularIconButton(
                            icon = painterResource(R.drawable.ic_trash_2),
                            contentDescription = stringResource(R.string.cd_delete_claim_attachment),
                            onClick = { onDeleteAttachmentClick(att.id) },
                            enabled = deletingAttachmentId == null,
                            tint = colorScheme.error,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        )
                    }
                }
            }

            if (attachments.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .clip(CircleShape)
                        .background(colorScheme.scrim.copy(alpha = 0.45f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(attachments.size) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .size(if (active) 8.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) {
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
    }
}

@Composable
private fun ClaimantPickupPassCard(
    plaintextOtp: String?,
    hasActiveServerCode: Boolean,
    isGenerating: Boolean,
    onGenerateCodeClick: () -> Unit,
    border: BorderStroke?
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colorScheme.surface,
        border = border
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.claim_pass_eyebrow),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.primary
                )
                if (hasActiveServerCode || plaintextOtp != null) {
                    AppStatusPill(
                        text = stringResource(R.string.claim_pass_valid_24h),
                        containerColor = colorScheme.secondaryContainer,
                        contentColor = colorScheme.onSecondaryContainer
                    )
                }
            }

            if (plaintextOtp != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    plaintextOtp.forEach { digit ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = MaterialTheme.shapes.small,
                            color = colorScheme.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = digit.toString(),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.claim_pass_tap_to_reveal_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                color = colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_shield_check),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = colorScheme.secondary
                    )
                    Text(
                        text = stringResource(R.string.claim_pass_safety_rule),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            AppButton(
                text = stringResource(
                    if (plaintextOtp == null) {
                        R.string.claim_pass_show_code_cta
                    } else {
                        R.string.claim_pass_new_code_cta
                    }
                ),
                onClick = onGenerateCodeClick,
                variant = if (plaintextOtp == null) {
                    AppButtonVariant.PRIMARY
                } else {
                    AppButtonVariant.SECONDARY
                },
                leadingIcon = painterResource(
                    if (plaintextOtp == null) R.drawable.ic_key_round else R.drawable.ic_refresh_cw
                ),
                isLoading = isGenerating,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun FinderVerifyOtpCard(
    claimantName: String,
    otpValue: String,
    @StringRes otpErrorRes: Int?,
    isVerifying: Boolean,
    onOtpChange: (String) -> Unit,
    onConfirmHandoverClick: () -> Unit,
    border: BorderStroke?
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colorScheme.surface,
        border = border
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.claim_verify_eyebrow),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colorScheme.primary
            )
            Text(
                text = stringResource(R.string.claim_verify_subtitle, claimantName),
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )

            AppOtpInput(
                value = otpValue,
                onValueChange = onOtpChange,
                isError = otpErrorRes != null,
                errorMessage = otpErrorRes?.let { stringResource(it) },
                enabled = !isVerifying
            )

            AppButton(
                text = stringResource(R.string.claim_verify_confirm_cta),
                onClick = onConfirmHandoverClick,
                variant = AppButtonVariant.ACCENT,
                leadingIcon = painterResource(R.drawable.ic_shield_check),
                isLoading = isVerifying,
                enabled = otpValue.length == 6,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "ClaimDetail Claimant Pass — Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "ClaimDetail Finder OTP — Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ClaimDetailScreenPreview() {
    BelongiTheme {
        val isDark = isSystemInDarkTheme()
        ClaimDetailScreen(
            uiState = ClaimDetailUiState(
                isLoading = false,
                generatedPlaintextOtp = if (!isDark) "482915" else null,
                finderOtpInput = if (isDark) "4829" else "",
                claim = ClaimDetail(
                    id = 1042L,
                    status = ClaimStatus.APPROVED,
                    item = ClaimItemPreview(
                        id = 101L,
                        title = "Black leather wallet",
                        itemType = ItemType.FOUND,
                        status = ItemStatus.OPEN,
                        city = "Colombo 07"
                    ),
                    claimant = ClaimParty(id = 20L, fullName = "Sachintha Prabash"),
                    finder = ClaimParty(id = 10L, fullName = "Kasun Silva"),
                    description = "Dropped near City Park fountain bench around 5:15 PM.",
                    identifyingDetails = "2 cm scratch near inner fold, blue university sticker & BOC debit card ending 4821.",
                    ownershipProofType = OwnershipProofType.RECEIPT,
                    reviewNote = "Details match — meet at City Park security office.",
                    hasActiveHandoverCode = true,
                    isClaimant = !isDark,
                    isFinder = isDark,
                    createdAt = "2026-12-30T10:00:00Z"
                )
            ),
            onBackClick = {},
            onRetryClick = {},
            onOpenItemClick = {},
            onReviewNoteChange = {},
            onApproveClick = {},
            onRejectClick = {},
            onGenerateCodeClick = {},
            onOtpInputChange = {},
            onConfirmHandoverClick = {},
            onRequestWithdrawClick = {},
            onDismissWithdrawDialog = {},
            onConfirmWithdrawClick = {},
            onDeleteAttachmentClick = {}
        )
    }
}
