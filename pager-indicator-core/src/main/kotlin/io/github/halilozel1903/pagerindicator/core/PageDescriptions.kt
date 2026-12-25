package io.github.halilozel1903.pagerindicator.core

/**
 * What accessibility services say for an indicator. The default reads "Page 3 of 8"; pass your own [format] and
 * labels to translate it.
 */
public class PageDescriptions(
    /** Builds the description from a 0-based page index and the page count. */
    public val format: (page: Int, pageCount: Int) -> String = { page, pageCount -> "Page ${page + 1} of $pageCount" },
    /** The label of the accessibility action that goes to the next page. */
    public val nextPage: String = "Next page",
    /** The label of the accessibility action that goes to the previous page. */
    public val previousPage: String = "Previous page",
) {
    /** The description of 0-based [page] out of [pageCount], with the page kept in range. */
    public fun describe(page: Int, pageCount: Int): String {
        if (pageCount <= 0) return format(0, 0)
        return format(page.coerceIn(0, pageCount - 1), pageCount)
    }
}
