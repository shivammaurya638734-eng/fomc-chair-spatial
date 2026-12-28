package com.fomcchair.spatial.data

import android.util.Log
import com.fomcchair.spatial.model.CrisisCase
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Lightweight loopback-only HTTP server on `127.0.0.1:8765` that accepts
 * `POST /api/scenario` JSON payloads (forwarded via `adb forward tcp:8765 tcp:8765`)
 * to update "Today's Live Call" in real time with zero external API keys.
 */
class LocalMcpBridgeServer(
    private val port: Int = DEFAULT_PORT,
    private val onScenarioReceived: (CrisisCase, String) -> Unit,
) {
    private val running = AtomicBoolean(false)
    private var serverSocket: ServerSocket? = null
    private var workerThread: Thread? = null

    fun start() {
        if (!running.compareAndSet(false, true)) return
        workerThread = Thread({
            try {
                val socket = ServerSocket(port, 8, InetAddress.getByName("127.0.0.1"))
                serverSocket = socket
                Log.i(TAG, "MCP bridge listening on http://127.0.0.1:$port")
                while (running.get()) {
                    val client = try {
                        socket.accept()
                    } catch (_: Exception) {
                        break
                    }
                    handleClient(client)
                }
            } catch (e: Exception) {
                Log.w(TAG, "MCP bridge stopped or port $port unavailable: ${e.message}")
            } finally {
                running.set(false)
            }
        }, "fomc-mcp-bridge").apply {
            isDaemon = true
            start()
        }
    }

    fun stop() {
        running.set(false)
        try {
            serverSocket?.close()
        } catch (_: Exception) {
        }
        serverSocket = null
        workerThread = null
    }

    private fun handleClient(client: Socket) {
        client.use { socket ->
            socket.soTimeout = 3000
            try {
                val input = BufferedInputStream(socket.getInputStream())
                val headerBytes = readUntilHeadersEnd(input) ?: return
                val headerText = String(headerBytes, StandardCharsets.UTF_8)
                val lines = headerText.split("\r\n")
                val requestLine = lines.firstOrNull()?.split(" ") ?: return
                if (requestLine.size < 2) {
                    writeJsonResponse(socket.getOutputStream(), 400, """{"ok":false,"error":"Malformed request line"}""")
                    return
                }
                val method = requestLine[0].uppercase()
                val path = requestLine[1].substringBefore("?")

                val contentLength = lines
                    .drop(1)
                    .firstOrNull { it.startsWith("Content-Length:", ignoreCase = true) }
                    ?.substringAfter(":")
                    ?.trim()
                    ?.toIntOrNull() ?: 0

                if (contentLength < 0) {
                    writeJsonResponse(socket.getOutputStream(), 400, """{"ok":false,"error":"Invalid Content-Length"}""")
                    return
                }
                if (contentLength > MAX_BODY_BYTES) {
                    writeJsonResponse(socket.getOutputStream(), 413, """{"ok":false,"error":"Payload too large"}""")
                    return
                }

                when {
                    method == "GET" && path == "/health" -> {
                        writeJsonResponse(
                            socket.getOutputStream(),
                            200,
                            """{"ok":true,"service":"fomc-chair-spatial","port":$port}""",
                        )
                    }

                    method == "POST" && path == "/api/scenario" -> {
                        val bodyBytes = ByteArray(contentLength)
                        var offset = 0
                        while (offset < contentLength) {
                            val read = input.read(bodyBytes, offset, contentLength - offset)
                            if (read <= 0) break
                            offset += read
                        }
                        val body = String(bodyBytes, 0, offset, StandardCharsets.UTF_8)
                        val json = JSONObject(body)
                        val title = json.optString("title", "Live Macro Shock").ifBlank { "Live Macro Shock" }
                        val subtitle = json.optString("subtitle", "LIVE CASE · MCP PUSHED")
                        val inflation = json.optString("inflation", "3.1%").ifBlank { "3.1%" }
                        val unemployment = json.optString("unemployment", "4.3%").ifBlank { "4.3%" }
                        val currentRate = json.optDouble("current_rate", 4.25)
                            .takeIf { it.isFinite() }
                            ?.coerceIn(0.0, 12.0) ?: 4.25
                        val headline = json.optString("headline", "").takeIf { it.isNotBlank() }
                        val taylorRule = if (json.has("taylor_rule_target") && !json.isNull("taylor_rule_target")) {
                            json.optDouble("taylor_rule_target", Double.NaN)
                                .takeIf { it.isFinite() }
                                ?.coerceIn(0.0, 12.0)
                        } else {
                            null
                        }
                        val milestoneTitle = json.optString("milestone_title", "").takeIf { it.isNotBlank() }
                        val milestoneBody = json.optString("milestone_body", "").takeIf { it.isNotBlank() }

                        val updatedCase = CrisisRepository.withLiveScenarioOverride(
                            title = title,
                            subtitle = subtitle,
                            inflationValue = inflation,
                            unemploymentValue = unemployment,
                            currentRatePercent = currentRate,
                            headline = headline,
                            taylorRulePercent = taylorRule,
                            milestoneTitle = milestoneTitle,
                            milestoneBody = milestoneBody,
                        )
                        onScenarioReceived(updatedCase, "Live scenario updated: $title")
                        writeJsonResponse(
                            socket.getOutputStream(),
                            200,
                            JSONObject()
                                .put("ok", true)
                                .put("title", title)
                                .put("current_rate", currentRate)
                                .toString(),
                        )
                    }

                    else -> {
                        writeJsonResponse(socket.getOutputStream(), 404, """{"ok":false,"error":"Not found"}""")
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "MCP bridge request error: ${e.message}")
                try {
                    val msg = JSONObject.quote(e.message ?: "Invalid JSON")
                    writeJsonResponse(socket.getOutputStream(), 400, """{"ok":false,"error":$msg}""")
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun readUntilHeadersEnd(input: BufferedInputStream): ByteArray? {
        val out = ByteArrayOutputStream()
        var matched = 0
        val delimiter = byteArrayOf('\r'.code.toByte(), '\n'.code.toByte(), '\r'.code.toByte(), '\n'.code.toByte())
        while (out.size() < MAX_HEADER_BYTES) {
            val b = input.read()
            if (b == -1) return null
            out.write(b)
            matched = when {
                b.toByte() == delimiter[matched] -> matched + 1
                b.toByte() == delimiter[0] -> 1
                else -> 0
            }
            if (matched == delimiter.size) return out.toByteArray()
        }
        return null
    }

    private fun writeJsonResponse(output: OutputStream, statusCode: Int, jsonBody: String) {
        val bytes = jsonBody.toByteArray(StandardCharsets.UTF_8)
        val reason = when (statusCode) {
            200 -> "OK"
            400 -> "Bad Request"
            404 -> "Not Found"
            413 -> "Payload Too Large"
            else -> "Error"
        }
        val headers = buildString {
            append("HTTP/1.1 $statusCode $reason\r\n")
            append("Content-Type: application/json; charset=utf-8\r\n")
            append("Content-Length: ${bytes.size}\r\n")
            append("Connection: close\r\n\r\n")
        }
        output.write(headers.toByteArray(StandardCharsets.UTF_8))
        output.write(bytes)
        output.flush()
    }

    companion object {
        const val DEFAULT_PORT = 8765
        private const val MAX_HEADER_BYTES = 16 * 1024
        private const val MAX_BODY_BYTES = 64 * 1024
        private const val TAG = "LocalMcpBridgeServer"
    }
}
