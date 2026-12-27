package estate.myers.access.policy.management.exception

import org.springframework.web.util.UriComponentsBuilder

/**
 * Nothing exists at the path made by filling [template], such as `/policies/{service}`, with [uriVariables].
 */
class NotFoundException(template: String, vararg uriVariables: Any) : RuntimeException() {
    /** The encoded request path. */
    val path: String = expand(template, uriVariables)

    override val message = "No resource found at $path"

    private companion object {
        val PLACEHOLDER = Regex("""\{[^{}/]+}""")

        fun expand(template: String, uriVariables: Array<out Any>): String {
            require(template.startsWith("/") && !template.startsWith("//") && '#' !in template) {
                "Not an absolute request path: $template"
            }
            val placeholders = PLACEHOLDER.findAll(template).count()
            require(placeholders == uriVariables.size) {
                "$template takes $placeholders URI variables, not ${uriVariables.size}"
            }
            return UriComponentsBuilder.fromUriString(template)
                .encode()
                .buildAndExpand(*uriVariables)
                .toUriString()
        }
    }
}
