package com.belongi.mobile.feature.item.presentation.report

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.belongi.mobile.R
import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemReporter
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.model.ItemType
import com.belongi.mobile.feature.item.domain.usecase.SubmitStage
import com.belongi.mobile.feature.item.domain.usecase.ValidateItemReportInputUseCase
import com.belongi.mobile.feature.item.presentation.toDisplayDate
import com.belongi.mobile.feature.item.presentation.toPillStyle
import com.belongi.mobile.ui.components.AppAlertBanner
import com.belongi.mobile.ui.components.AppBannerVariant
import com.belongi.mobile.ui.components.AppButton
import com.belongi.mobile.ui.components.AppButtonVariant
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
fun ReportItemRoute(
    mode: ReportFormMode,
    onBackClick: () -> Unit,
    onViewSubmittedReport: (Long) -> Unit,
    onBackToHome: () -> Unit,
    onEditCompleted: (Long) -> Unit,
    viewModel: ReportItemViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var isPhotoSourceSheetVisible by rememberSaveable { mutableStateOf(false) }
    var pendingCameraUriString by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(mode) {
        viewModel.initialize(mode)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is ReportItemEvent.EditCompleted -> onEditCompleted(event.itemId)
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
            maxItems = ReportItemViewModel.MAX_PHOTOS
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
            deleteTempCameraFile(context, capturedUri)
        }
    }

    val launchCameraCapture = {
        val tempFile = createTempCameraPhotoFile(context)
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
    ) { isGranted ->
        if (isGranted) {
            launchCameraCapture()
        } else {
            viewModel.onPhotoError(R.string.item_error_camera_permission_denied)
        }
    }

    val launchGalleryPicker = {
        val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        if (uiState.remainingPhotoSlots <= 1) {
            singlePhotoLauncher.launch(request)
        } else {
            multiplePhotoLauncher.launch(request)
        }
    }

    val submittedItem = uiState.submittedItem
    if (submittedItem != null) {
        ReportSubmittedScreen(
            item = submittedItem,
            onViewReportClick = { onViewSubmittedReport(submittedItem.id) },
            onBackToHomeClick = onBackToHome
        )
    } else {
        ReportItemScreen(
            uiState = uiState,
            onBackClick = onBackClick,
            onAddPhotosClick = { isPhotoSourceSheetVisible = true },
            onRemovePhotoSlot = viewModel::onRemovePhotoSlot,
            onTitleChange = viewModel::onTitleChanged,
            onDescriptionChange = viewModel::onDescriptionChanged,
            onOpenCategoryPicker = viewModel::onOpenCategorySheet,
            onDismissCategoryPicker = viewModel::onDismissCategorySheet,
            onSelectCategory = viewModel::onCategorySelected,
            onRetryLoadCategories = { viewModel.loadCategories(forceRefresh = true) },
            onOpenDatePicker = viewModel::onOpenDatePicker,
            onDismissDatePicker = viewModel::onDismissDatePicker,
            onSelectDate = viewModel::onDateSelected,
            onLocationChange = viewModel::onLocationChanged,
            onCityChange = viewModel::onCityChanged,
            onPhoneChange = viewModel::onContactPhoneChanged,
            onSubmitClick = viewModel::onSubmitClicked,
            onViewPartialReportClick = {
                uiState.partialCreatedItem?.let { onViewSubmittedReport(it.id) }
            },
            onRetryInitialLoad = viewModel::retryInitialLoad
        )

        if (isPhotoSourceSheetVisible) {
            AppPhotoSourceSheet(
                remainingSlots = uiState.remainingPhotoSlots,
                onTakePhotoClick = {
                    isPhotoSourceSheetVisible = false
                    val hasCameraPermission = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasCameraPermission) {
                        launchCameraCapture()
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                onChooseGalleryClick = {
                    isPhotoSourceSheetVisible = false
                    launchGalleryPicker()
                },
                onDismiss = { isPhotoSourceSheetVisible = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportItemScreen(
    uiState: ReportItemUiState,
    onBackClick: () -> Unit,
    onAddPhotosClick: () -> Unit,
    onRemovePhotoSlot: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onOpenCategoryPicker: () -> Unit,
    onDismissCategoryPicker: () -> Unit,
    onSelectCategory: (Long, String) -> Unit,
    onRetryLoadCategories: () -> Unit,
    onOpenDatePicker: () -> Unit,
    onDismissDatePicker: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onLocationChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    onViewPartialReportClick: () -> Unit,
    onRetryInitialLoad: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val isLost = uiState.itemType == ItemType.LOST

    val topTitle = when {
        uiState.isEditMode -> stringResource(R.string.report_edit_top_title)
        isLost -> stringResource(R.string.report_lost_top_title)
        else -> stringResource(R.string.report_found_top_title)
    }
    val typePill = uiState.itemType.toPillStyle()

    val photoSlots = remember(uiState.existingRemotePhotos, uiState.newLocalPhotoUris) {
        val remote = uiState.existingRemotePhotos.map { img ->
            AppPhotoSlot(
                id = "${ReportItemViewModel.REMOTE_SLOT_PREFIX}${img.id}",
                model = img.imageUrl
            )
        }
        val local = uiState.newLocalPhotoUris.map { uri ->
            AppPhotoSlot(
                id = "${ReportItemViewModel.LOCAL_SLOT_PREFIX}$uri",
                model = uri
            )
        }
        remote + local
    }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            AppTopBar(
                title = topTitle,
                subtitle = stringResource(R.string.report_top_subtitle),
                onBackClick = onBackClick,
                actions = {
                    AppStatusPill(
                        text = typePill.label,
                        containerColor = typePill.containerColor,
                        contentColor = typePill.contentColor
                    )
                }
            )
        },
        bottomBar = {
            if (!uiState.isInitialLoading && uiState.initialLoadErrorRes == null) {
                Surface(
                    color = if (isDark) colorScheme.surfaceContainerLow else colorScheme.surface,
                    border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.isSubmitting && uiState.submitStage != null) {
                            Text(
                                text = stringResource(
                                    when (uiState.submitStage) {
                                        SubmitStage.SAVING_DETAILS -> R.string.report_stage_saving_details
                                        SubmitStage.UPLOADING_PHOTOS -> R.string.report_stage_uploading_photos
                                    }
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.primary,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }

                        if (uiState.partialCreatedItem != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AppButton(
                                    text = stringResource(R.string.report_view_without_photos_button),
                                    onClick = onViewPartialReportClick,
                                    variant = AppButtonVariant.SECONDARY,
                                    enabled = !uiState.isSubmitting,
                                    modifier = Modifier.weight(1f)
                                )
                                AppButton(
                                    text = stringResource(R.string.report_retry_photos_button),
                                    onClick = onSubmitClick,
                                    isLoading = uiState.isSubmitting,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            AppButton(
                                text = stringResource(
                                    if (uiState.isEditMode) {
                                        R.string.report_save_changes_button
                                    } else {
                                        R.string.report_submit_button
                                    }
                                ),
                                onClick = onSubmitClick,
                                isLoading = uiState.isSubmitting,
                                leadingIcon = painterResource(
                                    if (uiState.isEditMode) R.drawable.ic_check else R.drawable.ic_arrow_right
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            uiState.isInitialLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colorScheme.primary)
                }
            }

            uiState.initialLoadErrorRes != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AppAlertBanner(
                        message = stringResource(uiState.initialLoadErrorRes),
                        variant = AppBannerVariant.ERROR
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    AppButton(
                        text = stringResource(R.string.admin_category_retry),
                        onClick = onRetryInitialLoad,
                        variant = AppButtonVariant.SECONDARY
                    )
                }
            }

            else -> {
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
                            if (windowSize.isTabletOrLarger) Modifier.widthIn(max = 760.dp) else Modifier
                        )
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(
                            when {
                                uiState.isEditMode -> R.string.report_edit_form_hint
                                isLost -> R.string.report_lost_form_hint
                                else -> R.string.report_found_form_hint
                            }
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )

                    if (uiState.bannerErrorRes != null) {
                        AppAlertBanner(
                            message = stringResource(uiState.bannerErrorRes),
                            variant = if (uiState.partialCreatedItem != null) {
                                AppBannerVariant.WARNING
                            } else {
                                AppBannerVariant.ERROR
                            }
                        )
                    }

                    AppPhotoPickerRow(
                        photos = photoSlots,
                        onAddClick = onAddPhotosClick,
                        onRemoveClick = onRemovePhotoSlot,
                        maxPhotos = ReportItemViewModel.MAX_PHOTOS,
                        enabled = !uiState.isSubmitting,
                        errorMessage = uiState.photoErrorRes?.let { stringResource(it) }
                    )

                    AppTextField(
                        value = uiState.title,
                        onValueChange = onTitleChange,
                        label = stringResource(R.string.report_field_title_label),
                        placeholder = stringResource(
                            if (isLost) {
                                R.string.report_field_title_lost_placeholder
                            } else {
                                R.string.report_field_title_found_placeholder
                            }
                        ),
                        enabled = !uiState.isSubmitting,
                        errorMessage = uiState.titleErrorRes?.let { stringResource(it) },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Next
                        )
                    )

                    AppTextArea(
                        value = uiState.description,
                        onValueChange = onDescriptionChange,
                        label = stringResource(R.string.report_field_desc_label),
                        placeholder = stringResource(R.string.report_field_desc_placeholder),
                        maxLength = ValidateItemReportInputUseCase.MAX_DESCRIPTION_LENGTH,
                        enabled = !uiState.isSubmitting,
                        errorMessage = uiState.descriptionErrorRes?.let { stringResource(it) },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences
                        )
                    )

                    AppTextField(
                        value = uiState.selectedCategoryLabel,
                        onValueChange = {},
                        label = stringResource(R.string.report_field_category_label),
                        placeholder = stringResource(R.string.report_field_category_placeholder),
                        leadingIcon = painterResource(R.drawable.ic_tag),
                        trailingContent = {
                            Icon(
                                painter = painterResource(R.drawable.ic_chevron_down),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = colorScheme.onSurfaceVariant
                            )
                        },
                        readOnly = true,
                        enabled = !uiState.isSubmitting,
                        onClick = onOpenCategoryPicker,
                        errorMessage = uiState.categoryErrorRes?.let { stringResource(it) }
                    )

                    AppTextField(
                        value = uiState.eventDate.toDisplayDate(),
                        onValueChange = {},
                        label = stringResource(
                            if (isLost) {
                                R.string.report_field_date_lost_label
                            } else {
                                R.string.report_field_date_found_label
                            }
                        ),
                        placeholder = stringResource(R.string.report_field_date_placeholder),
                        leadingIcon = painterResource(R.drawable.ic_calendar),
                        readOnly = true,
                        enabled = !uiState.isSubmitting,
                        onClick = onOpenDatePicker,
                        errorMessage = uiState.dateErrorRes?.let { stringResource(it) }
                    )

                    AppTextField(
                        value = uiState.locationName,
                        onValueChange = onLocationChange,
                        label = stringResource(
                            if (isLost) {
                                R.string.report_field_location_lost_label
                            } else {
                                R.string.report_field_location_found_label
                            }
                        ),
                        placeholder = stringResource(R.string.report_field_location_placeholder),
                        leadingIcon = painterResource(R.drawable.ic_map_pin),
                        enabled = !uiState.isSubmitting,
                        errorMessage = uiState.locationErrorRes?.let { stringResource(it) },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        )
                    )

                    AppTextField(
                        value = uiState.city,
                        onValueChange = onCityChange,
                        label = stringResource(R.string.report_field_city_label),
                        placeholder = stringResource(R.string.report_field_city_placeholder),
                        leadingIcon = painterResource(R.drawable.ic_map_pin),
                        enabled = !uiState.isSubmitting,
                        errorMessage = uiState.cityErrorRes?.let { stringResource(it) },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        )
                    )

                    AppTextField(
                        value = uiState.contactPhone,
                        onValueChange = onPhoneChange,
                        label = stringResource(R.string.report_field_phone_label),
                        placeholder = stringResource(R.string.report_field_phone_placeholder),
                        leadingIcon = painterResource(R.drawable.ic_phone),
                        supportingText = stringResource(R.string.report_field_phone_helper),
                        enabled = !uiState.isSubmitting,
                        errorMessage = uiState.phoneErrorRes?.let { stringResource(it) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Done
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
                }
            }
        }
    }

    if (uiState.isCategorySheetOpen) {
        CategoryPickerBottomSheet(
            categories = uiState.categories,
            selectedCategoryId = uiState.selectedCategoryId,
            isLoading = uiState.isCategoriesLoading,
            isError = uiState.isCategoriesError,
            onSelectCategory = onSelectCategory,
            onRetry = onRetryLoadCategories,
            onDismiss = onDismissCategoryPicker
        )
    }

    if (uiState.isDatePickerOpen) {
        val todayUtcMillis = remember {
            LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val initialSelectedMillis = remember(uiState.eventDate) {
            uiState.eventDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialSelectedMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= todayUtcMillis

                override fun isSelectableYear(year: Int): Boolean =
                    year <= LocalDate.now().year
            }
        )

        DatePickerDialog(
            onDismissRequest = onDismissDatePicker,
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val pickedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            onSelectDate(pickedDate)
                        } else {
                            onDismissDatePicker()
                        }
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

/**
 * Non-AI Report Submitted confirmation screen matching updated belongi-ui.pen frame IP17c.
 */
@Composable
fun ReportSubmittedScreen(
    item: ItemDetail,
    onViewReportClick: () -> Unit,
    onBackToHomeClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val border = if (isDark) null else BorderStroke(1.dp, colorScheme.outline)
    val statusStyle = item.status.toPillStyle()
    val typeLabel = stringResource(
        if (item.itemType == ItemType.LOST) {
            R.string.item_detail_event_lost_prefix
        } else {
            R.string.item_detail_event_found_prefix
        }
    )

    Scaffold(
        containerColor = colorScheme.background,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppButton(
                    text = stringResource(R.string.report_submitted_view_button),
                    onClick = onViewReportClick,
                    modifier = Modifier.fillMaxWidth()
                )
                AppButton(
                    text = stringResource(R.string.report_submitted_home_button),
                    onClick = onBackToHomeClick,
                    variant = AppButtonVariant.SECONDARY,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(44.dp),
                    tint = colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.report_submitted_title),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.report_submitted_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = CircleShape,
                color = colorScheme.surface,
                border = border
            ) {
                Text(
                    text = stringResource(R.string.report_submitted_id_chip, item.id),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Published Summary Card (matches updated IP17c node u4c1Qs)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = colorScheme.surface,
                border = border
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_circle_check),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (isDark) colorScheme.secondary else colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = stringResource(R.string.report_submitted_published_label),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (isDark) colorScheme.secondary else colorScheme.onSecondaryContainer
                            )
                        }

                        AppStatusPill(
                            text = statusStyle.label,
                            containerColor = statusStyle.containerColor,
                            contentColor = statusStyle.contentColor
                        )
                    }

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colorScheme.onSurface
                    )

                    Text(
                        text = stringResource(
                            R.string.report_submitted_summary_meta,
                            typeLabel,
                            item.categoryName,
                            item.city
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SubmittedStepRow(
                    iconRes = R.drawable.ic_search,
                    text = stringResource(R.string.report_submitted_step_1)
                )
                SubmittedStepRow(
                    iconRes = R.drawable.ic_message_circle,
                    text = stringResource(R.string.report_submitted_step_2)
                )
                SubmittedStepRow(
                    iconRes = R.drawable.ic_shield_check,
                    text = stringResource(R.string.report_submitted_step_3)
                )
            }
        }
    }
}

@Composable
private fun SubmittedStepRow(
    iconRes: Int,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private const val CAMERA_CACHE_DIR = "camera_photos"
private const val STALE_CAMERA_FILE_MAX_AGE_MS = 24L * 60L * 60L * 1000L

private fun createTempCameraPhotoFile(context: Context): File? {
    return runCatching {
        val dir = File(context.cacheDir, CAMERA_CACHE_DIR).apply {
            if (!exists()) mkdirs()
        }
        val cutoff = System.currentTimeMillis() - STALE_CAMERA_FILE_MAX_AGE_MS
        dir.listFiles()?.forEach { file ->
            if (file.isFile && file.lastModified() < cutoff) {
                file.delete()
            }
        }
        File(dir, "belongi_${UUID.randomUUID()}.jpg").apply {
            createNewFile()
        }
    }.getOrNull()
}

private fun deleteTempCameraFile(context: Context, uriString: String) {
    runCatching {
        val fileName = Uri.parse(uriString).lastPathSegment ?: return
        val file = File(File(context.cacheDir, CAMERA_CACHE_DIR), fileName)
        if (file.exists()) {
            file.delete()
        }
    }
}

@Preview(name = "ReportItem — Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "ReportItem — Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ReportItemScreenPreview() {
    BelongiTheme {
        ReportItemScreen(
            uiState = ReportItemUiState(
                itemType = ItemType.LOST,
                title = "Black leather wallet",
                description = "Bifold wallet with small scratch on front fold.",
                selectedCategoryId = 1L,
                selectedCategoryLabel = "Wallets & Purses · Bifold Wallets",
                locationName = "Colombo City Park",
                city = "Colombo 07",
                contactPhone = "+94 77 123 4567"
            ),
            onBackClick = {},
            onAddPhotosClick = {},
            onRemovePhotoSlot = {},
            onTitleChange = {},
            onDescriptionChange = {},
            onOpenCategoryPicker = {},
            onDismissCategoryPicker = {},
            onSelectCategory = { _, _ -> },
            onRetryLoadCategories = {},
            onOpenDatePicker = {},
            onDismissDatePicker = {},
            onSelectDate = {},
            onLocationChange = {},
            onCityChange = {},
            onPhoneChange = {},
            onSubmitClick = {},
            onViewPartialReportClick = {}
        )
    }
}

@Preview(name = "ReportSubmitted — Light", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(
    name = "ReportSubmitted — Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 844,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ReportSubmittedScreenPreview() {
    BelongiTheme {
        ReportSubmittedScreen(
            item = ItemDetail(
                id = 24817L,
                title = "Black leather wallet",
                description = "Lost near main gate",
                itemType = ItemType.LOST,
                status = ItemStatus.OPEN,
                categoryId = 1L,
                categoryName = "Wallets & Purses",
                locationName = "Colombo City Park",
                city = "Colombo 07",
                eventDate = "2026-12-30",
                reporter = ItemReporter(id = 7L, fullName = "Sachin Prabash"),
                isOwner = true
            ),
            onViewReportClick = {},
            onBackToHomeClick = {}
        )
    }
}
