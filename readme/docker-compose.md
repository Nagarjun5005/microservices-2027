# Run the Microservices with Docker Compose

This guide explains how to run the Accounts, Loans, and Cards microservices together with Docker Compose. It assumes the three images have already been built and are available locally or in a container registry.

## What Compose does

Docker Compose reads one YAML file describing the services in an application. It creates and starts the containers, connects services to a network, publishes ports, and applies the other settings in the file.

```text
Compose file → Accounts container
             → Loans container
             → Cards container
```

## Prerequisites

- Docker Desktop or another Docker Engine is installed and running.
- Docker Compose is available. With Docker Desktop, check it with:

  ```bash
  docker compose version
  ```

- The image references in the Compose file exist locally or can be pulled from a registry.

## Compose file

Create `compose.yaml` in a project directory. Docker Compose also recognizes `docker-compose.yml`.

```yaml
name: ezbank-microservices

services:
  accounts:
    image: eazybytes/accounts:s4
    container_name: accounts-ms
    restart: unless-stopped
    ports:
      - "8080:8080"
    deploy:
      resources:
        limits:
          memory: 700M
    networks:
      - eazybank

  loans:
    image: eazybytes/loans:s4
    container_name: loans-ms
    restart: unless-stopped
    ports:
      - "8090:8090"
    deploy:
      resources:
        limits:
          memory: 700M
    networks:
      - eazybank

  cards:
    image: eazybytes/cards:s4
    container_name: cards-ms
    restart: unless-stopped
    ports:
      - "9000:9000"
    deploy:
      resources:
        limits:
          memory: 700M
    networks:
      - eazybank

networks:
  eazybank:
    driver: bridge
```

Replace `eazybytes` with the namespace that owns your images. Make sure the image tags and internal ports match the images and application configuration you actually use.

### What the settings mean

- `name` gives the Compose project a readable name. Keep it stable so Compose can find the resources it created later.
- `services` defines the application services. The keys `accounts`, `loans`, and `cards` are service names.
- `image` selects an existing image. This file has no `build:` entry, so Compose does not build the microservice images from source.
- `container_name` is optional and gives a container a readable name. Fixed names can limit scaling a service to multiple replicas.
- `restart: unless-stopped` restarts a service after an unexpected stop unless it was explicitly stopped.
- `ports` uses `HOST_PORT:CONTAINER_PORT`. For example, `8080:8080` publishes host port 8080 and forwards traffic to port 8080 inside the Accounts container.
- `deploy.resources.limits.memory` sets a memory limit when supported by the Compose implementation and runtime. Verify the effective limit in your environment.
- `networks` attaches services to the named network.

YAML indentation defines the structure. Keep each setting indented under the correct service.

## Start the services

Run commands from the directory containing `compose.yaml` or `docker-compose.yml`:

```bash
docker compose up -d
```

Compose creates and starts the services in the background. If a referenced image is missing locally, Compose can pull it from the registry. Check the result:

```bash
docker compose ps
docker compose logs -f
```

Open the service endpoints configured by your applications:

| Service | Example local address |
| --- | --- |
| Accounts | `http://localhost:8080/<api-path>` |
| Loans | `http://localhost:8090/<api-path>` |
| Cards | `http://localhost:9000/<api-path>` |

Replace `<api-path>` with an endpoint provided by the relevant microservice.

If the Compose file is in another directory or has a different name, specify it with `-f`:

```bash
docker compose -f path/to/compose.yaml up -d
```

## Compose networking

Compose connects services to the `eazybank` bridge network. Containers on a shared Compose network can reach one another using service names as hostnames. For example, the Accounts container can use `loans` as the hostname when connecting to the Loans service.

Use each service's **container port** for service-to-service traffic. Published host ports are for clients on the host machine. For example:

```text
From the host:       localhost:8090
From accounts:       loans:8090
```

The service must also be configured to listen on the corresponding container port.

## Stop, start, and remove services

```bash
docker compose stop
```

Stops the containers but keeps them. Start those existing containers again with:

```bash
docker compose start
```

To stop and remove the Compose containers and its project network:

```bash
docker compose down
```

`down` does not normally remove the images. Named volumes are kept unless you explicitly request their removal.

### Up vs. start

- `docker compose up -d` makes sure the services described in the file are created and running. It can create containers or recreate them when their configuration or image changes.
- `docker compose start` only starts containers that already exist and are stopped.
- `docker compose stop` stops existing containers without removing them.
- `docker compose down` removes the project containers and network.

## Configuration changes and new application images

There are two different kinds of changes:

### Compose settings changed

Changes such as port mappings or environment variables are container configuration. Run:

```bash
docker compose up -d
```

Compose applies the changed service configuration and recreates affected containers when needed.

### Application code or packaged configuration changed

If the change is inside the Spring Boot app or in a file packaged into its JAR, rebuild the JAR and image first. Then ensure the new image is available where Compose runs and run `docker compose up -d`.

For a Dockerfile-built service, the process could look like this from the service's build directory:

```bash
mvn clean package
docker build -t eazybytes/accounts:s5 .
```

Update the Compose `image:` tag to `eazybytes/accounts:s5`, then run `docker compose up -d`.

If an updated image was pushed to a registry using an existing tag and you want to fetch it explicitly:

```bash
docker compose pull accounts
docker compose up -d
```

Use distinct tags for new builds when possible. Reusing a tag can make it less clear which exact image a deployment is running.

## Troubleshooting checklist

- Confirm Docker is running: `docker version`.
- Check Compose services: `docker compose ps`.
- Read service logs: `docker compose logs accounts` (or `loans` / `cards`).
- Confirm each image name and tag matches a local image or registry repository.
- Check that host ports are not already in use.
- Check that the application listens on the container port shown after the colon in `ports`.
- Validate YAML indentation and service names.

## Quick command reference

| Command | Purpose |
| --- | --- |
| `docker compose version` | Show the installed Compose version |
| `docker compose up -d` | Create/start services in the background |
| `docker compose ps` | Show service status |
| `docker compose logs -f` | Follow logs from all services |
| `docker compose logs -f accounts` | Follow one service's logs |
| `docker compose pull` | Pull referenced images from their registry |
| `docker compose stop` | Stop containers and keep them |
| `docker compose start` | Start existing stopped containers |
| `docker compose down` | Remove project containers and network |

## Remember

Compose is the run-and-connect description for a multi-container application. The images contain the applications; the Compose file tells Docker which images to run, how to configure them, and how their containers connect.
