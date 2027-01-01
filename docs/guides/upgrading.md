# Upgrading

Each release that changes what a library or an application has to do gets a section here, with the
steps to upgrade.

## 0.1.0

The first release.

### Moving a library onto migratory

A library that ran its own Liquibase, or asked applications to include its changelog:

1. Depend on `migratory-spring-boot-starter`.
2. Add `META-INF/migratory.properties` naming the library's existing changelog, at its existing
   path, with `after` for the libraries whose tables it references.
3. Remove the library's own runner.
4. Tell applications to remove their include of the library's changelog.

An existing database runs nothing again when the library's changesets are already in the history table
migratory uses: the application's, `DATABASECHANGELOG` unless `spring.liquibase.database-change-log-table`
names another. That is so when applications included the changelog, and when the library's own runner
used the same table.

#### When the library's runner had its own history table

migratory does not read that table, so it would run every changeset again and fail on the first table
that already exists. Copy the history before the first start with migratory, with the application
stopped. For a library whose history was in `orders_changelog` (PostgreSQL):

```sql
-- once per existing database, before the first start with migratory
INSERT INTO databasechangelog
    (id, author, filename, dateexecuted, orderexecuted, exectype, md5sum, description, comments,
     tag, liquibase, contexts, labels, deployment_id)
SELECT id, author, filename, dateexecuted, orderexecuted, exectype, md5sum, description, comments,
       tag, liquibase, contexts, labels, deployment_id
FROM orders_changelog;
```

If the database has no `databasechangelog` table, because the application never ran Liquibase, rename
the library's table instead: `ALTER TABLE orders_changelog RENAME TO databasechangelog;`. Try it on a
copy of a real database first.
