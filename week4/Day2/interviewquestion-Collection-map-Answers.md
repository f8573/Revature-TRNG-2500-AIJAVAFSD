# Java Collections and Map Interview Answers

## Collections fundamentals

1. **What is the Java Collections Framework?** A set of interfaces, implementations, and algorithms for storing and processing groups of objects.
2. **`Collection` vs `Collections`?** `Collection` is the root interface for many collection types; `Collections` is a utility class with static methods such as `sort` and `synchronizedList`.
3. **What is its hierarchy?** `Iterable` is above `Collection`, which branches into `List`, `Set`, and `Queue`; `Map` is a separate hierarchy.
4. **List, Set, and Queue?** A `List` is ordered and permits duplicates, a `Set` prevents duplicates, and a `Queue` supports processing elements in an order such as FIFO or priority order.
5. **ArrayList vs LinkedList?** `ArrayList` provides fast indexed access; `LinkedList` has fast insertion/removal at a known node but slower indexed access and greater per-element memory use.
6. **ArrayList vs Vector?** Both are resizable arrays, but `Vector` is a legacy class whose methods are synchronized; `ArrayList` is generally preferred without a specific synchronization need.
7. **HashSet vs TreeSet?** `HashSet` is unordered with average constant-time basic operations; `TreeSet` keeps sorted order with logarithmic operations.
8. **HashSet vs LinkedHashSet?** Both enforce uniqueness; `LinkedHashSet` also preserves insertion order.
9. **Can a List contain duplicates?** Yes.
10. **Can a Set contain duplicates?** No; adding an element already present leaves the set unchanged.
11. **How does ArrayList work internally?** It stores references in a resizable array and shifts elements when inserting or removing in the middle.
12. **Default ArrayList capacity?** The no-argument constructor has a logical default capacity of 10; modern implementations may allocate the backing array lazily until the first insertion.
13. **How does ArrayList grow?** It allocates a larger backing array and copies the elements; a common OpenJDK implementation grows by about 50%, though exact growth is not an API guarantee.
14. **Iterator vs ListIterator?** `Iterator` moves forward and can remove; `ListIterator` is list-only, moves in both directions, and can add, replace, and report indexes.
15. **What is ConcurrentModificationException?** A best-effort fail-fast signal when a collection is structurally changed during iteration outside the iterator's supported methods.
16. **Fail-fast vs fail-safe?** Fail-fast iterators detect some unsupported concurrent changes; “fail-safe” is informal wording for snapshot or weakly consistent iterators that tolerate changes.
17. **How can a collection be synchronized?** Use a `Collections.synchronizedX` wrapper or a concurrent collection; synchronize on the wrapper while iterating.
18. **Unmodifiable vs immutable?** An unmodifiable view blocks writes through that reference but may reflect changes to its backing collection; an immutable collection's contents cannot be changed through any exposed API.
19. **`remove()` vs `clear()`?** `remove` deletes one matching element or indexed element; `clear` removes all elements.
20. **When use ArrayList, LinkedList, HashSet, TreeSet?** Use `ArrayList` for indexed lists, `LinkedList` for deque operations when its trade-offs fit, `HashSet` for fast uniqueness checks, and `TreeSet` for sorted uniqueness.

## Map questions

21. **What is a Map?** A data structure that associates unique keys with values.
22. **Is Map a Collection?** No; it is a separate interface because each entry contains a key and a value.
23. **HashMap vs Hashtable?** `HashMap` is unsynchronized and permits one null key and null values; legacy `Hashtable` is synchronized and permits neither null keys nor null values.
24. **HashMap vs LinkedHashMap?** `LinkedHashMap` preserves insertion order, or optional access order; `HashMap` makes no order guarantee.
25. **HashMap vs TreeMap?** `TreeMap` sorts keys and provides logarithmic operations; `HashMap` is unordered with average constant-time basic operations.
26. **Can HashMap have duplicate keys?** No; a later `put` for the same key replaces the previous value.
27. **Can HashMap have duplicate values?** Yes.
28. **Can HashMap have nulls?** It permits one null key and any number of null values.
29. **Can Hashtable have nulls?** No; null keys and values are rejected.
30. **How does HashMap work?** It hashes a key to a bucket, then uses equality checks among entries in that bucket; it resizes when size passes its threshold.
31. **Hashing and `hashCode()`?** Hashing maps a key to an integer used to select a bucket; `hashCode()` supplies that integer and must be consistent with `equals()`.
32. **Same hash for different keys?** They share a bucket, then `equals()` distinguishes them; both can remain in the map if they are not equal.
33. **What is a collision?** Two unequal keys map to the same bucket.
34. **Role of `equals()` and `hashCode()`?** `hashCode()` narrows the bucket search, and `equals()` identifies whether a stored key is the same logical key.
35. **Override `equals()` but not `hashCode()`?** Equal objects may map to different buckets, breaking expected map and set lookup behavior.
36. **What is load factor?** The threshold ratio of entries to capacity that triggers a resize.
37. **HashMap default capacity and load factor?** The usual defaults are capacity 16 and load factor 0.75.
38. **`get`, `put`, `putIfAbsent`, `computeIfAbsent`?** `get` reads a value, `put` inserts or replaces, `putIfAbsent` sets a value only if absent or mapped to null, and `computeIfAbsent` calculates a value only in that case.
39. **How iterate through a HashMap?** Use `entrySet()` when both key and value are needed: `for (Map.Entry<K, V> entry : map.entrySet())`.
40. **Sort a HashMap by keys or values?** Copy or stream its entries and sort by key/value; use `TreeMap` when a persistent key-sorted map is needed.
41. **What is ConcurrentHashMap?** A thread-safe map designed for concurrent access without synchronizing the entire map for every operation.
42. **HashMap vs ConcurrentHashMap?** `ConcurrentHashMap` supports safe concurrent updates and disallows null keys/values; `HashMap` is not thread-safe and allows nulls.
43. **Convert a List to a Map?** Use a loop or `stream().collect(Collectors.toMap(...))`; provide a merge function if keys can repeat.
44. **Find duplicate values in a Map?** Group entries by value and keep groups whose size is greater than one, for example with streams and `Collectors.groupingBy`.

## Comparable and Comparator

45. **What is Comparable?** An interface that defines a type's natural ordering with `compareTo`.
46. **What is Comparator?** A functional interface that defines an external comparison rule with `compare`.
47. **Comparable vs Comparator?** `Comparable` puts one natural order in the class; `Comparator` lets callers define multiple orders separately.
48. **Which packages contain them?** `Comparable` is in `java.lang`; `Comparator` is in `java.util`.
49. **Comparable method?** Implement `int compareTo(T other)`.
50. **Comparator method?** Implement `int compare(T left, T right)`; lambdas can provide it.
51. **Multiple Comparators for one class?** Yes; define separate comparator instances or comparator chains.
52. **How does `compareTo` work?** Return a negative number when this object sorts first, zero when equal in ordering, and a positive number when it sorts after the other.
53. **How does `compare` work?** It returns a negative, zero, or positive result for the relative order of its two arguments.
54. **`compareTo()` vs `equals()`?** `equals` checks logical equality; `compareTo` checks ordering, and ideally returns zero for objects equal under `equals`.
55. **Sort Employees by ID with Comparable?** Implement `compareTo` as `Integer.compare(this.employeeId, other.employeeId)` and call `Collections.sort(employees)`.
56. **Sort by salary with Comparator?** Use `Comparator.comparingDouble(Employee::getSalary)`.
57. **Sort by salary, then name?** Use `Comparator.comparingDouble(Employee::getSalary).thenComparing(Employee::getName)`.
58. **Sort descending?** Reverse a comparator with `.reversed()`, or use `Collections.reverseOrder()` for natural ordering.
59. **`compareTo` returns zero for different objects?** A sorted set or map treats them as the same ordering key, so one may replace or suppress the other; this can violate the intended identity rules.
60. **Use both Comparable and Comparator?** Yes; the class can define its natural order while callers pass other comparators for alternate sorts.
