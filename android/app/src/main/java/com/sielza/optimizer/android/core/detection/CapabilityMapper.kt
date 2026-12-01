package com.sielza.optimizer.android.core.detection

import com.sielza.optimizer.android.core.metrics.HealthSnapshot
import com.sielza.optimizer.android.domain.DeviceCapabilitiesInput

/** Traduce la detección Android al modelo puro del dominio. */
object CapabilityMapper {

    /**
     * `shizukuReady` se deja en false hasta que exista enlace real con el servicio.
     * Detectar el paquete instalado NO equivale a tener permiso concedido.
     */
    fun map(
        snapshot: DeviceSnapshot,
        health: HealthSnapshot? = null,
        notificationPolicyAccessGranted: Boolean = false,
        shizukuReady: Boolean = false,
    ): DeviceCapabilitiesInput = DeviceCapabilitiesInput(
        apiLevel = snapshot.apiLevel,
        totalMemoryMb = snapshot.totalMemoryMb,
        refreshRatesHz = snapshot.refreshRatesHz,
        displayResolutionKnown = snapshot.display.activeMode?.isValid == true ||
            snapshot.display.appWindow?.isValid == true,
        shizukuReady = shizukuReady,
        notificationPolicyAccessGranted = notificationPolicyAccessGranted,
        thermalApiAvailable = health?.hasThermalApi == true && health.thermalStatus != null,
        batteryApiAvailable = health?.hasBatteryApi == true,
        freeFireInstalled = snapshot.freeFireInstalled,
        freeFireMaxInstalled = snapshot.freeFireMaxInstalled,
        gameFpsSpikeValidated = false,
    )
}
