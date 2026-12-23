package com.alecdorrington.eunomia
package client

import com.alecdorrington.eunomia.model.{Field, Page}
import munit.FunSuite

class TableSuite extends FunSuite:

  private final case class Book(name: String, rating: Option[Long])

  test("the pager is at the end only when the last item is shown"):
    assertEquals(
      Table.range(Some(Page(0, 2)), 5),
      "1–2 of 5",
    )
    assert(!Table.atEnd(Some(Page(2, 2)), 5))
    assert(Table.atEnd(Some(Page(4, 2)), 5))
    // A huge page is read without overflowing.
    val huge = Some(Page(2, Int.MaxValue))
    assertEquals(Table.range(huge, 5), "3–5 of 5")
    assert(Table.atEnd(huge, 5))

  test("a column of a numeric field is numeric, unless formatted"):
    val name   = Field.of[Book]("name", _.name)
    val rating = Field.of[Book]("rating", _.rating)
    assert(Table.Column.of("Rating", rating).numeric)
    assert(!Table.Column.of("Name", name).numeric)
    assert(!Table.Column.formatted("Rating", rating)(_.name).numeric)
