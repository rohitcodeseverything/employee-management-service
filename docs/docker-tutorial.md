# Docker Tutorial — Employee Management Service

A beginner-friendly, step-by-step guide to running this Spring Boot service in Docker.

**Progress:** Step 1 ✅ · Step 2 ✅ · Step 3 ✅ · Step 4 ✅ · Step 5 ✅ · Step 6 ⏭ next

---

## The big picture

**The problem:** the app runs on *your* laptop because your laptop has Java 25, MySQL, the right
settings, and so on. Give the code to a friend and it may not work, because their machine is
different. That's the "works on my machine" problem.

**Docker's idea:** pack the app *together with everything it needs* into one box, and that box
runs the same way on any computer that has Docker.

Think of it like **LEGO**:

| Docker word | LEGO version | In this project |
|---|---|---|
| **Dockerfile** | The **instruction booklet** | `employee-management/Dockerfile` |
| **Image** | The **finished model** on the shelf. You can't change it. | `employee-management:0.0.1` |
| **Container** | A model you **take off the shelf and play with**. You can play with several copies of the same model. | The running app |
| **Docker Compose** | A **play-set plan**: "put the app *and* the database on the table and connect them" | `docker-compose.yml` |
| **Volume** | A **toy box** that keeps your stuff safe when the models are put away | `mysql-data` (database files) |

What we end up with is **two boxes that talk to each other**:

```
 ┌───────────────────┐        ┌───────────────────┐
 │  📦 app container │ ─────▶ │ 📦 mysql container│
 │  Spring Boot      │  talks │  MySQL 8.4        │
 │  port 8080        │   to   │  port 3306        │──▶ 🧰 volume (data saved here)
 └───────────────────┘        └───────────────────┘
          ▲
          │ you call http://localhost:8080
        🧑 you (curl / Postman)
```

### Tutorial plan

1. **Build an image** from the Dockerfile ✅
2. **Run a container** from that image ✅
3. Start a database container and connect the two by hand ✅
4. Replace all of that with Docker Compose ✅
5. Volumes: how data survives restarts ✅
6. Everyday commands: logs, stop, clean up

### Files in this repo

| File | Purpose |
|---|---|
| `employee-management/Dockerfile` | Two-stage build: Maven + JDK 25 compiles the app, then a slim JRE 25 image runs it as a non-root user |
| `employee-management/.dockerignore` | Keeps `target/`, `.idea/` and similar folders out of the build |
| `docker-compose.yml` | Runs MySQL 8.4 and the app together |
| `docker/mysql/init/01-security-schema.sql` | Creates the Spring Security `users` / `authorities` tables and test users, the first time the database starts empty |

---

## Step 0: Clean the table

If anything from Compose is still running, stop it so you start fresh:

```bash
docker compose down
```

> ⚠️ `docker-compose.yml` maps MySQL to host port `3306`. If MySQL is **also** running on your
> Mac, both will fight over port 3306 and the container won't start. Ports are covered in Step 3.

---

## Step 1: Build your first image

### Read the instruction booklet

Open `employee-management/Dockerfile`. It has **two stages**, like a kitchen and a lunchbox.

**Stage 1, the kitchen** (`FROM maven:3.9-eclipse-temurin-25 AS build`)
Here we *cook*. This stage has Maven and the full JDK, everything needed to turn `.java` files
into a `.jar`.

```dockerfile
COPY pom.xml .                       # bring the recipe list in
RUN mvn dependency:go-offline        # buy all the ingredients (download libraries)
COPY src ./src                       # bring in your code
RUN mvn package -DskipTests          # cook! → produces app.jar
```

> 💡 **Why copy `pom.xml` before `src`?** Docker remembers each step (the *layer cache*). If you
> change only Java code, Docker sees `pom.xml` didn't change and **skips re-downloading
> libraries**, which makes rebuilds fast.

**Stage 2, the lunchbox** (`FROM eclipse-temurin:25-jre`)
Take *only the cooked food* (the compiled app) and leave the messy kitchen (Maven, source code,
the JDK) behind. The final image is smaller and safer.

```dockerfile
USER spring:spring        # don't run as the all-powerful "root" user (safety)
COPY --from=build ...     # copy the cooked app out of the kitchen
EXPOSE 8080               # a note saying "this app listens on 8080"
ENTRYPOINT ["java", ...]  # what to do when the box is opened: start the app
```

### 🛠 Build it

```bash
cd employee-management
docker build -t my-first-image:1.0 .
```

- `docker build`: follow the instruction booklet.
- `-t my-first-image:1.0`: give the result a **name** (`my-first-image`) and a **tag** (`1.0`, like
  a version number).
- `.`: "the booklet and the files are *here*." This is the **build context**. `.dockerignore`
  lists what *not* to send.

Check your shelf:

```bash
docker images
```

You should see `my-first-image` with tag `1.0`. 🎉

### 🧪 Mini experiment

Run the same build command **again**. It finishes almost instantly and many lines say `CACHED`.
That's the layer cache at work.

---

## Step 2: Run your image as a container

The image is the model on the shelf. Now we take it off the shelf and play with it, which means
running a **container**.

### 🛠 Try 1: just run it

```bash
docker run --name ems -p 8080:8080 my-first-image:1.0
```

- `docker run`: start a container from an image.
- `--name ems`: give the container a nickname. Without one, Docker invents a name like
  `happy_einstein`.
- `-p 8080:8080`: **port mapping**, written as `HOST:CONTAINER`. The container is a closed box, and
  this cuts a hole in it: "when someone knocks on my Mac's door 8080, pass it to the box's door 8080."

**The app crashes** 💥 with a database error such as `Communications link failure`.
That's expected, and it teaches the most important Docker networking lesson:

> 🏠 **Inside a container, `localhost` means *the container itself*, not your Mac.**

`application.properties` says `jdbc:mysql://localhost:3306/employeedb`. From inside the box,
"localhost" is the box, and there's no MySQL in the box.

```
 ┌─────────────── your Mac ───────────────┐
 │                                        │
 │   🐬 MySQL :3306   (maybe running)     │
 │                                        │
 │   ┌──── 📦 container ────┐             │
 │   │ app looks for        │             │
 │   │ localhost:3306 → ❌  │ nothing here│
 │   └──────────────────────┘             │
 └────────────────────────────────────────┘
```

### 🛠 Inspect the crashed container

The container stopped, but it still exists, like a broken toy that's still on the table.

```bash
docker ps        # running containers: ems is NOT here
docker ps -a     # ALL containers, including stopped: ems shows "Exited"
docker logs ems  # read what it said before it died
```

`docker logs` is your best friend when something goes wrong.

You can't reuse the name while the old container exists, so remove it:

```bash
docker rm ems
```

### 🛠 Try 2: point the app at your Mac

Docker Desktop gives containers a special address meaning "the Mac I'm running on":
**`host.docker.internal`**.

You can change a setting **without rebuilding the image** by using an environment variable. Spring
Boot turns `SPRING_DATASOURCE_URL` into `spring.datasource.url`, which overrides
`application.properties`.

*Only if MySQL is running locally on your Mac with the `employeedb` database:*

```bash
docker run -d --name ems -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/employeedb \
  my-first-image:1.0
```

- `-d`: **detached**. Run in the background and give the terminal back.
- `-e NAME=value`: set an **environment variable** inside the container.

Check it:

```bash
docker ps              # ems should be "Up"
docker logs -f ems     # -f = follow live; look for "Started EmployeeManagementApplication"
                       # Ctrl+C stops following (the app keeps running)
```

Call the API with a user from **your local** MySQL:

```bash
curl -u <your-user>:<your-password> http://localhost:8080/api/v1/employees
```

```
 ┌─────────────── your Mac ───────────────┐
 │  🐬 MySQL :3306  ◀──────────┐          │
 │                             │ host.docker.internal
 │   ┌──── 📦 container ────┐  │          │
 │   │ app ─────────────────┼──┘          │
 │   └─────────▲────────────┘             │
 │             │ -p 8080:8080              │
 │  🧑 curl localhost:8080                 │
 └────────────────────────────────────────┘
```

> No local MySQL? Skip Try 2. Step 3 puts MySQL in its own container.

### 🛠 Clean up

```bash
docker stop ems   # stop it politely
docker rm ems     # delete the container (the image stays on the shelf!)
```

---

## Step 3: Two containers, connected by hand

Last time the app crashed because it looked for MySQL at `localhost`, which inside the box means the
box itself. Now MySQL gets **its own box**, and we teach the two boxes to find each other.

### The idea: a Docker network

Docker can build a **private neighborhood** (a *network*) for containers. Inside it, every
container can reach the others **by name**, like kids on the same street who know each other's names.

```
          🏘  network: ems-net
 ┌──────────────────────────────────────┐
 │  📦 ems (app)  ──── "mysql:3306" ──▶ 📦 mysql │
 └───────▲──────────────────────────────┘
         │ -p 8080:8080  (only the app gets a door to the outside)
       🧑 you
```

The app's database address changes from `localhost` to **`mysql`**, the name of the other
container. Docker translates the name into the right address.

### 🛠 Before you start

```bash
docker ps -a                # look for leftovers
docker compose down         # if the compose stack is still up (run from the repo root)
docker rm -f ems            # only if an old "ems" exists
```

### 🛠 Part A: Make the network

```bash
docker network create ems-net
docker network ls           # ems-net should appear
```

### 🛠 Part B: Start MySQL

Run from the **repo root** (the folder containing `docker/` and `docker-compose.yml`), because the
command uses `$(pwd)`:

```bash
docker run -d --name mysql --network ems-net \
  -e MYSQL_ROOT_PASSWORD=rootpass \
  -e MYSQL_DATABASE=employeedb \
  -e MYSQL_USER=empuser \
  -e MYSQL_PASSWORD=emppass \
  -v "$(pwd)/docker/mysql/init:/docker-entrypoint-initdb.d:ro" \
  mysql:8.4
```

- `--network ems-net`: move this container into our neighborhood.
- `--name mysql`: its name on the street. **The app will use this name.**
- `-e MYSQL_...`: settings the MySQL image reads on first start. It creates the database
  `employeedb` and the user `empuser`.
- `-v host_folder:container_folder`: a **bind mount** that shares a folder from your Mac into the
  box. MySQL runs every `.sql` file in `/docker-entrypoint-initdb.d` on first start, which creates
  the `users` / `authorities` tables and the test users `john`, `mary` and `susan`.
- `mysql:8.4` is an image **somebody else already built**. Docker *pulled* it from Docker Hub, so we
  needed no Dockerfile.
- There's no `-p`. Only the app needs MySQL and it's on the same street, so no door to the outside. 🔒

MySQL needs about 15–30 seconds to wake up:

```bash
docker logs -f mysql        # wait for "ready for connections" with "port: 3306"; Ctrl+C to leave
```

(Wait for the *second* such line. MySQL restarts itself once during first-time setup.)

### 🛠 Part C: Start the app on the same street

```bash
docker run -d --name ems --network ems-net -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/employeedb \
  -e SPRING_DATASOURCE_USERNAME=empuser \
  -e SPRING_DATASOURCE_PASSWORD=emppass \
  my-first-image:1.0

docker logs -f ems          # look for "Started EmployeeManagementApplication"
```

The URL is `jdbc:mysql://`**`mysql`**`:3306/employeedb`. That's the container name, not `localhost` and
not `host.docker.internal`. 🎯

### 🧪 Part D: Prove it works

```bash
# Read (john is an EMPLOYEE)
curl -u john:test123 http://localhost:8080/api/v1/employees

# Create an employee (mary is a MANAGER)
curl -u mary:test123 -X POST http://localhost:8080/api/v1/employees \
  -H "Content-Type: application/json" \
  -d '{"type":"DEVELOPER","name":"Asha Rao","department":"ENGINEERING","baseSalary":85000,"hireDate":"2026-12-03","status":"ACTIVE","primaryLanguage":"Java"}'
```

Peek **inside the MySQL box** with `docker exec`, which runs a command inside a running container:

```bash
docker exec -it mysql mysql -uempuser -pemppass employeedb -e "SELECT id, name, department FROM employee;"
```

You should see Asha: your data followed through all three layers (you → app container → database container).

### 🧪 Mini experiments
1. **See the neighborhood:** `docker network inspect ems-net` lists both containers and their addresses.
2. **Break it on purpose:** `docker stop mysql`, then call the API. It errors because the app lost its
   database. `docker start mysql` brings it back.

### 🛠 Clean up

```bash
docker rm -f ems mysql      # -f = stop and remove in one go
docker network rm ems-net
```

> ⚠️ **Teaser for Step 5:** MySQL had no *volume*, so when the container was removed, **Asha
> disappeared with it**. Containers forget everything when they're deleted. Volumes fix that.

---

## Step 4: Docker Compose

In Step 3 you typed several long commands (network, MySQL, app) and had to remember the order.
**Compose** lets you write all of that **once, in a file** and run **one command**. Think of it as a
play-set plan: "put these two models on the table, connect them, and start them in the right order."

### 🔍 Read it: every `docker run` flag has a home in `docker-compose.yml`

| In Step 3 you typed… | In the compose file it's… |
|---|---|
| `docker network create ems-net` | **nothing!** Compose makes a network automatically |
| `--name mysql` | the service name `mysql:` (also its name on the street) |
| `mysql:8.4` | `image: mysql:8.4` |
| `-e MYSQL_DATABASE=...` | `environment:` list |
| `-v ...:/docker-entrypoint-initdb.d:ro` | `volumes:` list |
| `-p 8080:8080` | `ports:` list |
| `docker build -t my-first-image:1.0 .` | `build: ./employee-management` |
| `--network ems-net` | **nothing!** all services share the network by default |

Two parts are new:

**1. `healthcheck` on `mysql`**: every 5 seconds Docker asks MySQL "are you awake?" In Step 3 you
watched the logs for "ready for connections". This does the waiting for you.

**2. `depends_on` with `condition: service_healthy` on `app`**: "don't start the app until MySQL
answers *healthy*." Without it the app starts too early and crashes, like arriving at a party before
the host has opened the door.

```
 docker compose up
        │
        ├─▶ creates network + volume
        ├─▶ starts 🐬 mysql ──(checks every 5s)──▶ healthy ✅
        └─▶ builds 📦 app image ─────────────────────▶ then starts the app
```

### ⚠️ Check the port first

The compose file publishes MySQL on host port **3306**. If another MySQL (a local install or an
old container) is *running* on 3306, Compose fails with `port is already allocated`. Check with
`docker ps`. If it's taken, change that line to `"3307:3306"`.

Also remove Step 3 leftovers:

```bash
docker rm -f ems mysql 2>/dev/null
docker network rm ems-net 2>/dev/null
```

### 🛠 One command

From the **repo root**:

```bash
docker compose up -d --build
```

- `up`: create and start everything in the file.
- `-d`: in the background.
- `--build`: rebuild the app image first (the cache keeps this fast).

```bash
docker compose ps            # mysql should say "healthy"
docker compose logs -f app   # follow the app's logs; Ctrl+C to leave
curl -u john:test123 http://localhost:8080/api/v1/employees
```

### 🧪 Mini experiments
1. **See what Compose made for you:** `docker network ls` and `docker volume ls` show a network
   `employee-management-service_default` and a volume `employee-management-service_mysql-data`. You
   didn't create either one.
2. **Restart one service:** `docker compose restart app`
3. **Stop everything:** `docker compose down` removes the containers and network, but **not the
   volume** (a hint for Step 5).

---

## Step 5: Volumes, a toy box that survives

### The problem (you saw it in Step 3)
A container's own storage is like **drawing on a whiteboard inside the box**. Throw the box away and
the drawing goes too.

### The fix: a volume
A **volume** is a **toy box that lives outside the container**, managed by Docker. The container just
plugs into it:

```
 📦 mysql container  ──plugged into──▶  🧰 volume "mysql-data"
   (can be deleted)                       (stays safe on your disk)
   MySQL writes to /var/lib/mysql  ───────▶ files actually live in the volume
```

Delete the container, make a new one, plug it into the same toy box, and **the data is still there**.

### 🔍 Two kinds of sharing in our compose file

```yaml
services:
  mysql:
    volumes:
      - mysql-data:/var/lib/mysql                            # named volume (the toy box)
      - ./docker/mysql/init:/docker-entrypoint-initdb.d:ro   # bind mount (a shared folder)
volumes:
  mysql-data:                                                # declares the toy box
```

| | **Named volume** | **Bind mount** |
|---|---|---|
| Looks like | `mysql-data:/var/lib/mysql` | `./docker/mysql/init:/docker-...` |
| Where's the data? | Docker decides and manages it | A folder **you** pick on your Mac |
| Good for | Database files, data you want kept | Sharing your own files in (like our SQL script) |

### 🕵️ The trap: the app was wiping the data itself

`EmployeeManagementApplication` has a `CommandLineRunner` that runs **on every app start**: it calls
`deleteAll()` and then re-creates four sample employees. So even though the volume kept the database
files, the *app* erased the employees each time it started, and "data survives" looked false.

The fix is a switch. The runner now has
`@ConditionalOnProperty(name = "ems.seed.enabled", matchIfMissing = true)`:

- **On by default.** Running from IntelliJ behaves exactly as before.
- `docker-compose.yml` sets `EMS_SEED_ENABLED: "false"` for the app, so containers keep their data.
- Want the sample employees back in Docker? Set it to `"true"` and run `docker compose up -d`.

> 💡 **Lesson:** a volume only *keeps* data. If your own code deletes it on startup, Docker can't help.
> Always check what your app does at boot.

### 🛠 Experiment 1: data survives `down`

Start clean so no leftovers confuse the test, then rebuild (the code changed):

```bash
docker compose down -v
docker compose up -d --build
```

Wait until `docker compose ps` shows mysql **healthy** and the app is up. The employee list starts
empty (`[]`). Create one:

```bash
curl -u mary:test123 -X POST http://localhost:8080/api/v1/employees \
  -H "Content-Type: application/json" \
  -d '{"type":"DEVELOPER","name":"Asha Rao","department":"ENGINEERING","baseSalary":85000,"hireDate":"2026-12-07","status":"ACTIVE","primaryLanguage":"Java"}'
```

Note the `id`, then **destroy the containers** and bring everything back:

```bash
docker compose down
docker ps -a                # the mysql and app containers are gone
docker compose up -d
curl -u john:test123 http://localhost:8080/api/v1/employees
```

**The employee is still there with the same `id`.** 🎉 The containers were brand new, but the toy
box was the same one.

### 🛠 Experiment 2: look at the toy box

```bash
docker volume ls
docker volume inspect employee-management-service_mysql-data
```

Compose puts the project (folder) name in front. `Mountpoint` is where Docker keeps it. On a Mac that
path is inside Docker's hidden Linux VM, which is normal.

### 🛠 Experiment 3: delete the toy box on purpose

```bash
docker compose down -v      # -v = also delete volumes
docker compose up -d
curl -u john:test123 http://localhost:8080/api/v1/employees
```

Now the list is **empty**: the toy box was thrown away. But `john` still logs in, because the init
script ran again on the fresh, empty database.

> ⚠️ **Remember**
> - `docker compose down` **keeps** your data. `docker compose down -v` **erases** it.
> - The init script (`/docker-entrypoint-initdb.d`) runs **only when the volume is empty**. If you edit
>   `01-security-schema.sql`, run `down -v` so MySQL runs it again.

---

## 📝 Cheat sheet so far

| Command | Meaning |
|---|---|
| `docker build -t name:tag .` | Build an image from the Dockerfile in this folder |
| `docker images` | List images on the shelf |
| `docker run --name X -p H:C image` | Start a container |
| `-d` | Run in background |
| `-e KEY=value` | Pass a setting in |
| `docker ps` / `docker ps -a` | List running / all containers |
| `docker logs [-f] X` | Read (or follow) a container's output |
| `docker stop X` / `docker rm X` | Stop / delete a container |
| `docker network create X` | Make a private neighborhood |
| `--network X` | Put a container in that neighborhood |
| `-v host:container` | Share a folder or volume into a container |
| `docker exec -it X cmd` | Run a command inside a running container |
| `docker rm -f X` | Force-remove a container, even if it's running |
| `docker compose up -d --build` | Build (if needed) and start everything in the background |
| `docker compose ps` | Status of this project's containers |
| `docker compose logs -f [service]` | Follow logs |
| `docker compose restart [service]` | Restart one service |
| `docker compose down` | Stop and remove containers and the network (keeps volumes) |
| `docker compose down -v` | Same, **and delete the volumes** (data gone!) |
| `docker volume ls` / `inspect X` / `rm X` | List / inspect / delete volumes |

---

## ⏭ Next time: Step 6

Everyday commands: shell access into a container (`docker exec`), rebuilding after code changes,
checking disk usage and cleaning up (`docker system df`, `docker system prune`), and a wrap-up of
the whole tutorial.
