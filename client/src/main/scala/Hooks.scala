package com.alecdorrington.eunomia
package client

/**
  * The classes a [[Table]] draws, which a host styles it by and [[TableStyle]]
  * names. Kept in one place so that the stylesheet cannot drift from the
  * markup.
  */
private[client] object Hooks:

  val frame         = "list-table-frame"
  val scroll        = "list-table-scroll"
  val table         = "list-table"
  val sticky        = "list-table-sticky"
  val sort          = "list-sort"
  val sortedAsc     = "list-sorted-asc"
  val sortedDesc    = "list-sorted-desc"
  val filter        = "list-filter"
  val filterInvalid = "list-filter-invalid"
  val numeric       = "list-numeric"
  val row           = "list-row"
  val rowSelectable = "list-row-selectable"
  val rowSelected   = "list-row-selected"
  val empty         = "list-empty"
  val problem       = "list-problem"
  val pager         = "list-pager"
  val page          = "list-page"
  val range         = "list-range"

  val all: Set[String] = Set(
    frame,
    scroll,
    table,
    sticky,
    sort,
    sortedAsc,
    sortedDesc,
    filter,
    filterInvalid,
    numeric,
    row,
    rowSelectable,
    rowSelected,
    empty,
    problem,
    pager,
    page,
    range,
  )
