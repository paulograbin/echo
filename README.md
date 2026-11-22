# echo

A tiny [Javalin](https://javalin.io/) HTTP server that answers every request on every
path/method and returns the full request details and headers as JSON.

## Build

```bash
mvn package
```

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
