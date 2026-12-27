package com.paulograbin.echo;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HandlerType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    static void main(String[] args) {
        int port = resolvePort(args);

        Javalin.create(config -> {
            // One log line per request, written once the request completes.
            config.requestLogger.http((ctx, ms) ->
                    log.info("{} {}{} <- {} [{}] ({} ms) UA: {}",
                            ctx.method(), ctx.path(),
                            ctx.queryString() != null ? "?" + ctx.queryString() : "",
                            clientIp(ctx), ctx.status(), String.format("%.1f", ms),
                            ctx.userAgent() != null ? ctx.userAgent() : "-"));

            // Answer every method on every path.
            config.routes.before(ctx -> ctx.contentType("application/json"));
            for (HandlerType type : HandlerType.values()) {
                if (type.isHttpMethod()) {
                    config.routes.addHttpHandler(type, "/*", Main::echo);
                }
            }
        }).start(port);

        System.out.println("echo listening on http://localhost:" + port);
    }

    /**
     * Real client IP: the first entry of X-Forwarded-For if nonblank (the original
     * client when behind a proxy/load balancer), otherwise the direct socket IP.
     */
    private static String clientIp(Context ctx) {
        String xff = ctx.header("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            String first = xff.split(",", 2)[0].trim();
            if (!first.isBlank()) {
                return first;
            }
        }
        return ctx.ip();
    }

    /**
     * Original host: the first entry of X-Forwarded-Host if nonblank (set by a
     * proxy/load balancer), otherwise the direct Host header.
     */
    private static String host(Context ctx) {
        String xfh = ctx.header("X-Forwarded-Host");
        if (xfh != null && !xfh.isBlank()) {
            String first = xfh.split(",", 2)[0].trim();
            if (!first.isBlank()) {
                return first;
            }
        }
        return ctx.host();
    }

    private static void echo(Context ctx) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("method", ctx.method().name());
        details.put("path", ctx.path());
        details.put("fullUrl", ctx.fullUrl());
        details.put("protocol", ctx.protocol());
        details.put("scheme", ctx.scheme());
        details.put("host", host(ctx));
        details.put("port", ctx.port());
        details.put("remoteIp", clientIp(ctx));
        details.put("contentType", ctx.contentType());
        if (ctx.contentLength() >= 0) {
            details.put("contentLength", ctx.contentLength());
        }
        details.put("queryString", ctx.queryString());
        details.put("headers", mapOf(ctx.headerMap()));
        details.put("cookies", mapOf(ctx.cookieMap()));

        ctx.json(details);
    }

    private static Map<String, Object> mapOf(Map<String, String> in) {
        return new LinkedHashMap<>(in);
    }

    private static int resolvePort(String[] args) {
        if (args.length > 0) {
            try {
                int portArgument = Integer.parseInt(args[0]);
                log.info("Setting port {} from parameter", portArgument);
                return portArgument;
            } catch (NumberFormatException ignored) {
                // fall through to env / default
            }
        }
        String env = System.getenv("PORT");
        if (env != null) {
            try {
                int portEnvironment = Integer.parseInt(env);
                log.info("Setting port {} from environment variable", portEnvironment);
                return portEnvironment;
            } catch (NumberFormatException ignored) {
                // fall through to default
            }
        }

        log.info("Setting default port 7000");
        return 7000;
    }
}
