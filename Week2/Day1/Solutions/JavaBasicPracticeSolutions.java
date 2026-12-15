import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

/** Worked solutions for the 15 Java Basics practice questions. */
public class JavaBasicPracticeSolutions {

    public static void main(String[] args) throws InterruptedException {
        question1();
        question2();
        question3();
        question4();
        question5();
        question6();
        question7();
        question8();
        question9();
        question10();
        question11();
        question12();
        question13();
        question14();
        question15();
        bonusPalindromeChallenge();
    }

    private static void question1() {
        section("Q1 Reverse a number without String");
        System.out.println(reverseNumber(12345));
        System.out.println(reverseNumber(908));
        System.out.println(reverseNumber(-120));
        System.out.println(reverseNumber(Integer.MIN_VALUE));
    }

    /** Uses long for the result so reversing any int cannot overflow the result type. */
    static long reverseNumber(int value) {
        long remaining = Math.abs((long) value);
        long reversed = 0;
        while (remaining > 0) {
            reversed = reversed * 10 + remaining % 10;
            remaining /= 10;
        }
        return value < 0 ? -reversed : reversed;
    }

    private static void question2() {
        section("Q2 Type casting");
        int a = 10;
        double b = 3.5;
        int result = (int) (a + b);
        System.out.println(result); // 13: narrowing drops the fraction.
        char ch = 'A';
        int value = ch + 5;         // char widens to int.
        System.out.println(value);  // 70
        System.out.println((char) value); // F
        double widened = 7;         // implicit widening from int to double.
        int narrowed = (int) 7.9;   // explicit narrowing from double to int.
        System.out.println(widened + ", " + narrowed);
    }

    private static void question3() {
        section("Q3 Count vowels and consonants");
        int[] counts = countVowelsAndConsonants("Programming 101!");
        System.out.println("Vowels: " + counts[0]);
        System.out.println("Consonants: " + counts[1]);
    }

    /** Returns {vowels, consonants}; non-letter characters are ignored. */
    static int[] countVowelsAndConsonants(String text) {
        int vowels = 0;
        int consonants = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = Character.toLowerCase(text.charAt(i));
            if (!Character.isLetter(ch)) {
                continue;
            }
            if (ch == 'a' || ch == 'e' || ch == 'i' || ch == 'o' || ch == 'u') {
                vowels++;
            } else {
                consonants++;
            }
        }
        return new int[] {vowels, consonants};
    }

    private static void question4() {
        section("Q4 Convert Strings to wrapper classes");
        String age = "25";
        String salary = "45000.75";
        String active = "true";
        Integer ageValue = Integer.valueOf(age);
        Double salaryValue = Double.valueOf(salary);
        Boolean activeValue = Boolean.valueOf(active);
        double salaryAfterRaise = salaryValue * 1.10;
        System.out.println("Age: " + ageValue + " (" + ageValue.getClass().getSimpleName() + ")");
        System.out.println("Salary: " + salaryValue + " (" + salaryValue.getClass().getSimpleName() + ")");
        System.out.println("Active: " + activeValue + " (" + activeValue.getClass().getSimpleName() + ")");
        System.out.printf("Salary after 10%% raise: %.3f%n", salaryAfterRaise);
        try {
            Integer.valueOf("twenty-five");
        } catch (NumberFormatException ex) {
            System.out.println("Invalid age text was rejected: " + ex.getClass().getSimpleName());
        }
    }

    private static void question5() {
        section("Q5 Anagrams");
        System.out.println(areAnagrams("Dormitory", "Dirty room") ? "Anagram" : "Not Anagram");
        System.out.println(areAnagrams("hello", "world") ? "Anagram" : "Not Anagram");
    }

    static boolean areAnagrams(String first, String second) {
        int[] counts = new int[Character.MAX_VALUE + 1];
        for (int i = 0; i < first.length(); i++) {
            char ch = first.charAt(i);
            if (!Character.isWhitespace(ch)) {
                counts[Character.toLowerCase(ch)]++;
            }
        }
        for (int i = 0; i < second.length(); i++) {
            char ch = second.charAt(i);
            if (!Character.isWhitespace(ch)) {
                counts[Character.toLowerCase(ch)]--;
            }
        }
        for (int count : counts) {
            if (count != 0) {
                return false;
            }
        }
        return true;
    }

    private static void question6() {
        section("Q6 Swap without a third variable");
        System.out.println("Arithmetic: " + Arrays.toString(swapArithmetic(10, 20)));
        System.out.println("XOR: " + Arrays.toString(swapXor(10, 20)));
    }

    /** Java int overflow wraps modulo 2^32, so this arithmetic swap still reverses the values. */
    static int[] swapArithmetic(int a, int b) {
        a = a + b;
        b = a - b;
        a = a - b;
        return new int[] {a, b};
    }

    static int[] swapXor(int a, int b) {
        a = a ^ b;
        b = a ^ b;
        a = a ^ b;
        return new int[] {a, b};
    }

    private static void question7() {
        section("Q7 Pass by value");
        int number = 10;
        int[] numbers = {10, 20, 30};
        modifyPrimitive(number);
        modifyArray(numbers);
        System.out.println(number);       // 10: the primitive argument was copied.
        System.out.println(numbers[0]);   // 100: the copied reference points to the same array.
        reassignArray(numbers);
        System.out.println(numbers[0]);   // Still 100: reassigning the copied reference has no effect.
    }

    static void modifyPrimitive(int value) {
        value = 100;
    }

    static void modifyArray(int[] values) {
        values[0] = 100;
    }

    static void reassignArray(int[] values) {
        values = new int[] {1, 2, 3};
    }

    private static void question8() {
        section("Q8 Remove duplicate characters");
        System.out.println(removeDuplicates("programming"));
    }

    static String removeDuplicates(String text) {
        StringBuilder unique = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char current = text.charAt(i);
            boolean alreadyPresent = false;
            for (int j = 0; j < unique.length(); j++) {
                if (unique.charAt(j) == current) {
                    alreadyPresent = true;
                    break;
                }
            }
            if (!alreadyPresent) {
                unique.append(current);
            }
        }
        return unique.toString();
    }

    private static void question9() {
        section("Q9 First non-repeated character");
        System.out.println(firstNonRepeated("swiss"));
        System.out.println(firstNonRepeated("aabbcc"));
    }

    /** Two passes give O(n) time while preserving the input order. */
    static String firstNonRepeated(String text) {
        Map<Character, Integer> frequency = new HashMap<Character, Integer>();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            Integer oldCount = frequency.get(ch);
            frequency.put(ch, oldCount == null ? 1 : oldCount + 1);
        }
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (frequency.get(ch) == 1) {
                return String.valueOf(ch);
            }
        }
        return "No non-repeated character";
    }

    private static void question10() {
        section("Q10 String pool and StringBuilder");
        String s1 = "Java";
        String s2 = "Java";
        String s3 = new String("Java");
        // String literals are pooled, so s1 and s2 refer to the same object.
        System.out.println(s1 == s2);
        // The new expression creates a different object, so == is false here.
        System.out.println(s1 == s3);
        // equals compares character content, so it is true for s1 and s3.
        System.out.println(s1.equals(s3));
        StringBuilder builder = new StringBuilder("Java");
        builder.append(" Programming");
        System.out.println(builder);
        // String is immutable; changing builder does not change s1.
        System.out.println(s1);
    }

    private static void question11() {
        section("Q11 Longest substring without repeats");
        System.out.println(longestUniqueSubstringLength("abcabcbb"));
        System.out.println(longestUniqueSubstringLength("pwwkew"));
        System.out.println(longestUniqueSubstringLength(""));
    }

    /** Sliding window solution with O(n) time and O(1) space for Java char values. */
    static int longestUniqueSubstringLength(String text) {
        int[] lastSeenAt = new int[Character.MAX_VALUE + 1];
        Arrays.fill(lastSeenAt, -1);
        int windowStart = 0;
        int longest = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (lastSeenAt[ch] >= windowStart) {
                windowStart = lastSeenAt[ch] + 1;
            }
            lastSeenAt[ch] = i;
            longest = Math.max(longest, i - windowStart + 1);
        }
        return longest;
    }

    private static void question12() {
        section("Q12 Consecutive-character compression");
        System.out.println(compressRuns("aaabbccccd"));
        System.out.println(compressRuns("abc"));
    }

    static String compressRuns(String text) {
        if (text.isEmpty()) {
            return "";
        }
        StringBuilder compressed = new StringBuilder();
        int count = 1;
        for (int i = 1; i <= text.length(); i++) {
            if (i < text.length() && text.charAt(i) == text.charAt(i - 1)) {
                count++;
            } else {
                compressed.append(text.charAt(i - 1)).append(count);
                count = 1;
            }
        }
        return compressed.toString();
    }

    private static void question13() {
        section("Q13 Reverse word order without split");
        System.out.println(reverseWords("  Java   is easy to learn  "));
    }

    /** Reverses token order and normalizes whitespace to one space. */
    static String reverseWords(String sentence) {
        StringBuilder result = new StringBuilder();
        int index = sentence.length() - 1;
        while (index >= 0) {
            while (index >= 0 && Character.isWhitespace(sentence.charAt(index))) {
                index--;
            }
            if (index < 0) {
                break;
            }
            int end = index;
            while (index >= 0 && !Character.isWhitespace(sentence.charAt(index))) {
                index--;
            }
            if (result.length() > 0) {
                result.append(' ');
            }
            result.append(sentence, index + 1, end + 1);
        }
        return result.toString();
    }

    private static void question14() throws InterruptedException {
        section("Q14 StringBuilder vs StringBuffer");
        // StringBuilder methods are not synchronized, so concurrent appends can
        // lose updates or corrupt the buffer. StringBuffer synchronizes its
        // individual mutation methods, preserving each append operation.
        StringBuilder singleBuilder = new StringBuilder();
        StringBuffer singleBuffer = new StringBuffer();
        for (int i = 0; i < 1000; i++) {
            singleBuilder.append("x");
            singleBuffer.append("x");
        }
        System.out.println("Single-thread outputs match: "
                + singleBuilder.toString().equals(singleBuffer.toString()));
        System.out.println("StringBuilder concurrent length: " + appendConcurrentlyToBuilder(2, 5000));
        System.out.println("StringBuffer concurrent length: " + appendConcurrentlyToBuffer(2, 5000));
        System.out.println("Expected length: 10000. A successful StringBuilder run does not make it thread-safe.");
    }

    private static int appendConcurrentlyToBuilder(final int threadCount, final int appendsPerThread)
            throws InterruptedException {
        final StringBuilder target = new StringBuilder();
        appendConcurrently(threadCount, appendsPerThread, new AppendAction() {
            public void append() {
                target.append('x');
            }
        });
        return target.length();
    }

    private static int appendConcurrentlyToBuffer(final int threadCount, final int appendsPerThread)
            throws InterruptedException {
        final StringBuffer target = new StringBuffer();
        appendConcurrently(threadCount, appendsPerThread, new AppendAction() {
            public void append() {
                target.append('x');
            }
        });
        return target.length();
    }

    private static void appendConcurrently(final int threadCount, final int appendsPerThread,
            final AppendAction action) throws InterruptedException {
        final CountDownLatch ready = new CountDownLatch(threadCount);
        final CountDownLatch start = new CountDownLatch(1);
        final AtomicReference<Throwable> failure = new AtomicReference<Throwable>();
        Thread[] workers = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            workers[i] = new Thread(new Runnable() {
                public void run() {
                    ready.countDown();
                    try {
                        start.await();
                        for (int j = 0; j < appendsPerThread; j++) {
                            action.append();
                        }
                    } catch (Throwable ex) {
                        failure.compareAndSet(null, ex);
                    }
                }
            });
            workers[i].start();
        }
        ready.await();
        start.countDown();
        for (Thread worker : workers) {
            worker.join();
        }
        if (failure.get() != null) {
            System.out.println("Concurrent append error: " + failure.get().getClass().getSimpleName());
        }
    }

    private interface AppendAction {
        void append();
    }

    private static void question15() {
        section("Q15 Employee salary processing");
        try {
            printEmployeeSummary("101", "Rahul", "60000", "20", "true");
            printEmployeeSummary("102", "Asha Rao", "70000", "15", "true");
            printEmployeeSummary("103", "Invalid", "not-a-number", "10", "false");
        } catch (IllegalArgumentException ex) {
            System.out.println("Input rejected: " + ex.getMessage());
        }
    }

    static void printEmployeeSummary(String idText, String name, String basicText,
            String bonusPercentText, String activeText) {
        final int employeeId;
        final double basicSalary;
        final double bonusPercent;
        try {
            employeeId = Integer.parseInt(idText);
            basicSalary = Double.parseDouble(basicText);
            bonusPercent = Double.parseDouble(bonusPercentText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("ID, salary, and bonus must be valid numbers.", ex);
        }
        if (basicSalary < 0 || !Double.isFinite(basicSalary)
                || bonusPercent < 0 || !Double.isFinite(bonusPercent)) {
            throw new IllegalArgumentException(
                    "Salary and bonus percentage must be finite, non-negative numbers.");
        }

        Employee employee = new Employee(employeeId, name, basicSalary, bonusPercent,
                Boolean.valueOf(activeText));
        double bonus = employee.basicSalary * employee.bonusPercent / 100.0;
        double finalSalary = employee.basicSalary + bonus;
        System.out.println("Employee ID: " + employee.id);
        System.out.println("Employee Name: " + employee.name.toUpperCase());
        System.out.println("Basic Salary: " + employee.basicSalary);
        System.out.println("Bonus: " + bonus);
        System.out.println("Final Salary: " + finalSalary);
        System.out.println("Active: " + employee.active);
        System.out.println("Reversed Name: " + new StringBuilder(employee.name).reverse());
        System.out.println("Salary above 75000: " + (finalSalary > 75000 ? "Yes" : "No"));

        Employee alias = employee;
        Employee separateObject = new Employee(employee.id, employee.name,
                employee.basicSalary, employee.bonusPercent, employee.active);
        System.out.println("Alias is same object: " + (alias == employee));
        System.out.println("Copied fields make a new object: " + (separateObject != employee));
    }

    private static void bonusPalindromeChallenge() {
        section("Bonus: Longest palindromic substring");
        System.out.println(longestPalindromicSubstring("babad"));
        System.out.println(longestPalindromicSubstring("cbbd"));
    }

    /**
     * Expands around every possible center. For equal-length answers, the
     * earliest palindrome is returned.
     */
    static String longestPalindromicSubstring(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        int bestStart = 0;
        int bestLength = 1;
        for (int center = 0; center < text.length(); center++) {
            int oddLength = palindromeLengthAt(text, center, center);
            int evenLength = palindromeLengthAt(text, center, center + 1);
            int length = Math.max(oddLength, evenLength);
            if (length > bestLength) {
                bestLength = length;
                bestStart = center - (length - 1) / 2;
            }
        }
        return text.substring(bestStart, bestStart + bestLength);
    }

    private static int palindromeLengthAt(String text, int left, int right) {
        while (left >= 0 && right < text.length()
                && text.charAt(left) == text.charAt(right)) {
            left--;
            right++;
        }
        return right - left - 1;
    }

    private static final class Employee {
        private final int id;
        private final String name;
        private final double basicSalary;
        private final double bonusPercent;
        private final Boolean active;

        private Employee(int id, String name, double basicSalary, double bonusPercent, Boolean active) {
            this.id = id;
            this.name = name;
            this.basicSalary = basicSalary;
            this.bonusPercent = bonusPercent;
            this.active = active;
        }
    }

    private static void section(String title) {
        System.out.println("\n--- " + title + " ---");
    }
}
