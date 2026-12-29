package app.cloudvault.android.core.database

import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter

@ProvidedTypeConverter
class TypeConverters {

  @TypeConverter
  fun noopStringToString(value: String?): String? = value
}
