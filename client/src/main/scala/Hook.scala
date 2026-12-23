package com.alecdorrington.eunomia
package client

/**
  * The classes a [[Table]] draws, which a host styles it by and [[TableStyle]]
  * names. Kept in one place so that the stylesheet cannot drift from the
  * markup.
  */
private[client] enum Hook(val name: String):

  case Frame         extends Hook("list-table-frame")
  case Scroll        extends Hook("list-table-scroll")
  case Table         extends Hook("list-table")
  case Sticky        extends Hook("list-table-sticky")
  case Sort          extends Hook("list-sort")
  case SortedAsc     extends Hook("list-sorted-asc")
  case SortedDesc    extends Hook("list-sorted-desc")
  case Filter        extends Hook("list-filter")
  case FilterInvalid extends Hook("list-filter-invalid")
  case Numeric       extends Hook("list-numeric")
  case Row           extends Hook("list-row")
  case RowSelectable extends Hook("list-row-selectable")
  case RowSelected   extends Hook("list-row-selected")
  case Empty         extends Hook("list-empty")
  case Problem       extends Hook("list-problem")
  case Pager         extends Hook("list-pager")
  case Page          extends Hook("list-page")
  case Range         extends Hook("list-range")
