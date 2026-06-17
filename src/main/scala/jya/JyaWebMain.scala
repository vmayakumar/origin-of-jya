// src/main/scala/jya/JyaWebMain.scala
package jya

import cats.effect.{IO, IOApp}
import com.sun.net.httpserver.{HttpExchange, HttpServer}

import java.io.OutputStream
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path}

object JyaWebMain extends IOApp.Simple {
  private val host = "127.0.0.1"
  private val port = 8000
  private val root = Path.of(".").toAbsolutePath.normalize()
  private val page = "/docs/jya-animation.html"

  val run: IO[Unit] =
    for {
      _ <- IO.blocking(JyaJson.writeTo())
      server <- IO.blocking(startServer())
      _ <- IO.println(s"Serving http://$host:$port$page")
      _ <- IO.println("Press Ctrl+C to stop.")
      _ <- IO.never.guarantee(IO.blocking(server.stop(0)))
    } yield ()

  private def startServer(): HttpServer = {
    val server = HttpServer.create(new InetSocketAddress(host, port), 0)
    server.createContext("/", handle)
    server.setExecutor(null)
    server.start()
    server
  }

  private def handle(exchange: HttpExchange): Unit = {
    try {
      val requestPath = Option(exchange.getRequestURI.getPath).getOrElse("/")
      val relativePath = if (requestPath == "/") page.drop(1) else requestPath.stripPrefix("/")
      val file = root.resolve(relativePath).normalize()

      if (!file.startsWith(root) || !Files.isRegularFile(file)) {
        respond(exchange, 404, "Not found\n".getBytes(StandardCharsets.UTF_8), "text/plain; charset=utf-8")
      } else {
        respond(exchange, 200, Files.readAllBytes(file), contentType(file))
      }
    } finally {
      exchange.close()
    }
  }

  private def respond(exchange: HttpExchange, status: Int, body: Array[Byte], contentType: String): Unit = {
    exchange.getResponseHeaders.set("Content-Type", contentType)
    exchange.sendResponseHeaders(status, body.length.toLong)
    val out: OutputStream = exchange.getResponseBody
    out.write(body)
    out.flush()
  }

  private def contentType(file: Path): String =
    file.getFileName.toString match {
      case name if name.endsWith(".html") => "text/html; charset=utf-8"
      case name if name.endsWith(".json") => "application/json; charset=utf-8"
      case name if name.endsWith(".js") => "text/javascript; charset=utf-8"
      case name if name.endsWith(".css") => "text/css; charset=utf-8"
      case _ => "application/octet-stream"
    }
}
