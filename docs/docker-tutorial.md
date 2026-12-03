# Docker Tutorial — Employee Management Service

A beginner-friendly, step-by-step guide to running this Spring Boot service in Docker.

**Progress:** Step 1 ✅ · Step 2 ✅ · Step 3 ✅ · Step 4 ⏭ next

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
4. Replace all of that with Docker Compose
5. Volumes: how data survives restarts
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

---

## ⏭ Next time: Step 4

Replace all those long `docker run` commands with **Docker Compose**: one file
(`docker-compose.yml`) and one command (`docker compose up`) that builds the app, starts MySQL, creates
the network and wires everything together.
