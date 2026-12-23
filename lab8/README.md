# Java client-server collection manager

A desktop app where several users work with one shared collection of records. The server keeps the data in PostgreSQL, and the client talks to it over UDP.

I built it in my first year at ITMO University. It started as a console program and grew over four labs: files, then a network layer, then a database with accounts, then a desktop interface.

![Table view](docs/table.png)

![Canvas view](docs/visual.png)

## What it does

- Users log in or register from the desktop client.
- Everyone sees all records. Only the owner can edit or delete a record.
- The table can be sorted by any column and filtered while typing.
- The canvas draws each record at its coordinates and gives each user their own colour. Clicking a record opens it for editing.
- The interface switches between English, Russian, Turkish and Danish without a restart.
- The client asks the server for changes every 1.5 seconds.

## How it works

- The server receives UDP packets in one loop and uses two fixed thread pools: one runs commands, one sends replies.
- The client uses a non-blocking `DatagramChannel` and gives up after 3 seconds without a reply.
- Reads use the collection in memory. Writes go to PostgreSQL first, and memory changes only if the database accepted them.

## Run it

You need JDK 17 or newer, PostgreSQL and the PostgreSQL JDBC driver (`postgresql.jar`).

```bash
psql -d studs -f db/schema.sql

javac -encoding UTF-8 -d out $(find src -name '*.java')

export DB_URL=jdbc:postgresql://localhost:5432/studs
export DB_USER=your_user
export DB_PASSWORD=your_password
java -cp out:postgresql.jar server.ServerMain

# in a second terminal
java -cp out client.GuiMain
```

On Windows, use `;` in the classpath where Linux uses `:`.

## Known limits

- Passwords are hashed with SHA-1 because the assignment required it. It is not a safe choice for a real product.
- One reply must fit in one UDP packet (about 64 KB), so very large collections will not load.
- There are no automated tests yet.
