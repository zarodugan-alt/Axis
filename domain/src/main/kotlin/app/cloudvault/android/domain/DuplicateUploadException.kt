package app.cloudvault.android.domain

/** Signals that identical file bytes already exist or are queued in the destination channel. */
class DuplicateUploadException(fileName: String) :
  IllegalStateException("Skipped $fileName: identical content is already uploaded or queued in this channel")
