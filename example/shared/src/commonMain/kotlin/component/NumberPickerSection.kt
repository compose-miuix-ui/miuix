// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.NumberPicker
import top.yukonga.miuix.kmp.basic.NumberPickerDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.roundToInt

fun LazyListScope.numberPickerSection(glassBackdrop: Backdrop?) {
    item(key = "numberPicker") {
        var demoIndex by rememberSaveable { mutableIntStateOf(0) }
        var hourValue by rememberSaveable { mutableIntStateOf(16) }
        var minuteValue by rememberSaveable { mutableIntStateOf(30) }
        var year by rememberSaveable { mutableIntStateOf(2026) }
        var month by rememberSaveable { mutableIntStateOf(1) }
        var day by rememberSaveable { mutableIntStateOf(1) }
        var enabled by rememberSaveable { mutableStateOf(true) }
        var wrapAround by rememberSaveable { mutableStateOf(true) }
        var leadingZero by rememberSaveable { mutableStateOf(true) }
        var visibleItemCount by rememberSaveable { mutableIntStateOf(5) }
        var itemHeight by rememberSaveable { mutableIntStateOf(NumberPickerDefaults.ItemHeight.value.roundToInt()) }
        val label: (Int) -> String = { if (leadingZero) it.toString().padStart(2, '0') else it.toString() }

        val weekdayDemo = demoIndex == 2
        var weekday by rememberSaveable { mutableIntStateOf(1) }
        val selectedValue = when (demoIndex) {
            0 -> "${label(hourValue)}∶${label(minuteValue)}"
            2 -> WeekdayLabels[weekday - 1]
            else -> "$year/${label(month)}/${label(day)}"
        }
        Card(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (demoIndex == 0) {
                    NumberPicker(
                        value = hourValue,
                        onValueChange = { hourValue = it },
                        range = 0..23,
                        label = label,
                        enabled = enabled,
                        wrapAround = wrapAround,
                        visibleItemCount = visibleItemCount,
                        itemHeight = itemHeight.dp,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "∶",
                        style = MiuixTheme.textStyles.title1,
                    )
                    NumberPicker(
                        value = minuteValue,
                        onValueChange = { minuteValue = it },
                        range = 0..59,
                        label = label,
                        enabled = enabled,
                        wrapAround = wrapAround,
                        visibleItemCount = visibleItemCount,
                        itemHeight = itemHeight.dp,
                        modifier = Modifier.weight(1f),
                    )
                } else if (weekdayDemo) {
                    NumberPicker(
                        value = weekday,
                        onValueChange = { weekday = it },
                        enabled = enabled,
                        range = 1..WeekdayLabels.size,
                        label = { WeekdayLabels[it - 1] },
                        visibleItemCount = visibleItemCount,
                        wrapAround = wrapAround,
                        itemHeight = itemHeight.dp,
                    )
                } else {
                    NumberPicker(
                        value = year,
                        onValueChange = {
                            year = it
                            day = day.coerceAtMost(daysInMonth(year, month))
                        },
                        modifier = Modifier.weight(1.4f),
                        enabled = enabled,
                        range = 1900..2100,
                        visibleItemCount = visibleItemCount,
                        wrapAround = wrapAround,
                        itemHeight = itemHeight.dp,
                    )
                    Text(text = "/", style = MiuixTheme.textStyles.title1)
                    NumberPicker(
                        value = month,
                        onValueChange = {
                            month = it
                            day = day.coerceAtMost(daysInMonth(year, month))
                        },
                        modifier = Modifier.weight(1f),
                        enabled = enabled,
                        range = 1..12,
                        label = label,
                        visibleItemCount = visibleItemCount,
                        wrapAround = wrapAround,
                        itemHeight = itemHeight.dp,
                    )
                    Text(text = "/", style = MiuixTheme.textStyles.title1)
                    NumberPicker(
                        value = day,
                        onValueChange = { day = it.coerceAtMost(daysInMonth(year, month)) },
                        modifier = Modifier.weight(1f),
                        enabled = enabled,
                        range = 1..daysInMonth(year, month),
                        label = label,
                        visibleItemCount = visibleItemCount,
                        wrapAround = wrapAround,
                        itemHeight = itemHeight.dp,
                    )
                }
            }
        }

        SmallTitle(text = "Value")
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp),
        ) {
            BasicComponent(
                title = "Selected",
                endActions = {
                    Text(
                        text = selectedValue,
                        textAlign = TextAlign.End,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                    )
                },
            )
        }

        SmallTitle(text = "Settings")
        val items = remember(weekdayDemo, glassBackdrop) {
            listOf(
                CardItem("demo") {
                    GlassDropdownPreference(
                        title = "Demo",
                        items = NumberPickerDemos,
                        selectedIndex = demoIndex,
                        onSelectedIndexChange = { demoIndex = it },
                        backdrop = glassBackdrop,
                    )
                },
                CardItem("enabled") {
                    SwitchPreference(title = "Enabled", checked = enabled, onCheckedChange = { enabled = it })
                },
                CardItem("wrapAround") {
                    SwitchPreference(title = "Wrap Around", checked = wrapAround, onCheckedChange = { wrapAround = it })
                },
                CardItem("leadingZero", visible = !weekdayDemo) {
                    SwitchPreference(title = "Leading Zero", checked = leadingZero, onCheckedChange = { leadingZero = it })
                },
                CardItem("visibleItems") {
                    HorizontalDivider(Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                    SliderPreference(
                        title = "Visible Items",
                        value = visibleItemCount.toFloat(),
                        valueText = visibleItemCount.toString(),
                        onValueChange = { visibleItemCount = it.roundToInt() },
                        valueRange = 3f..7f,
                        steps = 1,
                        insideMargin = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp),
                    )
                },
                CardItem("itemHeight") {
                    SliderPreference(
                        title = "Item Height",
                        value = itemHeight.toFloat(),
                        valueText = "$itemHeight dp",
                        onValueChange = { itemHeight = it.roundToInt() },
                        valueRange = 36f..56f,
                        steps = 19,
                        insideMargin = PaddingValues(16.dp),
                    )
                },
            )
        }
        GroupedCardItems(items)
    }
}

private val NumberPickerDemos = listOf("Time", "Date", "Custom")
private val WeekdayLabels = listOf("星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日")

private fun daysInMonth(year: Int, month: Int): Int = when (month) {
    2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
    4, 6, 9, 11 -> 30
    else -> 31
}
