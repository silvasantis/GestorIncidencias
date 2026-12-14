# Reglas de R8 para el build release (isMinifyEnabled = true).
# Este es el archivo que usa app/build.gradle.kts -> proguardFiles(..., "proguard-rules.pro").

# Firestore convierte documentos a objetos por reflexión (toObject): no ofuscar los modelos
# ni eliminar sus constructores vacíos, getters o anotaciones (@DocumentId).
-keep class com.app.incidencias.data.model.** { *; }
-keepattributes Signature, *Annotation*

# Stack traces legibles en Crashlytics/Play Console sin exponer el nombre real de los archivos fuente.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
