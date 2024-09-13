# Special Data Types

## Entity Identifier

An entity identifier is a special string that uniquely identifies a given identifier for an entity.

The entity identifier always follows the form `<EntityName>:<Identifier>`

Where:

- `<EntityName>` is the PascalCase representation of the entity name from the service specification.
- `<Identifier>` it the unique identifier of the entity. This is usually a UUID if the id is system managed or the natural identifier defined as
  the `id` property in the entity schema (e.g. NPI for a physician or facility)

**Example:**

```
# A tenant
Tenant:304dea61-a0c4-4f3c-a770-c0e6368d0d18
# A user
User:4055036a-2527-4aa4-956f-a8ade1e2ffcd
# A physician
Physician:576498574
```

## Table Key

A table key is a composition key comprised of one or more `Entity Identifiers`. The ordering of the keys represents the ancestral hierarchy of
ownership. Each Table Key is separated by the `|` delimiter.

**Example:**

```
# A note, that is owned by a user within a given tenant.
Tenant:304dea61-a0c4-4f3c-a770-c0e6368d0d18|User:4055036a-2527-4aa4-956f-a8ade1e2ffcd|Note:db0a633a-7540-4f14-aff4-6ecd6c1d324a
```

# DynamoDB Columns

## System Columns

### Keys

#### Partition Key (pk)

The partition key, called `pk` always represents the unique id of the collection the item belongs to. This is always a `Table Key`.

The partition key is influenced by the `ownership` tag of the entity in the service spec, either `global`, `tenant`, or `user`.

The partition key is also influence by `composition` relationships with other entities that create `parent-child` type relationships (either `1:1`
or `1:*`)

The table key always starts with the ownership keys and is then followed by the optional parent keys.

##### Global Ownership

Entities with `ownership: global` always start with the constant `Global:*`

##### Tenant Ownership

Entities with `ownership: tenant` always start with `Tenant:<tenantId>`

Where:

- `tenantId` is the unique identifier for the tenant

##### User Ownership

Entities with `ownership: user` always start with `Tenant:<tenantId>|User:<userId>`

Where:

- `tenantId` is the unique identifier for the tenant
- `userId` is the unique identifier for the user

#### Sort Key (sk)

The sort key, called `sk` always represents the unique id of the item. This is always a `Entity Identifer`.

### Ancestral Identifiers

The identifiers included in the partition key are also stored as string properties in the dynamoDB table. This is done for two reasons:

1. Parent identifiers are implicitly added to all entities during service generation, as such this makes deserialization of entities out of the table
   easier to manage.
2. Entities can be synced into OLAP data stores which may which to join on the parent identifiers, this makes the OLAP sync easier to manage.

The ancestral identifier columns always follow the format `<entity>Id`, where `<entity>` is the camelCase representation of the entity name.

### Item Identifiers

Every entity always has an `id` property. This is the unique identifier of the item within its parent collection.

If no `id` property is specified in the entity schema, then a default UUID property is added and the system will automatically generate a new random
UUID when the item is created.

If a `id` property is specified in the entity schema, then the caller is expected to supply the id value during create calls and this value is used as
the natural identifier for the entity (i.e. the system will not generate a random value).

*Note - Technically any UUID can be used here (i.e. any version of a UUID). When the system generates a new UUID it always uses version `4` (random)
; however, migration scripts can use any version they wish, including version `3` or `5` (namespace name-based), which are recommended when converting
legacy integer ids into UUIDs*

### Mutation Timestamps

There are three mutation timestamps that are included in the table `createdAt`, `updatedAt`, `deletedAt`. The first two (`createdAt` and `updatedAt`)
are required properties, the third (`deletedAt`) is optional.

These are stored as `ZonedDateTime` strings.

- `createdAt` - is set once when the entity is created
- `updatedAt` - is set whenever the entity is created or updated
- `deletedAt` - is set when the entity is deleted (soft-delete)

## Entity Columns

Each property in the entity has a column in the DynamoDB table. The data type of the column matches the data type in the entity schema definition: (so
a string is a string, a boolean is a bool, a number is a number, etc.).

The column names are always represented as camelCase (or lower camel case to those unaware that upper camel case is called PascalCase).

Each root property in the schema gets a column in the dynamoDB table.  The type of the value depends on the entity schema for that property.
Scalars becomes the equivalent type (string, boolean, number, etc.). Arrays become ??? and objects become Maps in Dynamo.

## Full example

Assume we have the following entity called `notification`:

```yaml
type: object
ownership: user
required:
  - "type"
  - "message"
  - "data"
properties:
  type:
    type: string
  message:
    type: string
  data:
    type: object
```

this would be stored in DynamoDB as:

<table>
  <thead>
    <tr>
      <th colspan="2">Property</th>
      <th>Value</th>
      <th>Type</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <th rowspan="2">Keys</th>
      <td><b>pk</b></td>
      <td><code>Tenant:304dea61-a0c4-4f3c-a770-c0e6368d0d18&#124;User:4055036a-2527-4aa4-956f-a8ade1e2ffcd</code></td>
      <td><b>String</b></td>
    </tr>
    <tr>
      <td><b>sk</b></td>
      <td><code>Notification:2380d9ea-35d4-467f-9620-9f40aeabcb69</code></td>
      <td><b>String</b></td>
    </tr>
    <tr>
      <th rowspan="2">Ancestral Identifiers</th>
      <td><b>tenantId</b></td>
      <td><code>304dea61-a0c4-4f3c-a770-c0e6368d0d18</code></td>
      <td><b>String</b></td>
    </tr>
    <tr>
      <td><b>userId</b></td>
      <td><code>4055036a-2527-4aa4-956f-a8ade1e2ffcd</code></td>
      <td><b>String</b></td>
    </tr>
    <tr>
      <th>Item Identifier</th>
      <td><b>id</b></td>
      <td><code>2380d9ea-35d4-467f-9620-9f40aeabcb69</code></td>
      <td><b>String</b></td>
    </tr>
    <tr>
      <th rowspan="3">Entity Columns</th>
      <td><b>type</b></td>
      <td>reminder</td>
      <td><b>String</b></td>
    </tr>
    <tr>
      <td><b>message</b></td>
      <td>Don't forget to contact your friend</td>
      <td><b>String</b></td>
    </tr>
    <tr>
      <td><b>data</b></td>
      <td>...</td>
      <td><b>Map</b></td>
    </tr>
    <tr>
      <th rowspan="2">Mutation Timestamps</th>
      <td><b>createdAt</b></td>
      <td>2024-09-11T19:26:10.386918842Z</td>
      <td><b>String</b></td>
    </tr>
    <tr>
      <td><b>updatedAt</b></td>
      <td>2024-09-11T19:26:10.386918842Z</td>
      <td><b>String</b></td>
    </tr>
  </tbody>
</table>
