# Parking Garage System

A Java project demonstrating core OOP fundamentals: abstract classes,
interfaces, inheritance, polymorphism, encapsulation, and defensive
state management. Models a parking garage that assigns vehicles to
appropriately-sized spots, tracks active tickets, and calculates fees
on exit.

## Design

- **`Vehicle`** (abstract): shared state and validation (plate, entry
  time) live here. Which spot size a vehicle needs, and how it's
  billed, are left abstract, decisions that belong to the concrete
  type, not to a shared conditional checking "what kind of vehicle is
  this."
- **`Motorcycle`, `Car`, `Truck`** (concrete subclasses): each answers
  `getRequiredSpotType()` and `calculateFeeCents()` differently. Adding
  a new vehicle type later means adding a new subclass, not editing a
  shared switch statement.
- **`Payable`** (interface): billing behavior is defined as its own
  contract, separate from the `Vehicle` class hierarchy, alongside
  `Comparable` (used here to order vehicles by entry time). This shows
  two different ways a class picks up behavior: through what it
  extends, and independently through what it implements.
- **`ParkingSpot`**: encapsulates its own occupied/vacant state and
  enforces transition rules itself (can't assign to an occupied spot,
  can't vacate an empty one) rather than trusting calling code to check
  first.
- **`ParkingTicket`**: an immutable `record`, used deliberately only
  here, where there's genuinely no behavior beyond holding validated
  data. `ParkingSpot`, `Vehicle`, and `ParkingGarage` are all full
  classes, since they have real state to protect or invariants to
  enforce.
- **`ParkingGarage`**: coordinates everything, finds a compatible spot,
  assigns it, issues a ticket, and processes exits with fee
  calculation. Spot assignment picks the *smallest* spot a vehicle
  actually fits in rather than the first vacant one, so a motorcycle
  doesn't needlessly occupy an oversized spot a truck might need later.

## A real bug I hit and fixed

One test initially failed with `Expected: 3, Actual: 3`, same printed
value on both sides. The cause: `countAvailableSpots()` returns `long`,
and the test compared it against an `int` literal. When both get
autoboxed to satisfy `assertEquals(Object, Object, String)`, `3`
becomes `Integer` and the method's return value becomes `Long`, and
`Integer.equals(Long)` is always `false` regardless of the actual
numeric value, a real, well-known Java gotcha. The fix was using a
`long` literal (`3L`) in the test instead. The application logic was
correct the whole time; the bug was in how the test itself compared
the values.

## Testing approach

Same dependency-free reflection-based test runner used across my other
Java projects, no JUnit download required, just a JDK. 22 tests across
three suites (`VehicleTest`, `ParkingSpotTest`, `ParkingGarageTest`)
covering polymorphic dispatch, validation, state-transition guards, and
the actual admit/exit workflow end to end.

## Running it

```bash
javac -d out $(find src/main/java src/test/java -name "*.java")
java -cp out parking.AllTests   # run the test suite
java -cp out parking.Main       # run the demo
```

## Stack

Java 21, no external dependencies.
