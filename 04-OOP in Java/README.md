# Chennai Ride App — OOPs Assignment

Roll number: 44110003

A deterministic, in-memory Java console simulation. No external dependencies.

## Compile and run
Install JDK 17 or newer. Open this folder in VS Code and open a terminal.
On Windows Command Prompt run `build.bat` (in PowerShell use `.\build.bat`).
On Linux/macOS run `sh build.sh`.
Both scripts compile using `javac --release 17 -encoding UTF-8` and run the main application and SelfCheck. To run separately after compilation:

```text
java -Dfile.encoding=UTF-8 -cp out com.ridehailing.app.ChennaiRideApp
java -Dfile.encoding=UTF-8 -cp out com.ridehailing.check.SelfCheck
```

To capture output on Windows Command Prompt: `build.bat > output.txt`.

## OOPs concept map (section 1.3)

| Concept | Class and method / field |
|---|---|
| Encapsulation | Ride.start, cancel, complete; private status, no setStatus |
| Abstract classes | User.getRole; Vehicle.baseFare; Cab.luggageCapacity |
| Interfaces | Payable.pay; Notifier.notify and handles |
| Hierarchical inheritance | Customer and Captain extend User; Bike, Auto and Cab extend Vehicle |
| Multilevel inheritance | CabEconomy and CabPremium extend Cab which extends Vehicle |
| Runtime polymorphism | Vehicle.calculateBaseFare invokes overridden baseFare, perKmRate, perMinuteRate, minimumFare |
| Dynamic dispatch | PaymentService.pay calls Payable.pay; RideService.notify calls Notifier.notify |
| Overloading | Captain constructors, Vehicle constructors, RideService.bookRide, Money.of |
| Composition | Captain.vehicle final field, assigned in constructor |
| Aggregation | Ride.request and Ride.captain refer to existing customer and captain |
| Immutability | Money.plus/minus return new values; Location.pointTowards returns new location; FareReceipt.total derives from final fields |
| Enums | VehicleType.canCarry; RideStatus.canBeCancelled; CaptainStatus.canReceiveOffers; PaymentMethod.digital; CancellationReason.party |
| Static members | Customer, Captain and Ride ID counters; FareService.GST_PERCENT; EarningsService.COMMISSION_PERCENT; EarningsService.DayEarnings |
| Final keyword | Money and Bike final classes; Vehicle.calculateBaseFare and User.moveTo final methods; Captain.vehicle final field |
| Equality and text | User and Ride equals/hashCode by ID; Money and Location equals/hashCode by value; Vehicle by registration; toString implementations |
| Custom exceptions | RideHailingException hierarchy; RideService.bookRide, Ride.start, Customer.debitWallet |

## Exception design
Checked RideHailingException subclasses represent recoverable business outcomes such as unavailable captains, invalid bookings, wrong OTP and insufficient wallet balance. Callers must handle or declare these outcomes. IllegalArgumentException and IllegalStateException represent invalid programming inputs or misuse, such as negative money, malformed registration and reusing a payment object. WalletPayment narrows the checked exception; CashPayment and UpiPayment declare none.

## Design and verification
Money uses BigDecimal with HALF_UP rounding to two decimal places. Distances, speeds and multipliers use numeric geometry, not monetary storage. The clock starts at 08:30 on a fixed date; random seed is 42. The included output was captured from actual execution and two runs were compared. All 12 scenario headings run; SelfCheck reports 30 passes. Compiled using JDK 21 targeting Java 17; execution on a separate JDK 17 installation was not tested.

## Limitations / assumptions
This is an implementation draft to review before individual submission. The handout does not specify a bank outage schedule; the simulation uses @outage from noon to 23:00. Chennai coordinates are approximate. Captains are repositioned between scenarios using offline/online transitions to keep the demo reproducible; this is not a continuous physical simulation. Captain-initiated cancellation and redispatch after acceptance are not implemented. Earnings are aggregated for the single simulated day rather than indexed across multiple dates. Fare estimates show trip duration rather than a separate pickup ETA, and receipts combine base/distance/time into one fare line. The optional bonus features are not included. SelfCheck covers the listed checks but is not exhaustive. Review the source and adapt it to your own understanding in accordance with the individual-assignment rule.
