# R8 moved a kotlin.text class out of its package while its parent class is
# package-private, which crashes at startup (IllegalAccessError, triggered via
# kotlin.uuid.Uuid in Koin). Keeping the names stops R8 from moving these classes.
-keepnames class kotlin.text.** { *; }
