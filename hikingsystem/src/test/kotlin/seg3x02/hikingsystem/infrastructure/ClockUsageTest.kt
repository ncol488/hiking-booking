package seg3x02.hikingsystem.infrastructure

import org.junit.jupiter.api.Test
import java.io.File
import kotlin.test.assertTrue
import kotlin.test.fail

class ClockUsageTest {

    private val sourceRoot = File("src/main/kotlin/seg3x02/hikingsystem")

    private val clockless = Regex(
        """\b(LocalDateTime|LocalDate|LocalTime|Instant|ZonedDateTime|OffsetDateTime)\.now\(\s*\)""" +
            """|\bClock\.system(DefaultZone|UTC)\(\s*\)|\bSystem\.currentTimeMillis\(\s*\)|\bDate\(\s*\)""",
    )

    @Test
    fun `infrastructure and facade code take the current time from the Clock bean`() {
        assertTrue(sourceRoot.isDirectory, "run from the hikingsystem project directory")
        val checked = sourceRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filter { "/infrastructure/" in it.invariantPath() || "/facades/implementation/" in it.invariantPath() }
            .toList()

        val violations = checked.flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                if (clockless.containsMatchIn(line)) "${file.relativeTo(sourceRoot).invariantSeparatorsPath}:${index + 1}: ${line.trim()}" else null
            }
        }
        if (violations.isNotEmpty()) {
            fail(
                "Use the injected java.time.Clock (e.g. LocalDateTime.now(clock)) so times follow carhms.time-zone:\n" +
                    violations.joinToString("\n"),
            )
        }
        assertTrue(checked.isNotEmpty())
    }

    private fun File.invariantPath() = invariantSeparatorsPath
}
