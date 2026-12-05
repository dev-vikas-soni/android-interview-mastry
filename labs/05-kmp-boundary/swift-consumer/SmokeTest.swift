import Shared

let greeting = GreetingService().greet(name: "Ada")
precondition(greeting.contains("Ada"), "Kotlin framework returned an unexpected greeting")
print(greeting)
