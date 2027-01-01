package com.belongi.mobile.feature.claim.presentation.submit

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.belongi.mobile.R
import com.belongi.mobile.feature.claim.domain.model.OwnershipProofType
import com.belongi.mobile.feature.claim.presentation.labelRes
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemSummary
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.presentation.toDisplayDate
import com.belongi.mobile.feature.item.presentation.toPillStyle
import com.belongi.mobile.ui.components.AppAlertBanner
import com.belongi.mobile.ui.components.AppBannerVariant
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
import com.belongi.mobile.ui.components.AppFilterChipItem
import com.belongi.mobile.ui.components.AppFilterChipRow
import com.belongi.mobile.ui.components.AppPhotoPickerRow
import com.belongi.mobile.ui.components.AppPhotoSlot
import com.belongi.mobile.ui.components.AppPhotoSourceSheet
import com.belongi.mobile.ui.components.AppStatusPill
import com.belongi.mobile.ui.components.AppTextArea
import com.belongi.mobile.ui.components.AppTextField
import com.belongi.mobile.ui.components.AppTopBar
import com.belongi.mobile.ui.layout.LocalAppWindowSize
import com.belongi.mobile.ui.theme.BelongiTheme
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID

@Composable
fun SubmitClaimRoute(
    itemId: Long,
    itemTitle: String,
    itemCity: String,
    onBackClick: () -> Unit,
    onClaimSubmitted: (Long) -> Unit,
    viewModel: SubmitClaimViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var isPhotoSourceSheetVisible by rememberSaveable { mutableStateOf(false) }
    var pendingCameraUriString by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(itemId) {
        viewModel.initialize(
            itemId = itemId,
            itemTitle = itemTitle,
            itemCity = itemCity
        )
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is SubmitClaimEvent.ClaimSubmitted -> onClaimSubmitted(event.claimId)
            }
        }
    }

    val singlePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onPhotosPicked(listOf(uri.toString()))
        }
    }

    val multiplePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(
            maxItems = SubmitClaimViewModel.MAX_PHOTOS
        )
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.onPhotosPicked(uris.map { it.toString() })
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val capturedUri = pendingCameraUriString
        pendingCameraUriString = null
        if (success && !capturedUri.isNullOrBlank()) {
            viewModel.onPhotosPicked(listOf(capturedUri))
        } else if (!capturedUri.isNullOrBlank()) {
            deleteTempClaimCameraFile(context, capturedUri)
        }
    }

    val launchCameraCapture = {
        val tempFile = createTempClaimCameraFile(context)
        if (tempFile == null) {
            viewModel.onPhotoError(R.string.item_error_camera_unavailable)
        } else {
            val contentUri = runCatching {
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    tempFile
                )
            }.getOrNull()

            if (contentUri == null) {
                tempFile.delete()
                viewModel.onPhotoError(R.string.item_error_camera_unavailable)
            } else {
                pendingCameraUriString = contentUri.toString()
                runCatching {
                    takePictureLauncher.launch(contentUri)
                }.onFailure {
                    pendingCameraUriString = null
                    tempFile.delete()
                    viewModel.onPhotoError(R.string.item_error_camera_unavailable)
                }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        } else {
            viewModel.onPhotoError(R.string.item_error_camera_permission_denied)
        }
    }

    SubmitClaimScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onProofTypeSelected = viewModel::onProofTypeSelected,
        onIdentifyingDetailsChange = viewModel::onIdentifyingDetailsChanged,
        onDescriptionChange = viewModel::onDescriptionChanged,
        onLostLocationChange = viewModel::onLostLocationChanged,
        onOpenDatePicker = viewModel::onOpenDatePicker,
        onDismissDatePicker = viewModel::onDismissDatePicker,
        onLostDateSelected = viewModel::onLostDateSelected,
        onLinkedLostReportSelected = viewModel::onLinkedLostReportSelected,
        onAddPhotoClick = {
            if (uiState.selectedLocalPhotoUris.size < SubmitClaimViewModel.MAX_PHOTOS) {
                isPhotoSourceSheetVisible = true
            }
        },
        onRemovePhotoClick = viewModel::onRemoveLocalPhoto,
        onSubmitClick = viewModel::onSubmitClicked,
        onOpenWithoutPhotosClick = viewModel::onOpenWithoutPhotosClicked
    )

    if (isPhotoSourceSheetVisible) {
        val remaining = (SubmitClaimViewModel.MAX_PHOTOS - uiState.selectedLocalPhotoUris.size)
            .coerceAtLeast(1)
        AppPhotoSourceSheet(
            remainingSlots = remaining,
            onTakePhotoClick = {
                isPhotoSourceSheetVisible = false
                val hasCamPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (hasCamPermission) {
                    launchCameraCapture()
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onChooseGalleryClick = {
                isPhotoSourceSheetVisible = false
                val mediaRequest = PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
                if (remaining == 1) {
                    singlePhotoLauncher.launch(mediaRequest)
                } else {
                    multiplePhotoLauncher.launch(mediaRequest)
                }
            },
            onDismiss = { isPhotoSourceSheetVisible = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitClaimScreen(
    uiState: SubmitClaimUiState,
    onBackClick: () -> Unit,
    onProofTypeSelected: (OwnershipProofType) -> Unit,
    onIdentifyingDetailsChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onLostLocationChange: (String) -> Unit,
    onOpenDatePicker: () -> Unit,
    onDismissDatePicker: () -> Unit,
    onLostDateSelected: (LocalDate?) -> Unit,
    onLinkedLostReportSelected: (Long?) -> Unit,
    onAddPhotoClick: () -> Unit,
    onRemovePhotoClick: (String) -> Unit,
    onSubmitClick: () -> Unit,
    onOpenWithoutPhotosClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
    val fieldsLocked = uiState.isSubmitting || uiState.createdClaimId != null

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.claim_submit_top_title),
                subtitle = stringResource(R.string.claim_submit_top_subtitle),
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            Surface(
                color = if (isDark) colorScheme.surfaceContainerLow else colorScheme.surface,
                border = border
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppButton(
                        text = stringResource(
                            if (uiState.isPartialUploadFailure) {
                                R.string.claim_submit_retry_photos_cta
                            } else {
                                R.string.claim_submit_cta
                            }
                        ),
                        onClick = onSubmitClick,
                        variant = AppButtonVariant.PRIMARY,
                        leadingIcon = painterResource(R.drawable.ic_shield_check),
                        isLoading = uiState.isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (uiState.isPartialUploadFailure && uiState.createdClaimId != null) {
                        AppButton(
                            text = stringResource(R.string.claim_submit_open_without_photos_cta),
                            onClick = onOpenWithoutPhotosClick,
                            variant = AppButtonVariant.SECONDARY,
                            enabled = !uiState.isSubmitting,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        val windowSize = LocalAppWindowSize.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = if (windowSize.isTabletOrLarger) Alignment.TopCenter else Alignment.TopStart
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (windowSize.isTabletOrLarger) Modifier.widthIn(max = 720.dp) else Modifier
                )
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

            // Private proof reassurance banner (matches clm01L / clm01D)
            AppAlertBanner(
                message = stringResource(R.string.claim_submit_privacy_banner),
                variant = AppBannerVariant.INFO
            )

            // Target Found Item Summary Strip
            if (uiState.targetItemTitle.isNotBlank()) {
                val foundPill = ItemType.FOUND.toPillStyle()
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = colorScheme.surface,
                    border = border
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_package_search),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = colorScheme.onPrimaryContainer
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = uiState.targetItemTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (uiState.targetItemCity.isNotBlank()) {
                                Text(
                                    text = stringResource(
                                        R.string.claim_submit_target_meta,
                                        uiState.targetItemCity
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        AppStatusPill(
                            text = foundPill.label,
                            containerColor = foundPill.containerColor,
                            contentColor = foundPill.contentColor
                        )
                    }
                }
            }

            // Ownership Proof Type Chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.claim_submit_proof_type_label),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colorScheme.onBackground
                )
                val proofChips = OwnershipProofType.entries.map { type ->
                    AppFilterChipItem(
                        id = type.name,
                        label = stringResource(type.labelRes()),
                        isSelected = uiState.selectedProofType == type
                    )
                }
                AppFilterChipRow(
                    chips = proofChips,
                    onChipSelected = { id ->
                        if (!fieldsLocked) {
                            OwnershipProofType.entries
                                .firstOrNull { it.name == id }
                                ?.let(onProofTypeSelected)
                        }
                    },
                    contentPadding = PaddingValues(0.dp)
                )
            }

            // Hidden Identifying Details (Required)
            AppTextArea(
                value = uiState.identifyingDetails,
                onValueChange = onIdentifyingDetailsChange,
                label = stringResource(R.string.claim_submit_identifying_label),
                placeholder = stringResource(R.string.claim_submit_identifying_placeholder),
                enabled = !fieldsLocked,
                maxLength = SubmitClaimViewModel.MAX_TEXT_LENGTH,
                errorMessage = uiState.identifyingDetailsErrorRes?.let { stringResource(it) }
            )

            // How & Where You Lost It (Required)
            AppTextArea(
                value = uiState.description,
                onValueChange = onDescriptionChange,
                label = stringResource(R.string.claim_submit_description_label),
                placeholder = stringResource(R.string.claim_submit_description_placeholder),
                enabled = !fieldsLocked,
                maxLength = SubmitClaimViewModel.MAX_TEXT_LENGTH,
                errorMessage = uiState.descriptionErrorRes?.let { stringResource(it) }
            )

            // Optional Where Lost & Date Lost
            AppTextField(
                value = uiState.lostLocation,
                onValueChange = onLostLocationChange,
                label = stringResource(R.string.claim_submit_location_label),
                placeholder = stringResource(R.string.claim_submit_location_placeholder),
                leadingIcon = painterResource(R.drawable.ic_map_pin),
                enabled = !fieldsLocked,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                errorMessage = uiState.lostLocationErrorRes?.let { stringResource(it) }
            )

            AppTextField(
                value = uiState.lostDate?.toDisplayDate().orEmpty(),
                onValueChange = {},
                label = stringResource(R.string.claim_submit_date_label),
                placeholder = stringResource(R.string.claim_submit_date_placeholder),
                leadingIcon = painterResource(R.drawable.ic_calendar),
                readOnly = true,
                enabled = !fieldsLocked,
                onClick = if (!fieldsLocked) onOpenDatePicker else null,
                errorMessage = uiState.lostDateErrorRes?.let { stringResource(it) }
            )

            // Optional Link to User's Open LOST Report
            if (uiState.linkableLostReports.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.claim_submit_link_lost_label),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colorScheme.onBackground
                    )

                    LinkedLostOptionCard(
                        title = stringResource(R.string.claim_submit_link_lost_none),
                        subtitle = null,
                        isSelected = uiState.selectedLostItemId == null,
                        enabled = !fieldsLocked,
                        border = border,
                        onClick = { onLinkedLostReportSelected(null) }
                    )

                    uiState.linkableLostReports.forEach { report ->
                        LinkedLostOptionCard(
                            title = report.title,
                            subtitle = "${report.city} · ${report.categoryName}",
                            isSelected = uiState.selectedLostItemId == report.id,
                            enabled = !fieldsLocked,
                            border = border,
                            onClick = { onLinkedLostReportSelected(report.id) }
                        )
                    }

                    Text(
                        text = stringResource(R.string.claim_submit_link_lost_helper),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            // Proof Photos (0..4)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.claim_submit_photos_label),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colorScheme.onBackground
                )

                val slots = uiState.selectedLocalPhotoUris.map { uri ->
                    AppPhotoSlot(
                        id = uri,
                        model = uri
                    )
                }
                AppPhotoPickerRow(
                    photos = slots,
                    maxPhotos = SubmitClaimViewModel.MAX_PHOTOS,
                    enabled = !uiState.isSubmitting,
                    onAddClick = onAddPhotoClick,
                    onRemoveClick = onRemovePhotoClick
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
        }
    }

    if (uiState.isDatePickerOpen) {
        val todayUtcMillis = LocalDate.now()
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val initialMillis = uiState.lostDate
            ?.atStartOfDay(ZoneOffset.UTC)
            ?.toInstant()
            ?.toEpochMilli()
            ?: todayUtcMillis

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= todayUtcMillis
            }
        )

        DatePickerDialog(
            onDismissRequest = onDismissDatePicker,
            confirmButton = {
                TextButton(
                    onClick = {
                        val selected = datePickerState.selectedDateMillis?.let { millis ->
                            Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        onLostDateSelected(selected)
                    }
                ) {
                    Text(text = stringResource(R.string.report_date_picker_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDatePicker) {
                    Text(text = stringResource(R.string.report_date_picker_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun LinkedLostOptionCard(
    title: String,
    subtitle: String?,
    isSelected: Boolean,
    enabled: Boolean,
    border: BorderStroke?,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(enabled = enabled, role = Role.RadioButton, onClick = onClick),
        shape = MaterialTheme.shapes.small,
        color = if (isSelected) colorScheme.primaryContainer else colorScheme.surface,
        border = if (isSelected) BorderStroke(1.5.dp, colorScheme.primary) else border
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(
                    if (isSelected) R.drawable.ic_circle_check else R.drawable.ic_clipboard_list
                ),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (isSelected) colorScheme.primary else colorScheme.onSurfaceVariant
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected) {
                            colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        } else {
                            colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun createTempClaimCameraFile(context: Context): File? = runCatching {
    val dir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
    File(dir, "claim_${UUID.randomUUID()}.jpg").apply { createNewFile() }
}.getOrNull()

private fun deleteTempClaimCameraFile(context: Context, uriString: String) {
    runCatching {
        val uri = Uri.parse(uriString)
        context.contentResolver.delete(uri, null, null)
    }
}

@Preview(name = "SubmitClaim — Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "SubmitClaim — Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SubmitClaimScreenPreview() {
    BelongiTheme {
        SubmitClaimScreen(
            uiState = SubmitClaimUiState(
                targetItemId = 101L,
                targetItemTitle = "Black leather wallet",
                targetItemCity = "Colombo 07",
                identifyingDetails = "2 cm scratch near inner fold, blue university sticker & BOC debit card ending 4821.",
                description = "Dropped near the City Park fountain bench around 5:15 PM after jogging.",
                linkableLostReports = listOf(
                    ItemSummary(
                        id = 201L,
                        title = "My lost black wallet",
                        itemType = ItemType.LOST,
                        status = ItemStatus.OPEN,
                        categoryId = 1L,
                        categoryName = "Wallets",
                        locationName = "City Park",
                        city = "Colombo 07",
                        eventDate = "2026-12-30"
                    )
                ),
                selectedLostItemId = 201L
            ),
            onBackClick = {},
            onProofTypeSelected = {},
            onIdentifyingDetailsChange = {},
            onDescriptionChange = {},
            onLostLocationChange = {},
            onOpenDatePicker = {},
            onDismissDatePicker = {},
            onLostDateSelected = {},
            onLinkedLostReportSelected = {},
            onAddPhotoClick = {},
            onRemovePhotoClick = {},
            onSubmitClick = {},
            onOpenWithoutPhotosClick = {}
        )
    }
}
