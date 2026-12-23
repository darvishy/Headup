package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Automaker brand associated with each vehicle model, rendered as a crisp
 * emblem badge in the top-left corner of the dashboard car widget.
 */
enum class CarBrand(
    val shortCode: String,
    val labelFa: String
) {
    PEUGEOT(shortCode = "PEUGEOT", labelFa = "پژو"),
    IKCO(shortCode = "IKCO", labelFa = "ایران‌خودرو"),
    SAIPA(shortCode = "SAIPA", labelFa = "سایپا"),
    RENAULT(shortCode = "RENAULT", labelFa = "رنو"),
    CITROEN(shortCode = "CITROËN", labelFa = "سیتروئن")
}

/**
 * Selectable body paint finish applied live to all 15 cars in both the
 * dashboard speedometer widget and Settings preview thumbnails.
 */
enum class VehicleColor(
    val labelFa: String,
    val swatchHex: Long,
    val borderHex: Long
) {
    SILVER(
        labelFa = "نقره‌ای",
        swatchHex = 0xFFB8C2CC,
        borderHex = 0xFFDDE5EE
    ),
    BLACK(
        labelFa = "مشکی",
        swatchHex = 0xFF14181F,
        borderHex = 0xFF5D6A7B
    ),
    WHITE(
        labelFa = "سفید",
        swatchHex = 0xFFF4F7FA,
        borderHex = 0xFFFFFFFF
    );

    companion object {
        fun fromName(name: String?): VehicleColor =
            entries.firstOrNull { it.name == name } ?: SILVER
    }
}

/**
 * Supported real-world Iranian-market car models selectable in Settings
 * and rendered inside the dashboard speedometer widget. All 15 drawables
 * are normalized to the exact Peugeot 405 Mi16 silhouette placement & baseline.
 */
enum class VehicleModel(
    val shortNameFa: String,
    val displayNameFa: String,
    val manufacturerFa: String,
    val brand: CarBrand,
    @param:DrawableRes val lightsOnDrawableRes: Int,
    @param:DrawableRes val lightsOffDrawableRes: Int? = null,
    val mirrorHorizontally: Boolean = false
) {
    PEUGEOT_405(
        shortNameFa = "پژو ۴۰۵",
        displayNameFa = "پژو ۴۰۵ Mi16",
        manufacturerFa = "ایران‌خودرو / پژو",
        brand = CarBrand.PEUGEOT,
        lightsOnDrawableRes = R.drawable.img_peugeot_405_mi16_1797840787223,
        lightsOffDrawableRes = R.drawable.peugeot_405_lights_off_1797848588728
    ),
    PEUGEOT_207(
        shortNameFa = "پژو ۲۰۷",
        displayNameFa = "پژو ۲۰۷i",
        manufacturerFa = "ایران‌خودرو / پژو",
        brand = CarBrand.PEUGEOT,
        lightsOnDrawableRes = R.drawable.car_peugeot_207_1797887246709
    ),
    PEUGEOT_206(
        shortNameFa = "پژو ۲۰۶",
        displayNameFa = "پژو ۲۰۶",
        manufacturerFa = "ایران‌خودرو / پژو",
        brand = CarBrand.PEUGEOT,
        lightsOnDrawableRes = R.drawable.car_peugeot_206_1797887247717,
        mirrorHorizontally = false // Normalized right-facing in drawable
    ),
    PEUGEOT_PARS(
        shortNameFa = "پژو پارس",
        displayNameFa = "پژو پارس ELX",
        manufacturerFa = "ایران‌خودرو / پژو",
        brand = CarBrand.PEUGEOT,
        lightsOnDrawableRes = R.drawable.car_peugeot_pars_1797887248135
    ),
    SAMAND(
        shortNameFa = "سمند",
        displayNameFa = "سمند LX",
        manufacturerFa = "ایران‌خودرو",
        brand = CarBrand.IKCO,
        lightsOnDrawableRes = R.drawable.car_samand_1797887248252
    ),
    DENA(
        shortNameFa = "دنا",
        displayNameFa = "دنا پلاس",
        manufacturerFa = "ایران‌خودرو",
        brand = CarBrand.IKCO,
        lightsOnDrawableRes = R.drawable.car_dena_r_1797887285824
    ),
    TARA(
        shortNameFa = "تارا",
        displayNameFa = "تارا",
        manufacturerFa = "ایران‌خودرو",
        brand = CarBrand.IKCO,
        lightsOnDrawableRes = R.drawable.car_tara_1797887266698
    ),
    REERA(
        shortNameFa = "ریرا",
        displayNameFa = "ریرا",
        manufacturerFa = "ایران‌خودرو",
        brand = CarBrand.IKCO,
        lightsOnDrawableRes = R.drawable.car_reera_1797887267639
    ),
    PRIDE(
        shortNameFa = "پراید",
        displayNameFa = "پراید ۱۳۱",
        manufacturerFa = "سایپا",
        brand = CarBrand.SAIPA,
        lightsOnDrawableRes = R.drawable.car_pride_1797887266073
    ),
    TIBA_2(
        shortNameFa = "تیبا ۲",
        displayNameFa = "تیبا ۲",
        manufacturerFa = "سایپا",
        brand = CarBrand.SAIPA,
        lightsOnDrawableRes = R.drawable.car_tiba_2_1797887266698
    ),
    QUICK(
        shortNameFa = "کوئیک",
        displayNameFa = "کوئیک R",
        manufacturerFa = "سایپا",
        brand = CarBrand.SAIPA,
        lightsOnDrawableRes = R.drawable.car_quick_1797887266983
    ),
    ATLAS(
        shortNameFa = "اطلس",
        displayNameFa = "اطلس",
        manufacturerFa = "سایپا",
        brand = CarBrand.SAIPA,
        lightsOnDrawableRes = R.drawable.car_atlas_1797887282087
    ),
    SHAHIN(
        shortNameFa = "شاهین",
        displayNameFa = "شاهین",
        manufacturerFa = "سایپا",
        brand = CarBrand.SAIPA,
        lightsOnDrawableRes = R.drawable.car_shahin_v2_1797887300965
    ),
    TONDAR_90(
        shortNameFa = "تندر ۹۰",
        displayNameFa = "تندر ۹۰ (L90)",
        manufacturerFa = "رنو / پارس‌خودرو",
        brand = CarBrand.RENAULT,
        lightsOnDrawableRes = R.drawable.car_tondar_90_1797887282341
    ),
    XANTIA(
        shortNameFa = "زانتیا",
        displayNameFa = "سیتروئن زانتیا",
        manufacturerFa = "سیتروئن / سایپا",
        brand = CarBrand.CITROEN,
        lightsOnDrawableRes = R.drawable.car_xantia_1797887284049
    );

    companion object {
        fun fromName(name: String?): VehicleModel =
            entries.firstOrNull { it.name == name } ?: PEUGEOT_405
    }
}
