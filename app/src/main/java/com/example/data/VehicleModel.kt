package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Supported real-world Iranian-market car models selectable in Settings
 * and rendered inside the dashboard speedometer widget.
 */
enum class VehicleModel(
    val shortNameFa: String,
    val displayNameFa: String,
    val manufacturerFa: String,
    @param:DrawableRes val lightsOnDrawableRes: Int,
    @param:DrawableRes val lightsOffDrawableRes: Int? = null,
    val mirrorHorizontally: Boolean = false
) {
    PEUGEOT_405(
        shortNameFa = "پژو ۴۰۵",
        displayNameFa = "پژو ۴۰۵ Mi16",
        manufacturerFa = "ایران‌خودرو",
        lightsOnDrawableRes = R.drawable.img_peugeot_405_mi16_1797840787223,
        lightsOffDrawableRes = R.drawable.peugeot_405_lights_off_1797848588728
    ),
    PEUGEOT_207(
        shortNameFa = "پژو ۲۰۷",
        displayNameFa = "پژو ۲۰۷i",
        manufacturerFa = "ایران‌خودرو",
        lightsOnDrawableRes = R.drawable.car_peugeot_207_1797887246709
    ),
    PEUGEOT_206(
        shortNameFa = "پژو ۲۰۶",
        displayNameFa = "پژو ۲۰۶",
        manufacturerFa = "ایران‌خودرو",
        lightsOnDrawableRes = R.drawable.car_peugeot_206_1797887247717,
        mirrorHorizontally = true
    ),
    PEUGEOT_PARS(
        shortNameFa = "پژو پارس",
        displayNameFa = "پژو پارس ELX",
        manufacturerFa = "ایران‌خودرو",
        lightsOnDrawableRes = R.drawable.car_peugeot_pars_1797887248135
    ),
    SAMAND(
        shortNameFa = "سمند",
        displayNameFa = "سمند LX",
        manufacturerFa = "ایران‌خودرو",
        lightsOnDrawableRes = R.drawable.car_samand_1797887248252
    ),
    DENA(
        shortNameFa = "دنا",
        displayNameFa = "دنا پلاس",
        manufacturerFa = "ایران‌خودرو",
        lightsOnDrawableRes = R.drawable.car_dena_r_1797887285824
    ),
    TARA(
        shortNameFa = "تارا",
        displayNameFa = "تارا",
        manufacturerFa = "ایران‌خودرو",
        lightsOnDrawableRes = R.drawable.car_tara_1797887266698
    ),
    REERA(
        shortNameFa = "ریرا",
        displayNameFa = "ریرا",
        manufacturerFa = "ایران‌خودرو",
        lightsOnDrawableRes = R.drawable.car_reera_1797887267639
    ),
    PRIDE(
        shortNameFa = "پراید",
        displayNameFa = "پراید ۱۳۱",
        manufacturerFa = "سایپا",
        lightsOnDrawableRes = R.drawable.car_pride_1797887266073
    ),
    TIBA_2(
        shortNameFa = "تیبا ۲",
        displayNameFa = "تیبا ۲",
        manufacturerFa = "سایپا",
        lightsOnDrawableRes = R.drawable.car_tiba_2_1797887266698
    ),
    QUICK(
        shortNameFa = "کوئیک",
        displayNameFa = "کوئیک R",
        manufacturerFa = "سایپا",
        lightsOnDrawableRes = R.drawable.car_quick_1797887266983
    ),
    ATLAS(
        shortNameFa = "اطلس",
        displayNameFa = "اطلس",
        manufacturerFa = "سایپا",
        lightsOnDrawableRes = R.drawable.car_atlas_1797887282087
    ),
    SHAHIN(
        shortNameFa = "شاهین",
        displayNameFa = "شاهین",
        manufacturerFa = "سایپا",
        lightsOnDrawableRes = R.drawable.car_shahin_v2_1797887300965
    ),
    TONDAR_90(
        shortNameFa = "تندر ۹۰",
        displayNameFa = "تندر ۹۰ (L90)",
        manufacturerFa = "رنو / پارس‌خودرو",
        lightsOnDrawableRes = R.drawable.car_tondar_90_1797887282341
    ),
    XANTIA(
        shortNameFa = "زانتیا",
        displayNameFa = "سیتروئن زانتیا",
        manufacturerFa = "سایپا / سیتروئن",
        lightsOnDrawableRes = R.drawable.car_xantia_1797887284049
    );

    companion object {
        fun fromName(name: String?): VehicleModel =
            entries.firstOrNull { it.name == name } ?: PEUGEOT_405
    }
}
