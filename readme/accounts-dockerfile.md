# Accounts Microservice: Complete Dockerfile Workflow

This guide walks through packaging the Spring Boot Accounts microservice as a Docker image, starting containers from that image, checking the service, and cleaning up. It assumes the project has an `accounts/` folder containing `pom.xml` and that Dockerfile commands are run from that folder.

## The flow

```text
Spring Boot source → executable JAR → Docker image → container(s)
```

- Maven builds the application JAR.
- The Dockerfile describes how to assemble an image with Java and that JAR.
- `docker run` creates and starts a container from the image.
- Port publishing makes the service reachable from the host machine.

## 1. Prerequisites

- Docker Desktop (or another Docker Engine) is installed and running.
- Java is installed if building/running Maven locally.
- The Accounts project has its `pom.xml` and source code.

Confirm that the Docker CLI can talk to the Docker Engine:

```bash
docker version
```

The output should include client and server details. If Docker cannot connect to the server, start Docker Desktop/Engine before continuing.

## 2. Build the executable JAR

Open a terminal in the Accounts project directory (the directory containing `pom.xml`):

```bash
mvn clean package
```

`clean` removes old build output. `package` compiles and tests the project as configured, then creates the JAR under `target/`.

If Maven is not installed, use the Maven Wrapper if the project includes it:

```bash
# macOS/Linux
./mvnw clean package

# Windows PowerShell
.\mvnw.cmd clean package
```

Look in `target/` for the generated JAR. Its name is based on the Maven artifact ID and version from `pom.xml`. The Spring Boot executable JAR contains application classes and dependencies, but not the Java runtime.

You can verify the JAR starts locally (replace the filename with the actual one):

```bash
java -jar target/accounts-<version>.jar
```

Stop the app with `Ctrl+C` when done. The app's configured port is the **container port** used later; in this course example it is `8080`.

## 3. Add a Dockerfile

Create a file named exactly `Dockerfile` (no extension) in the Accounts project directory:

```dockerfile
FROM eclipse-temurin:25-jre

LABEL authors="eazybytes.com"

COPY target/accounts-*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
```

What each instruction does:

- `FROM` starts from an image that already contains the Java 25 runtime. A JRE image is sufficient to run the already-built JAR; it does not need the Java compiler.
- `LABEL` adds image metadata. Replace the example author value as appropriate.
- `COPY` copies a matching JAR from the build context into the image and names it `app.jar`.
- `ENTRYPOINT` sets the default process that runs when a container starts.

Make sure the `COPY` pattern matches the JAR produced in `target/`. If needed, use the exact filename instead, for example `COPY target/accounts-1.0.0.jar app.jar`.

## 4. Build the Docker image

From the Accounts project directory, run:

```bash
docker build -t <dockerhub-username>/accounts:s4 .
```

For example:

```bash
docker build -t eazybytes/accounts:s4 .
```

Command parts:

- `docker build` reads the Dockerfile and builds an image.
- `-t` assigns the image a repository name and tag.
- `<dockerhub-username>/accounts` is the image repository name. Use your own Docker Hub namespace if you intend to push it; a local-only image can use another name.
- `s4` is an example tag identifying the course section; tags are labels and do not have to be software versions.
- `.` makes the current Accounts directory the **build context**. The Dockerfile's `COPY` can only access files included in this context, which is why `target/` must be below this directory.

Docker reads the Dockerfile, obtains the base image if it is not already local, copies the JAR, and creates the image.

## 5. Verify and inspect the image

List local images:

```bash
docker images
```

Inspect the built image in detail:

```bash
docker image inspect eazybytes/accounts:s4
```

Replace the image reference if you used a different name. Inspection includes the entrypoint, environment, architecture, metadata, and layer information. The image contains the Java runtime inherited from its base image and the application JAR copied by the Dockerfile.

## 6. Start a container

Run in the foreground to see application logs directly:

```bash
docker run --name accounts-8080 -p 8080:8080 eazybytes/accounts:s4
```

The `-p` format is:

```text
-p HOST_PORT:CONTAINER_PORT
```

Here host port `8080` forwards to container port `8080`, where Spring Boot listens. Try the Accounts API at `http://localhost:8080/<api-path>` using the endpoint configured by the project. Pressing `Ctrl+C` stops a foreground container.

To run in the background (detached mode), use `-d`:

```bash
docker run -d --name accounts-8080 -p 8080:8080 eazybytes/accounts:s4
```

Docker prints a container ID and returns the terminal prompt. Detached mode does not disable logs.

## 7. Check status and logs

```bash
docker ps
```

Shows running containers, including their image, status, and port mappings. To include stopped containers:

```bash
docker ps -a
```

Show logs already produced:

```bash
docker logs accounts-8080
```

Follow new logs as they arrive:

```bash
docker logs -f accounts-8080
```

Press `Ctrl+C` to stop following logs; this does not stop the container.

## 8. Stop and restart a container

```bash
docker stop accounts-8080
docker start accounts-8080
```

`docker stop` stops the existing container but keeps it. `docker start` starts that same stopped container. In contrast, `docker run` creates a new container from the image.

## 9. Run another instance from the same image

Each container can listen on internal port `8080`. Give each one a different host port and a distinct name:

```bash
docker run -d --name accounts-8080 -p 8080:8080 eazybytes/accounts:s4
docker run -d --name accounts-8081 -p 8081:8080 eazybytes/accounts:s4
```

Then:

```text
http://localhost:8080 → first container:8080
http://localhost:8081 → second container:8080
```

The containers have separate network namespaces, so both can use internal port `8080`. The host ports must be distinct because the same host port cannot be published by two containers at once. This is the basic building block of horizontal scaling. Production systems usually put a load balancer or orchestrator in front to distribute traffic.

## 10. Remove containers when finished

Stop containers if they are still running, then remove them:

```bash
docker stop accounts-8080 accounts-8081
docker rm accounts-8080 accounts-8081
```

If one of those containers does not exist, omit its name from the command. Removing a container does not remove its image. The image can be removed separately when no longer needed:

```bash
docker rmi eazybytes/accounts:s4
```

## Command summary

| Command | Purpose |
| --- | --- |
| `mvn clean package` | Build the executable JAR |
| `docker version` | Check Docker CLI/Engine connectivity |
| `docker build -t name:tag .` | Build and tag an image from the current context |
| `docker images` | List local images |
| `docker image inspect name:tag` | View image configuration and metadata |
| `docker run -d --name NAME -p HOST:CONTAINER IMAGE` | Create and start a named container in the background |
| `docker ps` / `docker ps -a` | List running / all containers |
| `docker logs NAME` / `docker logs -f NAME` | Show / follow container logs |
| `docker stop NAME` | Stop a container |
| `docker start NAME` | Start an existing stopped container |
| `docker rm NAME` | Remove a stopped container |
| `docker rmi IMAGE` | Remove a local image |

## Main points to remember

1. Build the JAR before building the image, because the Dockerfile copies it from `target/`.
2. The Dockerfile describes an image; building the image does not start a container.
3. An image is a reusable template. Each `docker run` creates a new container instance.
4. Port mappings are written `HOST_PORT:CONTAINER_PORT`.
5. `docker run` creates; `docker start` restarts an existing container.
