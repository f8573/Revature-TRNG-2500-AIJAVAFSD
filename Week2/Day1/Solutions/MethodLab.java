import java.util.Locale;

/**
 * Complete solutions for the guided exercises and practice problems in
 * Week 2, Day 1: Java Methods Lab.
 */
public class MethodLab {
    private static volatile int timingChecksum;

    public static void main(String[] args) {
        guidedDataTypes();
        guidedWrappers();
        guidedCasting();
        guidedOverloading();
        guidedValueAndReference();
        guidedReferenceVariables();
        guidedStrings();
        guidedBuilders();
        guidedCapstone();
        practiceProblems();
    }

    private static void guidedDataTypes() {
        section("Guided Part 1: Data types");
        printProfile("Asha", 21, 5.6, true, 'A');
        printProfile("Ravi", 30, 5.9, false, 'B');
        System.out.println(average(1, 2, 2));
        System.out.println(fitsInByte(127));
        System.out.println(fitsInByte(128));
        System.out.println(fitsInByte(-129));
    }

    public static void printProfile(String name, int age, double height,
            boolean student, char grade) {
        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
        System.out.println("Height: " + height);
        System.out.println("Student: " + student);
        System.out.println("Grade: " + grade);
    }

    public static double average(int a, int b, int c) {
        return (a + b + c) / 3.0;
    }

    public static boolean fitsInByte(int value) {
        return value >= Byte.MIN_VALUE && value <= Byte.MAX_VALUE;
    }

    private static void guidedWrappers() {
        section("Guided Part 2: Wrapper classes");
        System.out.println(addTexts("12", "30"));
        int doubled = boxTwice(21);
        System.out.println(doubled);
        describe(Integer.valueOf(10));

        Integer first127 = Integer.valueOf(127);
        Integer second127 = Integer.valueOf(127);
        Integer first1000 = Integer.valueOf(1000);
        Integer second1000 = Integer.valueOf(1000);
        System.out.println("127:  equals=" + sameValue(first127, second127)
                + "  ==" + (first127 == second127));
        System.out.println("1000: equals=" + sameValue(first1000, second1000)
                + "  ==" + (first1000 == second1000));
    }

    public static int addTexts(String a, String b) {
        return Integer.parseInt(a) + Integer.parseInt(b);
    }

    public static Integer boxTwice(int x) {
        return Integer.valueOf(x * 2);
    }

    public static void describe(Integer n) {
        System.out.println("Binary: " + Integer.toBinaryString(n));
        System.out.println("Max: " + Integer.MAX_VALUE);
        System.out.println("Compare with 10.5: " + Double.compare(n.doubleValue(), 10.5));
    }

    public static boolean sameValue(Integer a, Integer b) {
        return a.equals(b);
    }

    private static void guidedCasting() {
        section("Guided Part 3: Casting");
        System.out.println(truncate(9.99));
        System.out.println(truncate(-9.99));
        System.out.println(widen(7));
        overflowDemo();
        System.out.println(shiftLetter('a', 2));
    }

    public static int truncate(double d) {
        return (int) d;
    }

    public static double widen(int i) {
        return i;
    }

    public static void overflowDemo() {
        int big = 130;
        byte b = (byte) big;
        System.out.println(b);
        // 130 is two above the byte maximum, so narrowing wraps it to -126.
    }

    public static char shiftLetter(char c, int by) {
        return (char) (c + by);
    }

    private static void guidedOverloading() {
        section("Guided Part 4: Overloading");
        describeValue(5);
        describeValue(2.5);
        describeValue("hi");
        describeValue('A');
        describeValue(5L);
    }

    public static void describeValue(int value) {
        System.out.println("int: " + value);
    }

    public static void describeValue(double value) {
        System.out.println("double: " + value);
    }

    public static void describeValue(String value) {
        System.out.println("String: " + value);
    }

    private static void guidedValueAndReference() {
        section("Guided Part 5: Value vs reference types");
        int x = 1;
        tryChange(x);
        System.out.println("x = " + x);

        StringBuilder builder = new StringBuilder("Hi");
        appendBang(builder);
        System.out.println(builder);

        StringBuilder replaceTarget = new StringBuilder("Hi");
        replaceBuilder(replaceTarget);
        System.out.println(replaceTarget);

        String text = "java";
        shout(text);
        System.out.println(text);
    }

    public static void tryChange(int n) {
        n = 99;
    }

    public static void appendBang(StringBuilder sb) {
        sb.append("!");
    }

    public static void replaceBuilder(StringBuilder sb) {
        sb = new StringBuilder("New");
        // Reassigning the copied reference does not replace the caller's reference.
    }

    public static void shout(String s) {
        s = s.toUpperCase(Locale.ROOT);
        // Strings are immutable; this new uppercase String is not returned to the caller.
    }

    private static void guidedReferenceVariables() {
        section("Guided Part 6: Reference variables");
        StringBuilder a = new StringBuilder("cat");
        StringBuilder b = a;
        b.append("s");
        System.out.println(a);

        compareRefs();
        System.out.println(safeLength(null));
        System.out.println(safeLength("hello"));
    }

    public static void compareRefs() {
        String s1 = "java";
        String s2 = "java";
        String s3 = new String("java");
        System.out.println(s1 == s2);
        System.out.println(s1 == s3);
        System.out.println(s1.equals(s3));
    }

    public static int safeLength(String s) {
        return s == null ? -1 : s.length();
    }

    private static void guidedStrings() {
        section("Guided Part 7: String basics");
        System.out.println(initials("ashu", "jauhari"));
        System.out.println(clean("  HeLLo "));
        System.out.println(isPalindromeWord("Level"));
        System.out.println(isPalindromeWord("Java"));
        System.out.println(maskEmail("asha@mail.com"));
    }

    public static String initials(String first, String last) {
        if (first.isEmpty() || last.isEmpty()) {
            return "";
        }
        return first.substring(0, 1).toUpperCase(Locale.ROOT)
                + last.substring(0, 1).toUpperCase(Locale.ROOT);
    }

    public static String clean(String raw) {
        return raw.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isPalindromeWord(String word) {
        String reversed = new StringBuilder(word).reverse().toString();
        return word.equalsIgnoreCase(reversed);
    }

    public static String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 0) {
            throw new IllegalArgumentException("Email must have a name before @.");
        }
        String name = email.substring(0, at);
        String domain = email.substring(at);
        return name.substring(0, 1) + "*".repeat(name.length() - 1) + domain;
    }

    private static void guidedBuilders() {
        section("Guided Part 8: StringBuilder and StringBuffer");
        System.out.println(buildCsv("a", "b", "c"));
        System.out.println(edit("Hello World"));
        long stringTime = timeJoin(false);
        long builderTime = timeJoin(true);
        System.out.printf("String +=     : %d ns%n", stringTime);
        System.out.printf("StringBuilder : %d ns%n", builderTime);
        System.out.println(safeAppend(new StringBuffer("Hi"), " there"));
    }

    public static String buildCsv(String a, String b, String c) {
        return new StringBuilder().append(a).append(',').append(b).append(',').append(c).toString();
    }

    public static String edit(String text) {
        StringBuilder result = new StringBuilder(text);
        result.insert(0, "[");
        result.append("]");
        result.replace(7, 12, "Java");
        result.deleteCharAt(6);
        return result.toString();
    }

    public static long timeJoin(boolean useBuilder) {
        final int repetitions = 20_000;
        long start = System.nanoTime();
        String joined;
        if (useBuilder) {
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < repetitions; i++) {
                builder.append('x');
            }
            joined = builder.toString();
        } else {
            joined = "";
            for (int i = 0; i < repetitions; i++) {
                joined += "x";
            }
        }
        long elapsed = System.nanoTime() - start;
        timingChecksum += joined.length();
        return elapsed;
    }

    public static String safeAppend(StringBuffer sb, String part) {
        return sb.append(part).toString();
    }

    private static void guidedCapstone() {
        section("Guided Part 9: Capstone receipt");
        System.out.println(formatReceipt("Asha", 3, 9.99));
        System.out.println(formatReceipt("Ravi", 2, 4.5));
    }

    public static String formatReceipt(String customer, int quantity, double unitPrice) {
        double total = quantity * unitPrice;
        int whole = (int) total;
        return new StringBuilder()
                .append("Customer: ").append(customer.toUpperCase(Locale.ROOT))
                .append("\nQty: ").append(quantity).append(" | Price: ").append(unitPrice)
                .append("\nTotal: ").append(total).append(" (whole: ").append(whole).append(")")
                .toString();
    }

    private static void practiceProblems() {
        section("Practice Problem 1: Temperature converter");
        System.out.println(toFahrenheit(0));
        System.out.println(toFahrenheit(37.5));
        System.out.println(toFahrenheit(-40));

        section("Practice Problem 2: Percentage");
        System.out.println(percent(45, 60));
        System.out.println(percent(1, 3));

        section("Practice Problem 3: Number formats");
        System.out.println(describeInt(255));
        System.out.println(describeInt(8));

        section("Practice Problem 4: Failed swap");
        int x = 1;
        int y = 2;
        swap(x, y);
        System.out.println("outside: x=" + x + " y=" + y);
        // The method receives copies of x and y, so swapping its parameters cannot change them.

        section("Practice Problem 5: Title for a name");
        StringBuilder nameBuilder = new StringBuilder("Rao");
        addTitle(nameBuilder);
        System.out.println(nameBuilder);
        String name = "Rao";
        addTitleToString(name); // The returned value is intentionally ignored for this demonstration.
        System.out.println(name);
        System.out.println(addTitleToString(name));
        // The builder is mutable and is changed through its copied reference; String is immutable.

        section("Practice Problem 6: Character counter and capitalizer");
        System.out.println(countChar("banana", 'a'));
        System.out.println(countChar("banana", 'z'));
        System.out.println(capitalize("jAVA"));

        section("Practice Problem 7: Padding and repeating");
        System.out.println(padLeft("42", 5, '0'));
        System.out.println(padLeft("12345", 3, '0'));
        System.out.println(joinWithDash("ab", 3));
        System.out.println(joinWithDash("x", 1));

        section("Practice Problem 8: Rounding");
        System.out.println(roundHalfUp(2.5));
        System.out.println(roundHalfUp(2.4));
        System.out.println(roundHalfUp(7.0));

        section("Practice Problem 9: Overflow");
        System.out.println(factorialInt(5));
        System.out.println(factorialLong(5));
        System.out.println(factorialInt(13));
        System.out.println(factorialLong(13));
        System.out.println(factorialLong(20));
        // 13! exceeds Integer.MAX_VALUE, so factorialInt wraps around; long holds the result.

        section("Practice Problem 10: Text summary");
        System.out.println(summarize("Hello World"));
        System.out.println(summarize("Sky"));
    }

    public static double toFahrenheit(double celsius) {
        return celsius * 9 / 5 + 32;
    }

    public static int percent(int obtained, int total) {
        if (total == 0) {
            throw new IllegalArgumentException("Total must not be zero.");
        }
        return (int) ((double) obtained / total * 100);
    }

    public static String describeInt(int n) {
        return n + " -> binary " + Integer.toBinaryString(n)
                + ", hex " + Integer.toHexString(n)
                + ", octal " + Integer.toOctalString(n);
    }

    public static void swap(int a, int b) {
        int temporary = a;
        a = b;
        b = temporary;
        System.out.println("inside: a=" + a + " b=" + b);
    }

    public static void addTitle(StringBuilder name) {
        name.insert(0, "Dr. ");
    }

    public static String addTitleToString(String name) {
        return "Dr. " + name;
    }

    public static int countChar(String text, char target) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == target) {
                count++;
            }
        }
        return count;
    }

    public static String capitalize(String word) {
        if (word.isEmpty()) {
            return "";
        }
        return word.substring(0, 1).toUpperCase(Locale.ROOT)
                + word.substring(1).toLowerCase(Locale.ROOT);
    }

    public static String padLeft(String text, int width, char fill) {
        if (text.length() >= width) {
            return text;
        }
        StringBuilder result = new StringBuilder();
        for (int i = text.length(); i < width; i++) {
            result.append(fill);
        }
        return result.append(text).toString();
    }

    public static String joinWithDash(String text, int times) {
        if (times <= 0) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < times; i++) {
            if (i > 0) {
                result.append('-');
            }
            result.append(text);
        }
        return result.toString();
    }

    public static int roundHalfUp(double value) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException("This exercise accepts finite non-negative values only.");
        }
        return (int) (value + 0.5);
    }

    public static int factorialInt(int n) {
        int result = 1;
        for (int value = 2; value <= n; value++) {
            result *= value;
        }
        return result;
    }

    public static long factorialLong(int n) {
        long result = 1L;
        for (int value = 2; value <= n; value++) {
            result *= value;
        }
        return result;
    }

    public static int countVowels(String text) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            char letter = Character.toLowerCase(text.charAt(i));
            if (letter == 'a' || letter == 'e' || letter == 'i'
                    || letter == 'o' || letter == 'u') {
                count++;
            }
        }
        return count;
    }

    public static String summarize(String text) {
        return new StringBuilder()
                .append("Length: ").append(text.length())
                .append(" | Upper: ").append(text.toUpperCase(Locale.ROOT))
                .append(" | Vowels: ").append(countVowels(text))
                .toString();
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }

    /*
     * Primitive parameters are passed by value in tryChange, swap, average,
     * percent, factorialInt, factorialLong, and the other numeric methods.
     * Object parameters are also passed by value: the copied references in
     * appendBang, addTitle, safeAppend, and similar methods point to the same
     * mutable object, so its contents can change. Reassigning the copied
     * reference in replaceBuilder does not change the caller's variable.
     * String references are copied too, but String objects are immutable.
     */
}
