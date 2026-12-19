package com.example.gosummit.feature.admin.ui

import android.app.DatePickerDialog
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gosummit.ui.theme.AlpineEmeraldDark
import com.example.gosummit.ui.theme.GoSummitThemeColors
import com.example.gosummit.ui.theme.JetBrainsMonoFontFamily
import com.example.gosummit.ui.theme.PlusJakartaSansFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Modern High-Contrast Input Field for Admin Dashboard Forms.
 * Eliminates overlapping text and washed-out dark mode colors.
 */
@Composable
fun AdminInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isRequired: Boolean = false,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = 1,
    readOnly: Boolean = false,
    enabled: Boolean = true,
    accentColor: Color? = null
) {
    val colors = GoSummitThemeColors.current
    val resolvedAccent = accentColor ?: colors.primary

    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                fontSize = 13.sp
            )
            if (isRequired) {
                Text(
                    text = " *",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.dangerText,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                if (placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted,
                        fontSize = 14.sp
                    )
                }
            },
            leadingIcon = leadingIcon?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            trailingIcon = trailingIcon,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            readOnly = readOnly,
            enabled = enabled,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(12.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                disabledTextColor = colors.textMuted,
                focusedContainerColor = colors.surfaceInset,
                unfocusedContainerColor = colors.surfaceInset,
                disabledContainerColor = colors.surfaceSubtle,
                cursorColor = resolvedAccent,
                focusedBorderColor = resolvedAccent,
                unfocusedBorderColor = colors.border,
                disabledBorderColor = colors.border.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Calendar Date Picker Field for Schedule Management.
 * Replaces manual typing with native interactive Android Calendar.
 */
@Composable
fun AdminDatePickerField(
    label: String,
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    isRequired: Boolean = false,
    placeholder: String = "Pilih tanggal dari kalender...",
    accentColor: Color? = null
) {
    val context = LocalContext.current
    val colors = GoSummitThemeColors.current
    val resolvedAccent = accentColor ?: colors.emeraldText

    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                fontSize = 13.sp
            )
            if (isRequired) {
                Text(
                    text = " *",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.dangerText,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceInset)
                .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                .clickable {
                    showNativeDatePicker(context, selectedDate, onDateSelected)
                }
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Pilih Kalender",
                        tint = resolvedAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    if (selectedDate.isNotBlank()) {
                        Text(
                            text = selectedDate,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            fontSize = 14.sp
                        )
                    } else {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textMuted,
                            fontSize = 14.sp
                        )
                    }
                }

                if (selectedDate.isNotBlank()) {
                    IconButton(
                        onClick = { onDateSelected("") },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Hapus Tanggal",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Standard Form Section Card with clean padding, elevated shadow, and soft border.
 */
@Composable
fun AdminCardSection(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = GoSummitThemeColors.current
    val resolvedIconTint = iconTint ?: colors.skyAccent

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(resolvedIconTint.copy(alpha = if (colors.isDark) 0.16f else 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = resolvedIconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 16.sp
                    )
                    if (subtitle != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            content()
        }
    }
}

private fun showNativeDatePicker(
    context: Context,
    currentValue: String,
    onDateSelected: (String) -> Unit
) {
    val cal = Calendar.getInstance()
    if (currentValue.isNotBlank()) {
        try {
            val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.forLanguageTag("id-ID"))
            val parsed = sdf.parse(currentValue)
            if (parsed != null) cal.time = parsed
        } catch (_: Exception) {}
    }

    val dialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val resultCal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, dayOfMonth)
            }
            val formatted = SimpleDateFormat("dd MMMM yyyy", Locale.forLanguageTag("id-ID")).format(resultCal.time)
            onDateSelected(formatted)
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    )
    dialog.show()
}

/**
 * Interactive Multi-Select Calendar View for Admin Schedule Management.
 * Styled in the Posko Editorial Atelier visual language: calm surface, crisp hairline rules,
 * transparent idle day cells, tabular JetBrains Mono numerals, and chronological selection chips.
 */
@Composable
fun AdminMultiSelectCalendarView(
    selectedDates: Set<String>,
    onDateToggled: (String) -> Unit,
    onDatesBatchAdded: (Set<String>) -> Unit,
    onClearAll: () -> Unit,
    onRemoveDate: (String) -> Unit,
    modifier: Modifier = Modifier,
    isSingleSelect: Boolean = false,
    accentColor: Color? = null
) {
    val colors = GoSummitThemeColors.current
    val solidAccent = accentColor ?: AlpineEmeraldDark
    val textAccent = accentColor ?: colors.emeraldText
    val cardSurface = if (colors.isDark) Color(0xFF121C30) else Color.White
    val hairline = if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)
    val controlSurface = if (colors.isDark) Color.White.copy(alpha = 0.05f) else Color(0xFFF1F5F9)

    var calendarMonthOffset by remember { mutableIntStateOf(0) }
    var hasAutoJumpedToSelection by remember { mutableStateOf(false) }

    val todayCalendar = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    val idLocale = remember { Locale.forLanguageTag("id-ID") }
    val monthTitleFormat = remember { SimpleDateFormat("MMMM yyyy", idLocale) }
    val dateFormat = remember { SimpleDateFormat("dd MMMM yyyy", idLocale) }

    // Auto-jump to the selected date's month once when opening Edit Mode
    LaunchedEffect(isSingleSelect, selectedDates) {
        if (isSingleSelect && !hasAutoJumpedToSelection && selectedDates.isNotEmpty()) {
            val targetStr = selectedDates.first()
            val parsed = runCatching { dateFormat.parse(targetStr) }.getOrNull()
            if (parsed != null) {
                val targetCal = Calendar.getInstance().apply { time = parsed }
                val yearDiff = targetCal.get(Calendar.YEAR) - todayCalendar.get(Calendar.YEAR)
                val monthDiff = targetCal.get(Calendar.MONTH) - todayCalendar.get(Calendar.MONTH)
                calendarMonthOffset = (yearDiff * 12) + monthDiff
                hasAutoJumpedToSelection = true
            }
        }
    }

    val displayCalendar = remember(calendarMonthOffset) {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.MONTH, calendarMonthOffset)
        cal
    }

    val tempCal = (displayCalendar.clone() as Calendar).apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Sun, 1 = Mon ...
    val daysInMonth = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val totalCells = firstDayOfWeek + daysInMonth
    val totalRows = (totalCells + 6) / 7

    val chronologicalSelectedDates = remember(selectedDates) {
        selectedDates.sortedBy { dateStr ->
            runCatching { dateFormat.parse(dateStr)?.time }.getOrNull() ?: Long.MAX_VALUE
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(cardSurface)
            .border(0.75.dp, hairline, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        // Month Header & Navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(controlSurface)
                    .border(0.75.dp, hairline, CircleShape)
                    .clickable { calendarMonthOffset-- },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Bulan Sebelumnya",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = monthTitleFormat.format(displayCalendar.time),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    letterSpacing = (-0.2).sp
                )
                if (calendarMonthOffset != 0) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Kembali ke Bulan Ini",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = textAccent,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { calendarMonthOffset = 0 }
                            .padding(horizontal = 8.dp, vertical = 1.dp)
                    )
                } else {
                    Text(
                        text = if (isSingleSelect) "Pilih 1 tanggal masuk" else "Ketuk tanggal untuk memilih",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Normal,
                        color = colors.textMuted,
                        fontSize = 11.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(controlSurface)
                    .border(0.75.dp, hairline, CircleShape)
                    .clickable { calendarMonthOffset++ },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Bulan Berikutnya",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Preset Quick Action Buttons (Only in Multi-Select Mode)
        if (!isSingleSelect) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminPresetChip(
                    label = "Weekend",
                    onClick = {
                        val weekends = mutableSetOf<String>()
                        val cal = (displayCalendar.clone() as Calendar)
                        for (d in 1..daysInMonth) {
                            cal.set(Calendar.DAY_OF_MONTH, d)
                            cal.set(Calendar.HOUR_OF_DAY, 0)
                            cal.set(Calendar.MINUTE, 0)
                            cal.set(Calendar.SECOND, 0)
                            cal.set(Calendar.MILLISECOND, 0)
                            val dow = cal.get(Calendar.DAY_OF_WEEK)
                            if ((dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) && !cal.before(todayCalendar)) {
                                weekends.add(dateFormat.format(cal.time))
                            }
                        }
                        onDatesBatchAdded(weekends)
                    }
                )

                AdminPresetChip(
                    label = "Hari Kerja",
                    onClick = {
                        val weekdays = mutableSetOf<String>()
                        val cal = (displayCalendar.clone() as Calendar)
                        for (d in 1..daysInMonth) {
                            cal.set(Calendar.DAY_OF_MONTH, d)
                            cal.set(Calendar.HOUR_OF_DAY, 0)
                            cal.set(Calendar.MINUTE, 0)
                            cal.set(Calendar.SECOND, 0)
                            cal.set(Calendar.MILLISECOND, 0)
                            val dow = cal.get(Calendar.DAY_OF_WEEK)
                            if (dow != Calendar.SATURDAY && dow != Calendar.SUNDAY && !cal.before(todayCalendar)) {
                                weekdays.add(dateFormat.format(cal.time))
                            }
                        }
                        onDatesBatchAdded(weekdays)
                    }
                )

                AdminPresetChip(
                    label = "1 Bulan Penuh",
                    onClick = {
                        val allDays = mutableSetOf<String>()
                        val cal = (displayCalendar.clone() as Calendar)
                        for (d in 1..daysInMonth) {
                            cal.set(Calendar.DAY_OF_MONTH, d)
                            cal.set(Calendar.HOUR_OF_DAY, 0)
                            cal.set(Calendar.MINUTE, 0)
                            cal.set(Calendar.SECOND, 0)
                            cal.set(Calendar.MILLISECOND, 0)
                            if (!cal.before(todayCalendar)) {
                                allDays.add(dateFormat.format(cal.time))
                            }
                        }
                        onDatesBatchAdded(allDays)
                    }
                )

                if (selectedDates.isNotEmpty()) {
                    AdminPresetChip(
                        label = "Reset (${selectedDates.size})",
                        onClick = onClearAll,
                        isDestructive = true
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(thickness = 0.75.dp, color = hairline)
        Spacer(modifier = Modifier.height(12.dp))

        // Days of Week Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            val dayNames = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
            dayNames.forEachIndexed { idx, name ->
                Text(
                    text = name,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = when (idx) {
                        0 -> colors.dangerText.copy(alpha = 0.85f)
                        6 -> textAccent.copy(alpha = 0.85f)
                        else -> colors.textMuted
                    },
                    fontSize = 11.sp,
                    modifier = Modifier.width(38.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Calendar Grid (clean transparent idle cells, crisp emerald selection)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (row in 0 until totalRows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = (row * 7) + col
                        val dayNumber = cellIndex - firstDayOfWeek + 1

                        if (dayNumber in 1..daysInMonth) {
                            val cellCal = (displayCalendar.clone() as Calendar).apply {
                                set(Calendar.DAY_OF_MONTH, dayNumber)
                                set(Calendar.HOUR_OF_DAY, 0)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            val dateStr = dateFormat.format(cellCal.time)
                            val isPast = cellCal.before(todayCalendar)
                            val isSelected = selectedDates.contains(dateStr)
                            val isToday = cellCal.get(Calendar.YEAR) == todayCalendar.get(Calendar.YEAR) &&
                                cellCal.get(Calendar.DAY_OF_YEAR) == todayCalendar.get(Calendar.DAY_OF_YEAR)
                            val isSaturday = col == 6
                            val isSunday = col == 0

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isSelected -> solidAccent
                                            isToday -> solidAccent.copy(alpha = if (colors.isDark) 0.14f else 0.10f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .then(
                                        if (isToday && !isSelected) {
                                            Modifier.border(1.25.dp, textAccent.copy(alpha = 0.7f), CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable(enabled = !isPast) {
                                        onDateToggled(dateStr)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$dayNumber",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = when {
                                        isSelected || isToday -> FontWeight.Bold
                                        else -> FontWeight.Medium
                                    },
                                    color = when {
                                        isSelected -> Color.White
                                        isPast -> colors.textMuted.copy(alpha = 0.28f)
                                        isSunday -> colors.dangerText
                                        isSaturday -> textAccent
                                        else -> colors.textPrimary
                                    },
                                    fontSize = 13.sp
                                )
                            }
                        } else {
                            Box(modifier = Modifier.size(38.dp))
                        }
                    }
                }
            }
        }

        // Summary & Chronological Selection Chips
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(thickness = 0.75.dp, color = hairline)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (selectedDates.isNotEmpty()) textAccent else colors.textMuted.copy(alpha = 0.5f))
                )
                Text(
                    text = if (isSingleSelect) {
                        if (selectedDates.isNotEmpty()) "Tanggal Aktif" else "Belum Ada Tanggal"
                    } else {
                        "${selectedDates.size} Tanggal Terpilih"
                    },
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    fontSize = 12.sp
                )
            }

            if (selectedDates.isNotEmpty() && !isSingleSelect) {
                Text(
                    text = "Hapus Semua",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.dangerText,
                    fontSize = 11.5.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onClearAll() }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        if (chronologicalSelectedDates.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                chronologicalSelectedDates.forEach { dateStr ->
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(solidAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f))
                            .border(0.75.dp, solidAccent.copy(alpha = 0.32f), CircleShape)
                            .padding(
                                start = 10.dp,
                                top = 5.dp,
                                bottom = 5.dp,
                                end = if (isSingleSelect) 10.dp else 6.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = dateStr,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            fontSize = 11.5.sp
                        )
                        if (!isSingleSelect) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(colors.textPrimary.copy(alpha = 0.08f))
                                    .clickable { onRemoveDate(dateStr) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Hapus $dateStr",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Ketuk satu atau beberapa tanggal pada kalender di atas untuk membuka kuota.",
                fontFamily = PlusJakartaSansFontFamily,
                color = colors.textMuted,
                fontSize = 11.5.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun AdminPresetChip(
    label: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    val colors = GoSummitThemeColors.current
    val bg = if (isDestructive) {
        colors.dangerBg
    } else if (colors.isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        Color(0xFFF1F5F9)
    }
    val borderColor = if (isDestructive) {
        colors.dangerBorder
    } else if (colors.isDark) {
        Color.White.copy(alpha = 0.09f)
    } else {
        Color(0xFFE2E8F0)
    }

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .border(0.75.dp, borderColor, CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            color = if (isDestructive) colors.dangerText else colors.textSecondary,
            fontSize = 11.5.sp
        )
    }
}

