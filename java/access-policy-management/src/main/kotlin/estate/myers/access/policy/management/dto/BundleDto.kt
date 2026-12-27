package estate.myers.access.policy.management.dto

/** A built OPA bundle: its revision and gzipped tarball. */
class BundleDto(
    val revision: String,
    val content: ByteArray,
)
