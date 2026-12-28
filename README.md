<div align="center">

  <h1>🗂️ Eunomia</h1>
  <p>Filtering, ordering and paging of lists for full stack <a href="https://www.scala-lang.org/">Scala</a> websites.</p>

  <span>
    <a href="https://github.com/SgtSwagrid/eunomia/actions/workflows/build-integrity.yml"><img src="https://github.com/SgtSwagrid/eunomia/actions/workflows/build-integrity.yml/badge.svg" alt="Build status" /></a>
    <a href="https://central.sonatype.com/artifact/com.alecdorrington/eunomia-core_3"><img src="https://img.shields.io/maven-central/v/com.alecdorrington/eunomia-core_3.svg" alt="Maven Central" /></a>
    <a href="https://alecdorrington.com/eunomia"><img src="https://img.shields.io/badge/docs-latest-blue.svg" alt="Documentation" /></a>
  </span>

</div>

> [!WARNING]
> Eunomia is still a prototype. Anything could be broken or change between minor versions.

A library for lists that people filter, order and page, whether the list is a
handful of items or far too many to send to a browser, plus a [Laminar](https://laminar.dev/) table whose header row
takes filters as typed text. It knows nothing of the application it serves.

Named for [Eunomia](https://en.wikipedia.org/wiki/Eunomia), goddess of good order, and daughter of Themis.

## ⬇️ Installation

There are several components which can be installed separately, but the same version number (e.g. [latest](../../releases/latest)) must be used across all of them.
The following applies for [Scala 3](https://www.scala-lang.org/) projects built with [sbt 2](https://www.scala-sbt.org/).
Add the desired components to your `build.sbt` file:

```scala
// Server, on the JVM
libraryDependencies += "com.alecdorrington" %% "eunomia-server" % "{version}"

// Client, in the browser
libraryDependencies += "com.alecdorrington" %% "eunomia-client" % "{version}"

// Tapir endpoints, on either
libraryDependencies += "com.alecdorrington" %% "eunomia-tapir" % "{version}"
```

## 🏯 Layout

| Module | Platform | Contents |
|--------|----------|----------|
| [`eunomia-core`](core)     | JVM + JS | The query model, the shared list schema, and its query parameters. |
| [`eunomia-server`](server) | JVM      | Answering queries over a database table, with any Slick profile.   |
| [`eunomia-client`](client) | JS       | Headless list state, a table component, and its optional look.     |
| [`eunomia-tapir`](tapir)   | JVM + JS | The endpoint inputs and outputs, for a server built on Tapir.      |

Nothing but `eunomia-tapir` depends on [Tapir](https://tapir.softwaremill.com/), so a server built on
anything else leaves it out and reads a query's parameters itself (see *Serving it*).

## Defining a list

Describe the fields of a list once, in code shared by server and client:

```scala
import com.alecdorrington.eunomia.model.*

object BookList:
  val name   = Field.of[Book]("name", _.name)     // Field[Book, String]
  val rating = Field.of[Book]("rating", _.rating) // Field[Book, Long], from an Option[Long]
  val schema = ListSchema(name, rating)
```

## Serving it

Map each field to the column storing it. The mapping is checked against the schema when the
server starts, so a field cannot be forgotten. Restrict the rows to what the user may see, and
hand over the query:

```scala
import com.alecdorrington.eunomia.server.SqlLists
import com.alecdorrington.eunomia.tapir.ListApi

val lists   = SqlLists(H2Profile)
val columns = lists.columns(BookList.schema)(
  lists.text[Books]("name")(_.name.?),
  lists.integer[Books]("rating")(_.rating),
)

val listBooks = endpoint.get.in("api" / "books").in(ListApi.query).out(ListApi.reply[Book])

listBooks.serverLogic(query =>
  lists.answer(books.filter(_.owner === user).sortBy(_.id), columns, query)
    .fold(problem => IO.pure(Left(problem)), action => db.run(action).map(Right(_))),
)
```

`ListApi.query` reads the query from the request's parameters, and `ListApi.reply` sends the
answer as JSON. A server built on anything but Tapir does both itself, with
`ListParameters.parse` and the reply's circe encoder:

```scala
import com.alecdorrington.eunomia.api.ListParameters

ListParameters.parse(name => request.queryParam(name)) // Either[String, ListQuery]
  .flatMap(query => lists.answer(rows, columns, query)) // Then run the action, and send its reply's `asJson`.
```

## Showing it

```scala
import com.alecdorrington.eunomia.client.*

val list = ListState(BookList.schema, ListSource.endpoint[Book]("/api/books"))
// Or, for items the application already holds in a signal: ListSource.items(books)

Table(
  list,
  List(Table.Column.of("Name", BookList.name), Table.Column.of("Rating", BookList.rating)),
  key = _.id,
)
```

## Styling it

The table is drawn unstyled, with a class on each part for a host to style it by (they are
listed on [`Table`](client/src/main/scala/Table.scala)). `TableStyle` is a default look for it,
which a host may take or leave. Add it to the page once, as the application starts:

```scala
TableStyle.install() // Or add the text of TableStyle.css to the page yourself.
```

It gives a bordered box that a wide table scrolls sideways within (never the page), quiet
headings that show how the list is ordered, a faint background under the row pointed at and a
soft accent on the selected one, numbers aligned by their digits (`Column.of` knows a numeric
field; say `numeric = true` on any other column), and a pager and notes to match. Its colours are
mixed from the text's own, so it follows a light or dark page by itself, and it names no left or
right, so it mirrors in right-to-left languages.

For a header that stays in view while the rows scroll within a box of limited height:

```scala
Table(list, columns, key = _.id).amend(TableStyle.sticky)
```

The look is held by the classes alone, so a table you draw by hand takes it too:

```scala
div(
  cls := "list-table-scroll", // Add "list-table-sticky" for a sticky header.
  table(
    cls := "list-table",
    // A heading's text is muted inside a span, as the Table draws it.
    thead(tr(th(span("Team")), th(cls := "list-numeric", span("Members")))),
    tbody(teams.map(team =>
      tr(cls := "list-row", td(team.name), td(cls := "list-numeric", team.size.toString)),
    )),
  ),
)
```

To restyle it, set any of its custom properties, on `:root` or on anything around a table:

| Property | Default | Styles |
|----------|---------|--------|
| `--list-font-size`, `--list-heading-font-size` | `14px`, `12px` | The text of the rows (a length in `px` or `rem`, as one relative to the text around it is taken at each level of the table) and of the headings. |
| `--list-padding-block`, `--list-padding-inline` | `8px`, `10px` | The padding of each cell. |
| `--list-radius` | `6px` | The corners of the box, the inputs and the pager's buttons. |
| `--list-border` | The text's colour, at 15% | Every border. |
| `--list-muted` | The text's colour, at 65% | Headings, the empty note and the pager's range. |
| `--list-faint` | The text's colour, at 5% | The background of the headings and of the row pointed at. |
| `--list-accent` | `#2563eb` | The ordering's mark and keyboard focus. |
| `--list-selected` | The accent, at 14% | The background of the selected row. |
| `--list-danger` | `#dc2626` | A filter that cannot be read, and a query that could not be run. |
| `--list-surface` | `Canvas` | The opaque colour behind sticky headings: set it where the page's background is not the browser's own. |
| `--list-max-block-size` | `24rem` | The height a sticky table scrolls within. |

```css
:root {
  --list-accent: var(--brand);
  --list-radius: 0;
}
```

For anything else, write a rule of your own. Every rule of `TableStyle` sits in the cascade layer
`eunomia`, so yours wins whatever its specificity, with no `!important`:

```css
.list-sort { text-transform: uppercase; }
```

That holds for rules in no layer. If your own styles are layered, name `eunomia` before them
(`@layer eunomia, app;`). The same ordering means a reset of yours that is in no layer and styles
every `button`, `th` or `input` also overrides the look where the two meet.

## Keeping it live

A list held in a signal (`ListSource.items`) is live already: it shows whatever the signal holds.
A list served by an endpoint is read again whenever the stream you give it as `reloads` emits:

```scala
ListSource.endpoint[Book]("/api/books", reloads = booksChanged)
```

Eunomia never sees your writes, so it cannot tell by itself that a list has changed: something
must say so, most often a socket over which your server tells each client what changed. A reload
asks the server again for the query as it stands (the text in each header cell, the ordering, the
page), and the rows shown stay on screen until the answer arrives, so a list reloaded however
often never empties meanwhile. A short list sent whole is replaced whole and goes on being
filtered in the browser; a long one reads the window being shown again.

Where nothing can say when a list changes, `ListSource.reshown` reloads it whenever the page is
looked at again (its tab shown after being hidden, or its window focused after another), which
catches most of what changed while nobody was looking, at the cost of a request each time:

```scala
ListSource.endpoint[Book]("/api/books", reloads = ListSource.reshown)
```

A list that shrinks while someone reads its last page would leave them on a page with nothing
on it. So a page starting past the end of a list is answered with the last page that holds
anything (`Page.within`), in the browser and in the database alike, and the reply says which
page it is, as it always does.

## Where a query runs

Nowhere in the application, deliberately: the library decides, per request.

The server, which alone knows how many rows a user may see, answers a short list
(`wholeUpTo`, 200 rows by default) by sending it whole. The client keeps it and runs every later
query itself, so typing into a header cell filters instantly, with no further requests. A long
list is filtered, ordered and paged in SQL instead, and only the window of the page asked for is
sent (at most `maxWindow` rows, 100 by default, whatever the request says). The reply says which
page it is, so the browser pages by what it was given rather than by what it asked for.
The client sends each query once it has stopped changing, and discards replies to queries
since superseded.

Both paths give identical results, as the semantics are SQL's throughout: a comparison with an
absent value never holds (`!(rating >= 50)` does include unrated books), absent values come last
in either direction, and text is sought ignoring case. The test suites check this agreement.

The rules of thumb this encodes, for anyone tuning the thresholds:

- **Short and bounded lists** (one user's own items, one project's labels) are cheapest sent once:
  queries then cost nothing and answer instantly.
- **Lists that grow with other people's activity** (every comment on a post, an audit log)
  must be paged in the database, or bandwidth, memory and time to first paint grow without limit.
- **Heavy items** (documents with their full text) should be listed as light summary rows, with the
  full item fetched on selection, whichever path the list takes.
- **Access control always stays on the server**, in the base query handed to `answer`: the whole
  list sent to a browser is only ever the rows its user may see.
- **Ordering reveals what it orders by**, even with the values hidden: a list ordered by a withheld
  field leaks its ranking. A list can only be filtered and ordered by the fields of its schema,
  and `columns` must store exactly those, so give a list whose readers may not see a field its
  own schema without that field, rather than hiding the column's values.
- **Indexes** matter once lists are long: ordering or filtering by an unindexed column is a full scan.

## Typing a filter

A person filters one column at a time, typing into its header cell. `CellFilter` reads that text
against the column's kind: `novel`, `!edition`, `=Alpha` for text; `>=50 <80`, `50..80`, `!=0` for
numbers; `yes`/`no` for truth values; `?` or `!?` for absence and presence; `|` between alternatives.
A search box seeks its words across several text fields instead: `Filter.search(text, title, author)`
holds wherever each word typed, in any order, is found in one of them, ignoring case.
Queries built in code compose the same way: `(rating >= 50L && !name.contains("edition")) || rating.missing`.

## 🤝 Contributing

Issues and pull requests are very welcome; for anything large, please open an issue first.

## 👁️ See also

- [Hecate](https://github.com/SgtSwagrid/hecate), a sibling, for user accounts, groups and permissions.
- [Iris](https://github.com/SgtSwagrid/iris), a sibling, a provider-agnostic client for large language models.
- [Dike](https://github.com/SgtSwagrid/dike), a sibling, for ranking by pairwise comparison.
- [qr4s](https://github.com/SgtSwagrid/qr4s), a sibling, for generating QR codes, on the JVM and in the browser.
- This library was made using [Scala Library Template](https://github.com/SgtSwagrid/scala-library-template).
