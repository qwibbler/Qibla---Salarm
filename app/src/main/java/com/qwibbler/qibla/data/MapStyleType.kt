package com.qwibbler.qibla.data

import com.qwibbler.qibla.R

enum class MapStyleType(val labelResId: Int) {
    STANDARD(R.string.map_style_standard),
    DARK(R.string.map_style_dark),
    SATELLITE(R.string.map_style_satellite),
    TOPOGRAPHIC(R.string.map_style_topographic),
    HYBRID(R.string.map_style_hybrid),
}
