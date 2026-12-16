package com.alecdorrington.eunomia
package client

import com.raquo.laminar.api.L.*
import org.scalajs.dom

/**
  * The default look of a [[Table]], which a host may take or leave: the table
  * is drawn the same either way, and looks like this only on a page the
  * stylesheet was added to, by [[install]] or from [[css]].
  *
  * Every rule sits in the cascade layer named by [[layer]], so any rule of the
  * host's own that is in no layer overrides it, whatever its specificity. Most
  * hosts need no rule at all, only these custom properties, set on `:root` or
  * on anything around a table:
  *   - `--list-font-size` (`14px`) and `--list-heading-font-size` (`12px`);
  *   - `--list-padding-block` (`8px`) and `--list-padding-inline` (`10px`), the
  *     padding of each cell;
  *   - `--list-radius` (`6px`), of the table's box, its inputs and buttons;
  *   - `--list-border`, the colour of every border;
  *   - `--list-muted`, the colour of headings and notes;
  *   - `--list-faint`, the background of the headings and of a row pointed at;
  *   - `--list-accent`, the colour marking the ordering and keyboard focus;
  *   - `--list-selected`, the background of the selected row;
  *   - `--list-danger`, the colour of a filter that cannot be read and of a
  *     query that could not be run;
  *   - `--list-surface` (`Canvas`), the opaque colour behind [[sticky]]
  *     headings, to be set wherever the page's background is not the browser's
  *     own; and `--list-max-block-size` (`24rem`), the height a [[sticky]]
  *     table scrolls within.
  *
  * The look is held by the classes alone, so a table a host draws by hand takes
  * it too: `list-table` on the `table`, inside a `list-table-scroll` box for
  * the border and the scrolling (with `list-table-sticky` for a sticky header),
  * and whichever of the [[Table]]'s other classes apply, such as `list-row`,
  * `list-row-selected` and `list-numeric`.
  *
  * The colours left unset are mixed from the text's own colour, so the look
  * follows a light or dark page by itself. Only logical properties are used, so
  * it mirrors in right-to-left languages.
  */
object TableStyle:

  /** The name of the cascade layer holding every rule of [[css]]. */
  val layer: String = "eunomia"

  /** The stylesheet, as CSS text, for a host which adds it to the page itself. */
  val css: String = """@layer eunomia {

  /* Each property a host may set is read once, here, with its default: on
     each of the three, so that a table drawn by hand needs no frame. */
  .list-table-frame,
  .list-table-scroll,
  .list-table {
    --_pad-block: var(--list-padding-block, 8px);
    --_pad-inline: var(--list-padding-inline, 10px);
    --_radius: var(--list-radius, 6px);
    --_border: var(--list-border, color-mix(in srgb, currentColor 15%, transparent));
    --_muted: var(--list-muted, color-mix(in srgb, currentColor 65%, transparent));
    --_faint: var(--list-faint, color-mix(in srgb, currentColor 5%, transparent));
    --_accent: var(--list-accent, #2563eb);
    --_selected: var(--list-selected, color-mix(in srgb, var(--_accent) 14%, transparent));
    --_danger: var(--list-danger, #dc2626);
    --_surface: var(--list-surface, Canvas);
    font-size: var(--list-font-size, 14px);
  }

  /* A wide table scrolls sideways within its own box, never the page. */
  .list-table-scroll {
    max-inline-size: 100%;
    overflow-x: auto;
    border: 1px solid var(--_border);
    border-radius: var(--_radius);
  }

  /* Borders are the cells' own, as a collapsed one stays behind when its
     heading sticks. */
  .list-table {
    inline-size: 100%;
    border-collapse: separate;
    border-spacing: 0;
  }

  .list-table th,
  .list-table td {
    padding: var(--_pad-block) var(--_pad-inline);
    text-align: start;
    vertical-align: middle;
    border-block-end: 1px solid var(--_border);
  }

  .list-table th {
    font-size: var(--list-heading-font-size, 12px);
    font-weight: 600;
    white-space: nowrap;
    background-image: linear-gradient(var(--_faint), var(--_faint));
  }

  .list-table th > span {
    color: var(--_muted);
  }

  /* The headings and their filters read as one header. */
  .list-table thead tr:not(:last-child) th {
    padding-block-end: calc(var(--_pad-block) / 2);
    border-block-end: 0;
  }

  .list-table thead tr + tr th {
    padding-block-start: 0;
  }

  .list-table tbody tr:last-child td {
    border-block-end: 0;
  }

  /* With no row beneath it, the header ends at the box's own border. */
  .list-table:has(tbody:empty) thead tr:last-child th {
    border-block-end: 0;
  }

  .list-table .list-numeric {
    text-align: end;
    font-variant-numeric: tabular-nums;
  }

  /* The whole header sticks, as it may be two rows tall. */
  .list-table-sticky .list-table-scroll,
  .list-table-scroll.list-table-sticky {
    max-block-size: var(--list-max-block-size, 24rem);
    overflow-y: auto;
  }

  .list-table-sticky thead {
    position: sticky;
    inset-block-start: 0;
    z-index: 1;
  }

  .list-table-sticky th {
    background-color: var(--_surface);
  }

  .list-sort {
    appearance: none;
    display: inline-flex;
    align-items: center;
    gap: 4px;
    margin: 0;
    padding: 0;
    border: 0;
    border-radius: 2px;
    background: none;
    font: inherit;
    color: var(--_muted);
    cursor: pointer;
  }

  /* The mark keeps its room while hidden, so that ordering moves nothing. */
  .list-sort::after {
    content: "\25B4";
    opacity: 0;
  }

  .list-sort:hover::after {
    opacity: 0.4;
  }

  .list-sort.list-sorted-asc,
  .list-sort.list-sorted-desc {
    color: inherit;
  }

  .list-sort.list-sorted-asc::after,
  .list-sort.list-sorted-desc::after {
    color: var(--_accent);
    opacity: 1;
  }

  .list-sort.list-sorted-desc::after {
    content: "\25BE";
  }

  .list-filter {
    box-sizing: border-box;
    inline-size: 100%;
    min-inline-size: 6ch;
    padding: 4px 6px;
    border: 1px solid var(--_border);
    border-radius: var(--_radius);
    background: transparent;
    font: inherit;
    font-weight: 400;
    color: inherit;
  }

  .list-filter::placeholder {
    color: var(--_muted);
    opacity: 0.7;
  }

  .list-filter.list-filter-invalid {
    border-color: var(--_danger);
  }

  .list-sort:focus-visible,
  .list-filter:focus-visible,
  .list-page:focus-visible {
    outline: 2px solid var(--_accent);
    outline-offset: 1px;
  }

  .list-row:hover td {
    background-color: var(--_faint);
  }

  .list-row.list-row-selectable {
    cursor: pointer;
  }

  .list-row.list-row-selected td {
    background-color: var(--_selected);
  }

  .list-empty,
  .list-problem {
    margin: 0;
    padding: calc(var(--_pad-block) * 2) var(--_pad-inline);
    text-align: center;
  }

  .list-empty {
    color: var(--_muted);
  }

  .list-problem {
    color: var(--_danger);
  }

  .list-pager {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 8px;
    padding-block-start: var(--_pad-block);
  }

  .list-range {
    color: var(--_muted);
    font-variant-numeric: tabular-nums;
  }

  .list-page {
    appearance: none;
    min-inline-size: 28px;
    min-block-size: 28px;
    padding: 0;
    border: 1px solid var(--_border);
    border-radius: var(--_radius);
    background: none;
    font: inherit;
    color: inherit;
    cursor: pointer;
  }

  .list-page:hover:enabled {
    background-color: var(--_faint);
  }

  .list-page:disabled {
    opacity: 0.4;
    cursor: default;
  }

  /* The arrows point with the reading direction. */
  .list-page:dir(rtl) {
    transform: scaleX(-1);
  }
}
"""

  /**
    * Adds the stylesheet to the page, once however often it is called. Call it
    * as the application starts.
    */
  def install(): Unit = if dom.document.getElementById(id) == null then
    dom.document.head.appendChild(sheet)

  /**
    * The modifier giving a [[Table]] a header that stays in view while its rows
    * scroll within a box of limited height: `Table(...).amend(sticky)`.
    */
  val sticky: Modifier[HtmlElement] = cls := Hooks.sticky

  private val id = "eunomia-table-style"

  private def sheet: dom.Element =
    val element = dom.document.createElement("style")
    element.id = id
    element.textContent = css
    element
