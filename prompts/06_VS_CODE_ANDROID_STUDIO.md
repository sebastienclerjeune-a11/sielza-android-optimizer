# Prompt/ checklist para VS Code y Android Studio

VS Code servirá para editar/docs y Android Studio para compilar el APK.

## VS Code

1. Abre la carpeta:
   `C:\Users\Sebastian\Documents\Default Project\sielza-android-optimizer`
2. Instala extensiones recomendadas si te aparecen:
   - Kotlin Language
   - Android Studio/Gradle support si aplica
   - GitHub
   - Markdown Preview
3. Revisa los archivos en `prompts/` antes de pegar prompts en otras IAs.

## Android Studio

1. Abre Android Studio.
2. Usa **Open** y selecciona el módulo Android cuando exista (tanda de Codex).
3. Sincroniza Gradle.
4. Elige un dispositivo/emulador.
5. Ejecuta la app.

## Checklist antes de compilar

- [ ] JDK 17 configurado.
- [ ] Android SDK instalado.
- [ ] Platform Tools/ADB instalado.
- [ ] Gradle sync correcto.
- [ ] `applicationId` = `com.sielza.optimizer.android`.
- [ ] No hay datos personales en archivos versionados.
