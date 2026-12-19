package com.sugarcane.purchyflow.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.sugarcane.purchyflow.data.model.PurchyToken
import com.sugarcane.purchyflow.data.model.TokenStatus
import com.sugarcane.purchyflow.parser.ScannedReceiptData
import com.sugarcane.purchyflow.ui.theme.DispatchedTeal
import com.sugarcane.purchyflow.ui.theme.ModernTonalEmerald
import com.sugarcane.purchyflow.ui.theme.ModernTonalMint
import com.sugarcane.purchyflow.ui.theme.TextPrimary
import com.sugarcane.purchyflow.ui.theme.TextSecondary
import com.sugarcane.purchyflow.ui.viewmodel.PurchyViewModel
import com.sugarcane.purchyflow.util.DateUtil
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Streamlined Manual Entry bottom sheet with:
 * - Auto-complete Grower Name search against existing records
 * - Mill Receipt / Local / Cane Token segmented selector
 * - Mill Receipt / Purchy No. and Net Weight (with Qtl unit badge)
 * - Floating inline mini-calendar popover anchored directly above the Date field (zero vertical expansion)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualAddDialog(
    viewModel: PurchyViewModel,
    targetTab: Int = 0,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val knownGrowers by viewModel.knownGrowers.collectAsState()

    var growerName by remember { mutableStateOf("") }
    var growerFieldFocused by remember { mutableStateOf(false) }
    var showGrowerSuggestions by remember { mutableStateOf(true) }

    var growerCode by remember { mutableStateOf("") }
    var receiptNo by remember { mutableStateOf("") }
    var netWeight by remember { mutableStateOf("") }

    var selectedDateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var showCalendarPopover by remember { mutableStateOf(false) }

    // Record type: 0 = Mill Receipt (Dispatched), 1 = Cane Token, 2 = Local Jaggery
    var recordType by remember { mutableIntStateOf(if (targetTab == 1) 0 else 1) }

    val storageDateFmt = remember { SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH) }
    val displayDateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH) }
    val dateStr = remember(selectedDateMillis) { storageDateFmt.format(Date(selectedDateMillis)) }
    val displayDateStr = remember(selectedDateMillis) { displayDateFmt.format(Date(selectedDateMillis)) }

    val matchingGrowers = remember(growerName, knownGrowers) {
        val q = growerName.trim().uppercase(Locale.ROOT)
        if (q.isEmpty()) {
            knownGrowers.take(6)
        } else {
            knownGrowers.filter {
                it.growerName.uppercase(Locale.ROOT).contains(q) ||
                    it.growerCode.uppercase(Locale.ROOT).contains(q)
            }.take(5)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Color.White,
        scrimColor = Color.Black.copy(alpha = 0.45f),
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 22.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Manual Entry",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = "Add verified token or weighment record",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF1F5F9))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Segmented Record Type Selector (Mill Receipt | Local | Cane Token)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF1F5F9))
                    .padding(4.dp)
            ) {
                SegmentTab(
                    label = "Mill Receipt",
                    selected = recordType == 0,
                    activeColor = ModernTonalEmerald,
                    onClick = { recordType = 0 },
                    modifier = Modifier.weight(1f)
                )
                SegmentTab(
                    label = "Local",
                    selected = recordType == 2,
                    activeColor = Color(0xFFB45309),
                    onClick = { recordType = 2 },
                    modifier = Modifier.weight(1f)
                )
                SegmentTab(
                    label = "Cane Token",
                    selected = recordType == 1,
                    activeColor = ModernTonalEmerald,
                    onClick = { recordType = 1 },
                    modifier = Modifier.weight(1f)
                )
            }

            // 1. Grower Name with Database-Backed Auto-Complete Suggestions
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = growerName,
                    onValueChange = {
                        growerName = it.uppercase(Locale.ROOT)
                        showGrowerSuggestions = true
                    },
                    label = { Text("Grower Name *", fontSize = 13.sp) },
                    placeholder = { Text("Search or type grower name", fontSize = 12.5.sp, color = Color(0xFF94A3B8)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = ModernTonalEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ModernTonalEmerald,
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { state ->
                            growerFieldFocused = state.isFocused
                            if (state.isFocused) {
                                showGrowerSuggestions = true
                            }
                        }
                )

                // Quick-select recent grower chips when field is empty, or filtered dropdown list when typing
                AnimatedVisibility(
                    visible = showGrowerSuggestions && matchingGrowers.isNotEmpty() &&
                        (growerFieldFocused || growerName.isBlank())
                ) {
                    if (growerName.isBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            matchingGrowers.forEach { suggestion ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = ModernTonalMint,
                                    border = BorderStroke(1.dp, ModernTonalEmerald.copy(alpha = 0.35f)),
                                    modifier = Modifier.clickable {
                                        growerName = suggestion.growerName.trim().uppercase(Locale.ROOT)
                                        if (suggestion.growerCode.isNotBlank()) {
                                            growerCode = suggestion.growerCode.trim().uppercase(Locale.ROOT)
                                        }
                                        showGrowerSuggestions = false
                                    }
                                ) {
                                    Text(
                                        text = if (suggestion.growerCode.isNotBlank()) {
                                            "${suggestion.growerName.trim()} (${suggestion.growerCode.trim()})"
                                        } else {
                                            suggestion.growerName.trim()
                                        },
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ModernTonalEmerald,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            Column {
                                matchingGrowers.take(3).forEachIndexed { index, suggestion ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                growerName = suggestion.growerName.trim().uppercase(Locale.ROOT)
                                                if (suggestion.growerCode.isNotBlank()) {
                                                    growerCode = suggestion.growerCode.trim().uppercase(Locale.ROOT)
                                                }
                                                showGrowerSuggestions = false
                                            }
                                            .padding(horizontal = 14.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = suggestion.growerName.trim(),
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (suggestion.growerCode.isNotBlank()) {
                                                Text(
                                                    text = "Code: ${suggestion.growerCode.trim()} • Existing",
                                                    fontSize = 11.sp,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = ModernTonalEmerald,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (index < matchingGrowers.take(3).lastIndex) {
                                        HorizontalDivider(color = Color(0xFFF1F5F9))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Grower Code
            OutlinedTextField(
                value = growerCode,
                onValueChange = { growerCode = it.uppercase(Locale.ROOT) },
                label = {
                    Text(
                        if (recordType == 2) "Grower Code (Optional)" else "Grower Code (Village/Grower) *",
                        fontSize = 13.sp
                    )
                },
                placeholder = { Text("e.g. 5501/34", fontSize = 12.5.sp, color = Color(0xFF94A3B8)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Numbers,
                        contentDescription = null,
                        tint = ModernTonalEmerald,
                        modifier = Modifier.size(19.dp)
                    )
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ModernTonalEmerald,
                    unfocusedBorderColor = Color(0xFFCBD5E1)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // 3. Receipt / Purchy Number
            OutlinedTextField(
                value = receiptNo,
                onValueChange = { receiptNo = it.uppercase(Locale.ROOT) },
                label = {
                    Text(
                        if (recordType == 2) "Handwritten Slip No. *" else "Mill Receipt No. / Purchy No. *",
                        fontSize = 13.sp
                    )
                },
                placeholder = {
                    Text(
                        if (recordType == 2) "e.g. 1, 42, A-12" else "Enter Purchy or Receipt Number",
                        fontSize = 12.5.sp,
                        color = Color(0xFF94A3B8)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = null,
                        tint = ModernTonalEmerald,
                        modifier = Modifier.size(19.dp)
                    )
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                keyboardOptions = if (recordType == 2) {
                    KeyboardOptions(capitalization = KeyboardCapitalization.Characters, keyboardType = KeyboardType.Text)
                } else {
                    KeyboardOptions(keyboardType = KeyboardType.Number)
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ModernTonalEmerald,
                    unfocusedBorderColor = Color(0xFFCBD5E1)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // 4. Net Weight with Qtl Unit Badge
            OutlinedTextField(
                value = netWeight,
                onValueChange = {
                    netWeight = it
                    if (it.isNotBlank() && recordType == 1) {
                        recordType = 0
                    }
                },
                label = { Text("Net Weight", fontSize = 13.sp) },
                placeholder = { Text("Enter Weight", fontSize = 12.5.sp, color = Color(0xFF94A3B8)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Scale,
                        contentDescription = null,
                        tint = DispatchedTeal,
                        modifier = Modifier.size(19.dp)
                    )
                },
                trailingIcon = {
                    Box(
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ModernTonalMint)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Qtl",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ModernTonalEmerald
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DispatchedTeal,
                    unfocusedBorderColor = Color(0xFFCBD5E1)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // 5. Date Field with Floating Inline Mini-Calendar Popover (ZERO vertical expansion)
            Box(modifier = Modifier.fillMaxWidth()) {
                val borderColor = if (showCalendarPopover) ModernTonalEmerald else Color(0xFFCBD5E1)
                val borderWidth = if (showCalendarPopover) 1.8.dp else 1.dp

                Column {
                    Text(
                        text = "Date",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (showCalendarPopover) ModernTonalEmerald else TextSecondary,
                        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(borderWidth, borderColor, RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .clickable { showCalendarPopover = !showCalendarPopover }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Select Date",
                            tint = ModernTonalEmerald,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = displayDateStr,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (showCalendarPopover) "Close" else "Change",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ModernTonalEmerald
                        )
                    }
                }

                if (showCalendarPopover) {
                    val popoverYOffset = with(LocalDensity.current) { (-286).dp.roundToPx() }
                    Popup(
                        alignment = Alignment.TopEnd,
                        offset = IntOffset(0, popoverYOffset),
                        onDismissRequest = { showCalendarPopover = false },
                        properties = PopupProperties(focusable = true)
                    ) {
                        MiniCalendarPopover(
                            selectedDateMillis = selectedDateMillis,
                            onSelectDate = { millis ->
                                selectedDateMillis = millis
                                showCalendarPopover = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Primary Save Entry Button
            Button(
                onClick = {
                    val cleanName = growerName.trim().uppercase(Locale.ROOT).replace(Regex("/+"), " / ").trimEnd('/', ' ')
                    val cleanReceipt = receiptNo.uppercase(Locale.ROOT)
                        .replace(Regex("^(?:#?MILL[-\\s]*|#)", RegexOption.IGNORE_CASE), "")
                        .trim()

                    if (cleanName.isBlank()) {
                        Toast.makeText(context, "Please enter Grower Name", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (cleanReceipt.isBlank()) {
                        Toast.makeText(context, "Please enter Receipt / Purchy Number", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val dateEpoch = DateUtil.parseDate(dateStr)?.time ?: selectedDateMillis
                    val weightVal = netWeight.trim().toDoubleOrNull()

                    if (recordType == 0 || recordType == 2) {
                        val isJaggery = recordType == 2
                        val scanned = ScannedReceiptData(
                            millPurchyNo = cleanReceipt,
                            societyPurchyNo = "",
                            growerName = cleanName,
                            growerCode = growerCode.trim(),
                            netWeight = weightVal ?: 0.0,
                            dateStr = dateStr,
                            dateEpochMs = dateEpoch,
                            millOrSociety = if (isJaggery) "LOCAL JAGGERY" else "Mill Weighment",
                            rawOcrText = "Manual Entry: $cleanName, Code:${growerCode.trim()}, Receipt:$cleanReceipt, Wt:$weightVal${if (isJaggery) ", LOCAL JAGGERY" else ""}",
                            isLocalJaggery = isJaggery
                        )
                        viewModel.saveScannedReceipt(scanned, context)
                    } else {
                        val effectiveWeight = weightVal ?: 0.0
                        val newToken = PurchyToken(
                            purchyNo = cleanReceipt,
                            growerName = cleanName,
                            growerCode = growerCode.trim(),
                            ugc = "",
                            caneType = "",
                            fc = "",
                            allottedWeight = if (effectiveWeight > 0.0) "${effectiveWeight.toInt()}ql" else "",
                            allottedWeightNumber = effectiveWeight,
                            issueDateStr = dateStr,
                            issueDateEpochMs = dateEpoch,
                            validUntilStr = dateStr,
                            validUntilEpochMs = dateEpoch + (72 * 3600 * 1000L),
                            society = "",
                            centre = "",
                            status = TokenStatus.ACTIVE,
                            rawTokenMessage = "Manual Entry: $cleanName, Purchy:$cleanReceipt"
                        )
                        viewModel.saveManualToken(newToken, context)
                    }

                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = ModernTonalEmerald),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Save Entry",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun SegmentTab(
    label: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) activeColor else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else Color(0xFF64748B),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MiniCalendarPopover(
    selectedDateMillis: Long,
    onSelectDate: (Long) -> Unit
) {
    val selectedCal = remember(selectedDateMillis) {
        Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
    }
    var displayedYear by remember { mutableIntStateOf(selectedCal.get(Calendar.YEAR)) }
    var displayedMonth by remember { mutableIntStateOf(selectedCal.get(Calendar.MONTH)) }

    val monthTitle = remember(displayedYear, displayedMonth) {
        val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(c.time)
    }

    val (firstDayOffset, daysInMonth) = remember(displayedYear, displayedMonth) {
        val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val offset = c.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY // 0..6
        val maxDays = c.getActualMaximum(Calendar.DAY_OF_MONTH)
        Pair(offset, maxDays)
    }

    val weekDays = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
    val totalCells = firstDayOffset + daysInMonth
    val rowCount = (totalCells + 6) / 7

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
            .width(268.dp)
            .shadow(16.dp, RoundedCornerShape(16.dp), spotColor = Color(0x330F172A))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Month Header (< December 2026 >)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (displayedMonth == Calendar.JANUARY) {
                            displayedMonth = Calendar.DECEMBER
                            displayedYear--
                        } else {
                            displayedMonth--
                        }
                    },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "Previous month",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = monthTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                IconButton(
                    onClick = {
                        if (displayedMonth == Calendar.DECEMBER) {
                            displayedMonth = Calendar.JANUARY
                            displayedYear++
                        } else {
                            displayedMonth++
                        }
                    },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Next month",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Weekday Headers
            Row(modifier = Modifier.fillMaxWidth()) {
                weekDays.forEach { day ->
                    Text(
                        text = day,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Compact Date Grid
            for (row in 0 until rowCount) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = row * 7 + col
                        val dayNum = cellIndex - firstDayOffset + 1
                        if (dayNum in 1..daysInMonth) {
                            val isSelected = selectedCal.get(Calendar.YEAR) == displayedYear &&
                                selectedCal.get(Calendar.MONTH) == displayedMonth &&
                                selectedCal.get(Calendar.DAY_OF_MONTH) == dayNum

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) ModernTonalEmerald else Color.Transparent)
                                    .clickable {
                                        val picked = Calendar.getInstance().apply {
                                            set(Calendar.YEAR, displayedYear)
                                            set(Calendar.MONTH, displayedMonth)
                                            set(Calendar.DAY_OF_MONTH, dayNum)
                                            set(Calendar.HOUR_OF_DAY, 12)
                                            set(Calendar.MINUTE, 0)
                                            set(Calendar.SECOND, 0)
                                            set(Calendar.MILLISECOND, 0)
                                        }
                                        onSelectDate(picked.timeInMillis)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayNum.toString(),
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else TextPrimary
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f).height(32.dp))
                        }
                    }
                }
            }
        }
    }
}
