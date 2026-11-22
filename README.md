# echo

A tiny [Javalin](https://javalin.io/) HTTP server that answers every request on every
path/method and returns the full request details and headers as JSON.

## Build

Requires JDK 27 and Maven.

```bash
mvn package
```

## Build and push a Docker image

With Docker running, log in to your target registry and pass the image name to
`build.sh`:

```bash
docker login ghcr.io
./build.sh ghcr.io/paulograbin/echo:latest
```

Replace the example with your repository and tag. The script compiles the app
inside Docker, then pushes the image only after a successful build. No local JDK
or Maven installation is needed. It works from any working directory and builds
for Docker's default platform; set `DOCKER_DEFAULT_PLATFORM=linux/amd64` when
targeting an x86 server from an ARM machine.

## Run

```bash
java -jar target/echo.jar          # listens on :7000
java -jar target/echo.jar 8080     # custom port (arg)
PORT=8080 java -jar target/echo.jar # custom port (env)
```

## Example

```bash
curl -s "http://localhost:7000/hello?name=paulo" -H "X-Demo: yes"
```

```json
{
  "method": "GET",
  "path": "/hello",
  "fullUrl": "http://localhost:7000/hello?name=paulo",
  "protocol": "HTTP/1.1",
  "scheme": "http",
  "host": "localhost:7000",
  "port": 7000,
  "remoteIp": "127.0.0.1",
  "contentType": null,
  "contentLength": -1,
  "queryString": "name=paulo",
  "headers": { "Accept": "*/*", "User-Agent": "curl/8.x", "Host": "localhost:7000", "X-Demo": "yes" },
  "queryParams": { "name": "paulo" },
  "pathParams": {},
  "cookies": {},
  "body": ""
}
```

Returns the same shape for `GET/POST/PUT/PATCH/DELETE/HEAD/OPTIONS` on any path.
