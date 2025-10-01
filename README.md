# Dyno
- Core `Dyno` interface has two methods `reader()` and `writer()` giving you pointer like objects to access the underlying dyno object.
- Default utility methods added to the Dyno interface implemented using reader and writer
- `ByteDyno` implementation that uses a single byte array, minimising allocations and maximising locality to provide strong overall performance.
- Utility interfaces
  - `Convertible` has default methods that use reflection to serialize and deserialize to a Dyno object.
  These could be overridden manually or through compile time generation, providing flexibility.
  - `Mapper` to map one dyno to another using a jsonPath like string.
