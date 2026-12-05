import kotlin.test.Test
import kotlin.test.assertEquals

class GreeterTest {
    @Test
    fun createsGreeting() {
        assertEquals("Hello, Kotlin", Greeter().greet("Kotlin"))
    }
}
