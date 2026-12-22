package com.ngxyzaudax.radiacode.complication

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.MonochromaticImageComplicationData
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import com.ngxyzaudax.radiacode.format.formatAccumulatedDose
import com.ngxyzaudax.radiacode.format.formatCountRate
import com.ngxyzaudax.radiacode.format.formatDoseRate
import com.ngxyzaudax.radiacode.format.formatPercent
import com.ngxyzaudax.radiacode.presentation.theme.accumulatedDoseScale
import com.ngxyzaudax.radiacode.presentation.theme.ascendingZones
import com.ngxyzaudax.radiacode.presentation.theme.batteryScale
import com.ngxyzaudax.radiacode.presentation.theme.countRateScale
import com.ngxyzaudax.radiacode.presentation.theme.descendingZones
import com.ngxyzaudax.radiacode.presentation.theme.doseRateScale
import com.ngxyzaudax.radiacode.R
import com.ngxyzaudax.radiacode.service.MonitoringService

class DoseRateComplicationService : BaseRangedComplicationService() {
    override suspend fun buildComplication(request: ComplicationRequest): ComplicationData {
        val reading = reading()
        val scale = doseRateScale(reading.alarmLimits)
        val text = formatDoseRate(reading.doseRate, reading.connected)
        return buildMetricComplication(
            request.complicationType,
            MetricComplicationSpec(
                title = "Dose",
                text = text,
                longText = "$text ${reading.doseLabel}",
                unit = reading.doseLabel,
                value = if (reading.connected) reading.doseRate else 0f,
                scale = scale,
                zones = ascendingZones(scale),
                history = reading.doseRateHistory,
            ),
        )
    }
}

class CountRateComplicationService : BaseRangedComplicationService() {
    override suspend fun buildComplication(request: ComplicationRequest): ComplicationData {
        val reading = reading()
        val scale = countRateScale(reading.alarmLimits)
        val text = formatCountRate(reading.countRate, reading.connected)
        return buildMetricComplication(
            request.complicationType,
            MetricComplicationSpec(
                title = "Count",
                text = text,
                longText = "$text ${reading.countLabel}",
                unit = reading.countLabel,
                value = if (reading.connected) reading.countRate else 0f,
                scale = scale,
                zones = ascendingZones(scale),
                history = reading.countRateHistory,
            ),
        )
    }
}

class AccumulatedDoseComplicationService : BaseRangedComplicationService() {
    override suspend fun buildComplication(request: ComplicationRequest): ComplicationData {
        val reading = reading()
        val scale = accumulatedDoseScale(reading.alarmLimits)
        val text = formatAccumulatedDose(reading.accumulatedDose)
        return buildMetricComplication(
            request.complicationType,
            MetricComplicationSpec(
                title = "Accum",
                text = text,
                longText = "$text ${reading.doseLabel.removeSuffix("/h")}",
                unit = reading.doseLabel.removeSuffix("/h"),
                value = reading.accumulatedDose,
                scale = scale,
                zones = ascendingZones(scale),
            ),
        )
    }
}

class BatteryComplicationService : BaseRangedComplicationService() {
    override suspend fun buildComplication(request: ComplicationRequest): ComplicationData {
        val reading = reading()
        val scale = batteryScale()
        val text = formatPercent(reading.batteryPercent)
        return buildMetricComplication(
            request.complicationType,
            MetricComplicationSpec(
                title = "Battery",
                text = text,
                longText = "Device battery $text",
                unit = "BAT",
                value = reading.batteryPercent ?: 0f,
                scale = scale,
                zones = descendingZones(scale),
            ),
        )
    }
}

class FindDeviceComplicationService : BaseRangedComplicationService() {
    override suspend fun buildComplication(request: ComplicationRequest): ComplicationData =
        findDeviceComplication(this, findDeviceTapAction())

    override fun getPreviewData(type: ComplicationType): ComplicationData? =
        if (type == ComplicationType.MONOCHROMATIC_IMAGE) {
            findDeviceComplication(this, tapAction = null)
        } else {
            null
        }

    private fun findDeviceTapAction(): PendingIntent =
        PendingIntent.getForegroundService(
            this,
            FIND_DEVICE_PENDING_INTENT_REQUEST_CODE,
            Intent(this, MonitoringService::class.java)
                .setAction(MonitoringService.ACTION_FIND_DEVICE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private companion object {
        const val FIND_DEVICE_PENDING_INTENT_REQUEST_CODE: Int = 1101
    }
}

private fun findDeviceComplication(
    context: Context,
    tapAction: PendingIntent?,
): MonochromaticImageComplicationData {
    val image = MonochromaticImage.Builder(
        Icon.createWithResource(context, R.drawable.ic_find_device),
    ).build()
    val builder = MonochromaticImageComplicationData.Builder(
        image,
        PlainComplicationText.Builder(context.getString(R.string.complication_find_device_label)).build(),
    )
    tapAction?.let(builder::setTapAction)
    return builder.build()
}
