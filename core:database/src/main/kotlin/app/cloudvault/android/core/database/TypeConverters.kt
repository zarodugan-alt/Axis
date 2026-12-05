package app.cloudvault.android.core.database

import androidx.room.TypeConverter
import java.util.Date

class TypeConverters {

  @TypeConverter
  fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }

  @TypeConverter
  fun dateToTimestamp(date: Date?): Long? = date?.time
}
