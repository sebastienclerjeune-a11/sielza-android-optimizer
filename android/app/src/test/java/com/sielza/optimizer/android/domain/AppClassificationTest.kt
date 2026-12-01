package com.sielza.optimizer.android.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppClassificationTest {

    @Test
    fun paquetesCriticosNuncaSePuedenDesactivar() {
        listOf(
            "com.android.systemui",
            "com.google.android.packageinstaller",
            "com.android.settings",
            "com.android.phone",
            "com.google.android.gms",
            "com.android.vending",
        ).forEach { packageName ->
            val entry = BloatwareClassifier.classify(
                packageName = packageName,
                isSystem = true,
                verifiedOptional = setOf(packageName),
                shizukuReady = true,
                rollbackVerified = true,
            )
            assertEquals(AppClass.D, entry.appClass)
            assertFalse(entry.disableAllowed)
            assertEquals(Risk.ALTO, entry.risk)
        }
    }

    @Test
    fun launcherYTecladoActivosQuedanProtegidos() {
        val launcher = BloatwareClassifier.classify(
            packageName = "com.example.launcher",
            isSystem = true,
            defaultLauncher = "com.example.launcher",
        )
        val keyboard = BloatwareClassifier.classify(
            packageName = "com.example.keyboard",
            isSystem = false,
            activeInputMethods = setOf("com.example.keyboard"),
        )
        assertEquals(AppClass.D, launcher.appClass)
        assertEquals(AppClass.D, keyboard.appClass)
    }

    @Test
    fun sinListaVerificadaNoHayOpcionalesDesactivables() {
        val entry = BloatwareClassifier.classify(
            packageName = "com.samsung.customapp",
            isSystem = true,
            verifiedOptional = VerifiedOptionalLists.forDevice("SM-A05F", "firmware1"),
            shizukuReady = true,
            rollbackVerified = true,
        )
        assertEquals(AppClass.C, entry.appClass)
        assertFalse(entry.disableAllowed)
        assertEquals("Samsung", entry.manufacturerHint)
    }

    @Test
    fun usuarioSeClasificaComoBYPuedeSerDesactivable() {
        val entry = BloatwareClassifier.classify(
            packageName = "com.example.social",
            isSystem = false,
            verifiedOptional = setOf("com.example.social"),
            shizukuReady = true,
            rollbackVerified = true,
        )
        assertEquals(AppClass.B, entry.appClass)
        assertFalse(entry.disableAllowed)
        assertTrue(entry.restoreMethod.contains("Ajustes"))
    }

    @Test
    fun opcionalSoloSePermiteConListaVerificadaYEjecutor() {
        val base = BloatwareClassifier.classify(
            packageName = "com.miui.verifiedapp",
            isSystem = true,
            verifiedOptional = setOf("com.miui.verifiedapp"),
        )
        assertEquals(AppClass.A, base.appClass)
        assertFalse(base.disableAllowed)

        val ready = BloatwareClassifier.classify(
            packageName = "com.miui.verifiedapp",
            isSystem = true,
            verifiedOptional = setOf("com.miui.verifiedapp"),
            shizukuReady = true,
            rollbackVerified = true,
        )
        assertTrue(ready.disableAllowed)
        assertTrue(ready.restoreMethod.contains("restaurar"))
    }
}
