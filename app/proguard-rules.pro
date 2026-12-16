# Project-specific rules
# Gson читает ключи JSON из имен полей DTO, R8 не должен их переименовывать
-keep class com.example.data.remote.dto.** { *; }
# Gson нужны generic-типы и аннотации (например, List<String> в PointDto и @SerializedName)
-keepattributes Signature, *Annotation*