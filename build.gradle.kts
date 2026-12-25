// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
//    ========== Añadidas ==========
// KSP disponible para los módulos, pero no se aplica aquí
    alias(libs.plugins.ksp) apply false
// Google Services disponible para los módulos, pero no se aplica aquí
    alias(libs.plugins.google.services) apply false
}