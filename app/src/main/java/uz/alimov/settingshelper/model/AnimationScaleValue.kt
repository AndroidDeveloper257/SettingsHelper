package uz.alimov.settingshelper.model

enum class AnimationScaleValue(val floatValue: Float, val label: String) {
    OFF(0.0f, "Off"),
    POINT_FIVE(0.5f, "0.5x"),
    ONE(1.0f, "1.0x"),
    ONE_POINT_FIVE(1.5f, "1.5x"),
    TWO(2.0f, "2.0x"),
    FIVE(5.0f, "5.0x"),
    TEN(10.0f, "10.0x");

    companion object {
        fun fromFloat(valFloat: Float): AnimationScaleValue {
            return entries.minByOrNull { kotlin.math.abs(it.floatValue - valFloat) } ?: ONE
        }
    }
}
