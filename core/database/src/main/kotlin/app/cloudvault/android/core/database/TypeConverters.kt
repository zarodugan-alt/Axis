package app.cloudvault.android.core.database

import androidx.room.TypeConverter

class TypeConverters {

  @TypeConverter
  fun sourceKindToString(kind: String?): String? = kind

  @TypeConverter
  fun stringToSourceKind(value: String?): String? = value

  @TypeConverter
  fun mediaTypeToString(kind: String?): String? = kind

  @TypeConverter
  fun stringToMediaType(value: String?): String? = value

  @TypeConverter
  fun syncModeToString(value: String?): String? = value

  @TypeConverter
  fun stringToSyncMode(value: String?): String? = value

  @TypeConverter
  fun availabilityToString(value: String?): String? = value

  @TypeConverter
  fun stringToAvailability(value: String?): String? = value

  @TypeConverter
  fun transferDirectionToString(value: String?): String? = value

  @TypeConverter
  fun stringToTransferDirection(value: String?): String? = value

  @TypeConverter
  fun transferStateToString(value: String?): String? = value

  @TypeConverter
  fun stringToTransferState(value: String?): String? = value
}
