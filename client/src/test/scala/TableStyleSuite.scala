package com.alecdorrington.eunomia
package client

import munit.FunSuite

class TableStyleSuite extends FunSuite:

  private val css = TableStyle.css

  /** The nesting depth of the stylesheet after each of its braces. */
  private val depths = css
    .collect:
      case '{' => 1
      case '}' => -1
    .scanLeft(0)(_ + _)
    .tail

  test("every rule sits in the layer, so that a host's own overrides it"):
    assert(css.startsWith("@layer eunomia {"))
    assertEquals(depths.last, 0)
    assertEquals(depths.indexOf(0), depths.size - 1)

  test("the stylesheet names exactly the classes a table draws"):
    val named = """\.(list-[a-z-]+)""".r.findAllMatchIn(css).map(_.group(1))
    assertEquals(
      named.toSet,
      Hook.values.map(_.name).toSet,
    )

  test("every property a host may set has a default"):
    val read = """var\(--list-[a-z-]+(.)""".r.findAllMatchIn(css).toList
    assert(read.nonEmpty)
    assertEquals(
      read.map(_.group(1)).distinct,
      List(","),
    )

  test("no left or right is named, so that the look mirrors"):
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
