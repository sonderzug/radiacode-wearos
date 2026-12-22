package com.ngxyzaudax.radiacode.tile

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.LayoutElementBuilders.Box
import androidx.wear.protolayout.LayoutElementBuilders.Column
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.ResourceBuilders.AndroidImageResourceByResId
import androidx.wear.protolayout.ResourceBuilders.ImageResource
import androidx.wear.protolayout.ResourceBuilders.Resources
import androidx.wear.protolayout.material3.ButtonColors
import androidx.wear.protolayout.material3.CardColors
import androidx.wear.protolayout.material3.DataCardStyle.Companion.defaultCompactDataCardStyle
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.material3.Typography.BODY_EXTRA_SMALL
import androidx.wear.protolayout.material3.Typography.NUMERAL_EXTRA_SMALL
import androidx.wear.protolayout.material3.buttonGroup
import androidx.wear.protolayout.material3.button
import androidx.wear.protolayout.material3.icon
import androidx.wear.protolayout.material3.text
import androidx.wear.protolayout.material3.textDataCard
import androidx.wear.protolayout.types.argb
import androidx.wear.protolayout.types.layoutString
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import com.ngxyzaudax.radiacode.R
import com.ngxyzaudax.radiacode.complication.ComplicationReading
import com.ngxyzaudax.radiacode.data.LiveReading
import com.ngxyzaudax.radiacode.format.MetricSummary
import com.ngxyzaudax.radiacode.format.batterySummary
import com.ngxyzaudax.radiacode.format.countRateSummary
import com.ngxyzaudax.radiacode.format.doseRateSummary
import com.ngxyzaudax.radiacode.format.temperatureSummary
import com.ngxyzaudax.radiacode.presentation.theme.MetricPalette

private const val CARD_ELEVATED_ARGB: Int = 0xFF0D0F13.toInt()
private const val GRID_GAP_DP: Float = 4f
private const val GRID_RATIO: Float = 0.82f
private const val FIND_BUTTON_HEIGHT_DP: Float = 48f
internal const val FIND_DEVICE_ICON_RESOURCE_ID: String = "find_device_icon"

private data class StatusCell(val value: String, val label: String, val color: Color)

internal fun buildStatusTile(
    requestParams: RequestBuilders.TileRequest,
    context: Context,
): TileBuilders.Tile {
    val reading = ComplicationReading.load(context)
    return buildTile(context, requestParams) {
        val side = screenDiameterDp(GRID_RATIO)
        val grid = Box.Builder()
            .setWidth(dp(side))
            .setHeight(dp(side))
            .addContent(statusGrid(reading))
            .build()
        fullScreenLayout(onClick = openAppClickable(context), content = grid)
    }
}

private fun MaterialScope.statusGrid(reading: LiveReading): LayoutElement =
    Column.Builder()
        .setWidth(expand())
        .setHeight(expand())
        .addContent(
            buttonGroup(height = expand(), spacing = GRID_GAP_DP) {
                buttonGroupItem { statusCard(doseRateSummary(reading).toCell()) }
                buttonGroupItem { statusCard(countRateSummary(reading).toCell()) }
            },
        )
        .addContent(verticalGap(GRID_GAP_DP))
        .addContent(
            buttonGroup(height = expand(), spacing = GRID_GAP_DP) {
                buttonGroupItem { statusCard(batterySummary(reading).toCell()) }
                buttonGroupItem { statusCard(temperatureSummary(reading).toCell()) }
            },
        )
        .addContent(verticalGap(GRID_GAP_DP))
        .addContent(
            buttonGroup(height = dp(FIND_BUTTON_HEIGHT_DP), spacing = GRID_GAP_DP) {
                buttonGroupItem {
                    button(
                        onClick = reloadClickable(TILE_CLICK_FIND_DEVICE),
                        width = expand(),
                        height = expand(),
                        colors = ButtonColors(
                            containerColor = MetricPalette.safe.dim(0.18f),
                            labelColor = MetricPalette.safe.layoutColor(),
                        ),
                        horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
                        iconContent = {
                            icon(protoLayoutResourceId = FIND_DEVICE_ICON_RESOURCE_ID)
                        },
                        labelContent = { text("Find".layoutString) },
                    )
                }
            },
        )
        .build()

internal fun statusTileResources(): Resources =
    Resources.Builder()
        .setVersion(TILE_RESOURCES_VERSION)
        .addIdToImageMapping(FIND_DEVICE_ICON_RESOURCE_ID, androidDrawableResource(R.drawable.ic_find_device))
        .build()

private fun androidDrawableResource(resourceId: Int): ImageResource =
    ImageResource.Builder()
        .setAndroidResourceByResId(
            AndroidImageResourceByResId.Builder()
                .setResourceId(resourceId)
                .build(),
        )
        .build()

private fun MaterialScope.statusCard(cell: StatusCell): LayoutElement =
    textDataCard(
        onClick = reloadClickable(TILE_CLICK_OPEN_APP),
        width = expand(),
        height = expand(),
        style = defaultCompactDataCardStyle(),
        colors = CardColors(
            backgroundColor = CARD_ELEVATED_ARGB.argb,
            titleColor = cell.color.layoutColor(),
            contentColor = MetricPalette.muted.layoutColor(),
        ),
        title = { text(cell.value.layoutString, typography = NUMERAL_EXTRA_SMALL) },
        content = { text(cell.label.layoutString, typography = BODY_EXTRA_SMALL) },
    )

private fun MetricSummary.toCell(): StatusCell = StatusCell(value, label, color)
