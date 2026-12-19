package transpiler

import java.io.{BufferedReader, InputStreamReader}
import java.net.{InetAddress, ServerSocket, SocketTimeoutException}
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.Files

import scala.concurrent.{Await, Future}
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.duration._

import org.scalatest.BeforeAndAfterEach
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

import transpiler.format.CustomException
import transpiler.format.utils.{JSONConfig, SpecUtils}

class OmniportRequestSpec extends AnyFlatSpec with Matchers with BeforeAndAfterEach {

  private var server: ServerSocket = _

  // Answers one request, then reports whether the client closed the connection within two seconds.
  private def serveOnce(status: String, body: String, delayMs: Int = 0): Future[Boolean] = {
    Future {
      val socket = server.accept()
      try {
        val in = new BufferedReader(new InputStreamReader(socket.getInputStream, UTF_8))
        Iterator.continually(in.readLine()).takeWhile(line => line != null && line.nonEmpty).foreach(_ => ())
        Thread.sleep(delayMs)
        val bytes = body.getBytes(UTF_8)
        socket.getOutputStream.write(
          s"HTTP/1.1 $status\r\nContent-Type: application/json\r\nContent-Length: ${bytes.length}\r\n\r\n"
            .getBytes(UTF_8) ++ bytes
        )
        socket.getOutputStream.flush()
        socket.setSoTimeout(2000)
        try socket.getInputStream.read() == -1
        catch { case _: SocketTimeoutException => false }
      } finally socket.close()
    }
  }

  override def beforeEach(): Unit = {
    server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress)
    val config = Files.createTempFile("components", ".json")
    Files.write(
      config,
      s"""{"LibraryConfig": {"base_urls": {"test_base_url": "http://127.0.0.1:${server.getLocalPort}"},
         |"secret_token": "token"}}""".stripMargin.getBytes(UTF_8)
    )
    JSONConfig.createConfig(config.toString)
    Files.delete(config)
  }

  override def afterEach(): Unit = {
    server.close()
    JSONConfig.createConfig("components.json")
  }

  "getDataFromApi" should "accept any 2xx response" in {
    val closed = serveOnce("201 Created", """{"name": "ok"}""")
    SpecUtils.getDataFromApi("faculty", Map(), "test") shouldEqual Map("name" -> "ok")
    Await.result(closed, 5.seconds) shouldBe true
  }

  it should "throw on an error status and still close the connection" in {
    val closed = serveOnce("500 Internal Server Error", """{"detail": "boom"}""")
    val thrown = the[CustomException] thrownBy SpecUtils.getDataFromApi("faculty", Map(), "test")
    thrown.getMessage should include("500")
    Await.result(closed, 5.seconds) shouldBe true
  }

  "getStringFromUrl" should "give up on a server that stops answering" in {
    serveOnce("200 OK", "{}", delayMs = 3000)
    val started = System.nanoTime
    a[SocketTimeoutException] should be thrownBy SpecUtils.getStringFromUrl(
      s"http://127.0.0.1:${server.getLocalPort}/slow",
      socketTimeoutMs = 300
    )
    (System.nanoTime - started).nanos should be < 2.seconds
  }
}
