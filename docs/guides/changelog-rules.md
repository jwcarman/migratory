# Changelog Rules

migratory runs a library's changelog as written. These rules keep that safe across releases; it
cannot enforce them.

## A released changeset is never edited

Liquibase records a checksum for each changeset it runs and fails startup when a recorded
changeset's content changes. A change to a table is a new changeset, added
after the released ones in the same file:

```xml
<!-- added to orders-changelog.xml, after the released orders-1 -->
<changeSet id="orders-2" author="example">
    <addColumn tableName="order_line">
        <column name="note" type="varchar(200)"/>
    </addColumn>
    <createIndex tableName="order_line" indexName="ix_order_line_item">
        <column name="item_id"/>
    </createIndex>
</changeSet>
```

## A changelog file never moves

Liquibase identifies a changeset by its id, author and the path of its changelog file. A moved or
renamed file makes Liquibase see new changesets and run them again. Keep the path the same forever,
or set the changelog's `logicalFilePath` to the old path.

## Changes only add

New tables, new nullable columns, new indexes. During a rolling deploy an older instance keeps
running against the new schema; a dropped or renamed column breaks it. A release that has to remove
something says so in its upgrade notes.

## Undoing a released change

migratory has no rollback: it only runs changesets forward, never runs a changeset's `<rollback>`
block, and ignores `spring.liquibase.rollback-file`. To undo a released change, add a changeset that
reverses it:

```xml
<!-- added to orders-changelog.xml: undoes the index orders-2 created -->
<changeSet id="orders-3" author="example">
    <dropIndex tableName="order_line" indexName="ix_order_line_item"/>
</changeSet>
```

Never use `migratory.drop-first` to undo a change: it deletes every table and all the data in the schema.

## Where the history goes

migratory records the libraries' changesets in the application's history table
(`DATABASECHANGELOG`, or whatever `spring.liquibase.database-change-log-table` names), beside the
application's own. A changeset's identity includes its file's path, so rows from different libraries
never collide.

## Settings that apply

The libraries' migrations run against the database and settings Spring Boot's Liquibase would use
for the application: the `@LiquibaseDataSource` bean, else `spring.liquibase.url` (with
`spring.liquibase.user`, `password` and `driver-class-name`), else `spring.liquibase.user` on the
primary data source's URL, else the primary `DataSource`; and `spring.liquibase.default-schema`,
`liquibase-schema`, `liquibase-tablespace`, the two table names, `analytics-enabled`, `ui-service`,
`show-summary`, `show-summary-output` and `license-key`.

Settings about the application's own changelog do not apply: `contexts`, `label-filter`,
`parameters`, `rollback-file`, `tag`, `clear-checksums`, `test-rollback-on-update`.

So an application cannot filter the libraries' changesets by context or label: migratory runs every
one, including those with a `context` or `labels` attribute, whatever `spring.liquibase.contexts` and
`spring.liquibase.label-filter` say. A library leaves test data and optional tables out of its changelog.
An application that has to filter sets `migratory.enabled=false` and includes the changelogs in its
own, where its contexts and label filter apply; see [Turning It Off](turning-it-off.md).

## Rebuilding the schema on every start

`migratory.drop-first=true` makes migratory's run drop everything in the default schema of the
database it runs against first, the application's tables and the history table included. migratory
then creates the libraries' tables, and Spring Boot's run, which starts after it with an empty
history, creates the application's. Use it on development databases only, for instance in a `dev`
profile:

```yaml
migratory:
  drop-first: true
```

Only that schema is dropped: tables in other schemas, or in another database when
`spring.liquibase.url` or a `@LiquibaseDataSource` points migratory elsewhere, stay. With
`spring.liquibase.enabled=false` the application's tables are dropped and nothing builds them again.

`spring.liquibase.drop-first=true` fails startup while migratory has migrations to run: it drops
the schema when Spring Boot's run starts, which is after migratory's, so the libraries' tables would
be gone. Use `migratory.drop-first` instead. When migratory does not run, because
`migratory.enabled` is false or no migrations are declared, `migratory.drop-first` drops nothing and
logs a warning saying so; `spring.liquibase.drop-first` works as usual then.

Liquibase extensions on the class path, such as `liquibase-sessionlock`, apply to migratory's run as
to the application's.
