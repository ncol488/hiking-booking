package seg3x02.hikingsystem

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@EnableScheduling
@SpringBootApplication
class HikingsystemApplication

fun main(args: Array<String>) {
	runApplication<HikingsystemApplication>(*args)
}
