package com.example.presentation.ui.components

import androidx.compose.ui.graphics.Color
import com.example.domain.model.PointType
import com.example.presentation.R
import com.example.presentation.ui.theme.MapColors

/** Значок, подпись и цвет типа точки. Общие для карточки и карты. */
internal fun PointType.iconRes(): Int =
    when (this) {
        PointType.TOILET -> R.drawable.ic_point_toilet
        PointType.BENCH -> R.drawable.ic_point_bench
        PointType.TRASH_BIN -> R.drawable.ic_point_trash_bin
        PointType.DRINKING_WATER -> R.drawable.ic_point_drinking_water
        PointType.CHANGING_TABLE -> R.drawable.ic_point_changing_table
        PointType.RAMP -> R.drawable.ic_point_ramp
    }

internal fun PointType.labelRes(): Int =
    when (this) {
        PointType.TOILET -> R.string.type_toilet
        PointType.BENCH -> R.string.type_bench
        PointType.TRASH_BIN -> R.string.type_trash_bin
        PointType.DRINKING_WATER -> R.string.type_drinking_water
        PointType.CHANGING_TABLE -> R.string.type_changing_table
        PointType.RAMP -> R.string.type_ramp
    }

internal fun PointType.color(dark: Boolean): Color =
    when (this) {
        PointType.TOILET -> if (dark) MapColors.ToiletDark else MapColors.ToiletLight
        PointType.BENCH -> if (dark) MapColors.BenchDark else MapColors.BenchLight
        PointType.TRASH_BIN -> if (dark) MapColors.TrashDark else MapColors.TrashLight
        PointType.DRINKING_WATER -> if (dark) MapColors.WaterDark else MapColors.WaterLight
        PointType.CHANGING_TABLE -> if (dark) MapColors.ChangingTableDark else MapColors.ChangingTableLight
        PointType.RAMP -> if (dark) MapColors.RampDark else MapColors.RampLight
    }
