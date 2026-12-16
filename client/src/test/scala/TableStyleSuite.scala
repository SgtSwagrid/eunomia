package com.alecdorrington.eunomia
package client

import com.alecdorrington.eunomia.model.Field
import munit.FunSuite

class TableStyleSuite extends FunSuite:

  private final case class Book(name: String, rating: Option[Long])

  private val css = TableStyle.css

  /** The nesting depth of the stylesheet after each of its braces. */
  private val depths = css
    .collect:
      case '{' => 1
      case '}' => -1
    .scanLeft(0)(_ + _)
    .tail

  test("every rule sits in the layer, so that a host's own overrides it"):
    assert(css.startsWith(s"@layer ${ TableStyle.layer } {"))
    assertEquals(depths.last, 0)
    assertEquals(depths.indexOf(0), depths.size - 1)

  test("the stylesheet names exactly the classes a table draws"):
    val named = """\.(list-[a-z-]+)""".r.findAllMatchIn(css).map(_.group(1))
    assertEquals(named.toSet, Hooks.all)

  test("every property a host may set has a default"):
    val read = """var\(--list-[a-z-]+(.)""".r.findAllMatchIn(css).toList
    assert(read.nonEmpty)
    assertEquals(
      read.map(_.group(1)).distinct,
      List(","),
    )

  test("only logical properties are used, so that the look mirrors"):
    val words = "[a-z-]+".r.findAllIn(css).toSet
    val sides = Set(
      "left",
      "right",
      "top",
      "bottom",
      "width",
      "height",
    )
    val physical = words.filter(_.split('-').exists(sides.contains))
    assertEquals(physical, Set.empty[String])

  test("a column of a numeric field is numeric, unless formatted"):
    val name   = Field.of[Book]("name", _.name)
    val rating = Field.of[Book]("rating", _.rating)
    assert(Table.Column.of("Rating", rating).numeric)
    assert(!Table.Column.of("Name", name).numeric)
    assert(!Table.Column.formatted("Rating", rating)(_.name).numeric)
