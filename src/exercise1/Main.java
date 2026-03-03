package exercise1;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class Main {
    public static double h(int n) {
        if (n < 0) {
            return -1.0;
        }

        if (n == 1) {
            return 1;
        }

        return h(n - 1) + 1.0/n;
    }

    public static boolean isPalindrom(String text, int left, int right) {
        if (text.isEmpty()) {
            return false;
        }

        boolean isOddLen = text.length() % 2 != 0;
        if (text.charAt(left) == text.charAt(right)) {
            if (isOddLen && left == right) {
                return true;
            } else if (!isOddLen && left + 1 == right && right - 1 == left) {
                return true;
            }

            isPalindrom(text, left + 1, right - 1);
        } else {
            return false;
        }

        return true;
    }

    public static double f(double x) {
        // x^4 - 10
        return Math.pow(x, 2) - 10;
    }

    public static double middle(double x0, double x1) {
        return (x0 + x1) / 2.0;
    }

    public static double bisection(double x0, double x1, double epsilon) {
        // search: interesection between function & x-axis
        // while x1 - x0 > epsilon continue to find the middle
        // when trying to find the middle there can be the issue that you might overshoot the nullpoint
        // to circumvent that you will need to know if the new middle point is over or undershooting zero

        if (Math.abs(x0 - x1) < epsilon) {
            return middle(x0, x1);
        }

        double xMid = middle(x0, x1);

        // is the new Middle before or after the intersection?

        if (f(xMid) < 0 && f(x1) < 0 || f(xMid) > 0 && f(x0) > 0) {
            throw new Error(String.format("There is no intersection between x0: %f and x1: %f", x0, x1));
        }

        if (f(xMid) <= 0) {
            return bisection(xMid, x1, epsilon);
        } else {
            return bisection(x0, xMid, epsilon);
        }

    }

    public static boolean isClosingBracket(char c) {
        return (c == '}' || c == ')' || c == ']' || c == '>');
    }

    public static char getClosingBracket(char c) {
        if (c == '(') {
            return ')';
        } else if (c == '{') {
            return '}';
        } else if (c == '[') {
            return ']';
        } else if (c == '<') {
            return '>';
        }
        throw new Error("c has to be an opening bracket: (, [, {, <.");
    }

    public static int findMatch(String exp, int index, int balance, char openChar) {
        // end if balance == 0 (balance is always 1 as we go from left to right { -> } and opening braces are +1)

        if (balance == 0 && index != 0) {
            // if the index == 0 it's only the first iteration so the balance is always zero there - don't return
            // already in the next iteration so subtract 1 from index
            return index - 1;
        }

        // if the end was reached and the balance is not 0 return -1 (false)
        if (index >= exp.length() - 1 && balance != 0) {
            return -1;
        }

        if (exp.charAt(index) == getClosingBracket(openChar)) {
            return findMatch(exp, index + 1, balance - 1, openChar);
        } else if (exp.charAt(index) == openChar) {
            return findMatch(exp, index + 1, balance + 1, openChar);
        }

        return findMatch(exp, index + 1, balance, openChar);
    }

    /*
            1. Die Lösung muss rekursiv sein.
            2. Die Verwendung von Schleifen (for, while usw.) ist nicht erlaubt.
            3. Die Verwendung zusätzlicher Datenstrukturen (z. B. Stack, Liste, Array) ist nicht erlaubt.
            4. Es dürfen String-Operationen wie length(), contains(), substring(), replace() oder ähnliche
            verwendet werden.
            5. Wiederholter Code ist in geeignete Hilfsmethoden auszulagern


        (wahrscheinlich) nicht gewollte lösung da replace zu "einfach" ist:

        if (exp.isEmpty()) {
            return true;
        }

        if (exp.length() % 2 == 0) {
            int prevLen = exp.length();
            exp = exp.replace("{}", "").replace("()", "").replace("[]", "").replace("<>", "").strip();

            if (exp.length() == prevLen) {
                return false;
            }

            return isBalanced(exp);
        }

        return false;

        */

    public static String removeIndicesRecursivly(String input, char[] newString, int index1, int index2) {
        // ignore the first and the last char from the input string and add it to a char[] that
        // gets converted back to a string to update exp
        // in other words it removes the parent braces
        if (index1 > index2 - 2) {
            return String.valueOf(newString);
        }

        newString[index1] = input.charAt(index1 + 1);

        return removeIndicesRecursivly(input, newString, index1 + 1, index2);
    }

    public static boolean isBalanced(String exp) {
        // an empty string is balanced
        if (exp.isEmpty()) {
            return true;
        }

        // cant start with a closing brace / bracket / parenthesis / ...
        if (isClosingBracket(exp.charAt(0))) {
            return false;
        }

        // get th opening bracket and find their match
        char openingBracket = exp.charAt(0);
        int closingIndex = findMatch(exp, 0, 0, openingBracket);

        // there was no matching bracket
        if (closingIndex == -1) {
            return false;
        }

        // remove closing and opening

        // create a new buffer to write in as we are not allowed to use loops
        // and i guess that means string builders aren't allowed either
        char[] buff = new char[closingIndex - 1];
        // this is honestly very verbose and unnecessary splitting it into
        // a inner and remainder part could be acheived using .substring()
        // gemini told me that - but i think i'll keep it as it is - as it works
        // and a product of my brain
        exp = removeIndicesRecursivly(exp, buff, 0, closingIndex);

        // if its empty just return true there are no more pairs
        if (exp.isEmpty()) {
            return true;
        }

        // if the closing index is not the end (there is a remainder)
        if (closingIndex < exp.length()) {
            // 1( 3[ 4] 2) 5{ 6}
            // i numbered the braces for it to make sense
            // 1 and 2 were removed by this obscure code
            // 3 and 4 are the inner part:
            // ||
            // ||     return isBalanced(exp.substring(0, closingIndex-1)) && isBalanced(exp.substring(closingIndex));
            //  ===========> --------------------------------------------

            // and the right side of the && with the other recursive call is the remainder: 5 and 6 in my example
            // if there was a 5 { in the next iteration findMatch woudl return -1 and this would return false then
            // and if there was only a 6 in the next iteration the .charAt(0) == openingbrace would return false
            return isBalanced(exp.substring(0, closingIndex-1)) && isBalanced(exp.substring(closingIndex));
        } else {
            // if there is no remainder: if the closing index was at the end or simply put there is not 5 and 6
            return isBalanced(exp.substring(0, closingIndex-1));
        }

    }

    public static void main(String[] args) {

        System.out.println("=== isBalanced Tests ===");

        // Leerer String
        System.out.println(isBalanced("{[]()}") + " expected: true");
        assert isBalanced("") == true;

        // Einfache Paare
        System.out.println(isBalanced("()") + " expected: true");
        assert isBalanced("()") == true;

        System.out.println(isBalanced("[]") + " expected: true");
        assert isBalanced("[]") == true;

        System.out.println(isBalanced("{}") + " expected: true");
        assert isBalanced("{}") == true;

        System.out.println(isBalanced("<>") + " expected: true");
        assert isBalanced("<>") == true;

        // Verschachtelt
        System.out.println(isBalanced("([])") + " expected: true");
        assert isBalanced("([])") == true;

        System.out.println(isBalanced("{[()]}") + " expected: true");
        assert isBalanced("{[()]}") == true;

        System.out.println(isBalanced("<{[()()]}>") + " expected: true");
        assert isBalanced("<{[()()]}>") == true;

        // Mehrere Paare nebeneinander
        System.out.println(isBalanced("()[]{}") + " expected: true");
        assert isBalanced("()[]{}") == true;

        System.out.println(isBalanced("()()()") + " expected: true");
        assert isBalanced("()()()") == true;

        // Falsche Reihenfolge
        System.out.println(isBalanced("(]") + " expected: false");
        assert isBalanced("(]") == false;

        System.out.println(isBalanced("([)]") + " expected: false");
        assert isBalanced("([)]") == false;

        // Unvollständig
        System.out.println(isBalanced("(") + " expected: false");
        assert isBalanced("(") == false;

        System.out.println(isBalanced("(()") + " expected: false");
        assert isBalanced("(()") == false;

        System.out.println(isBalanced("())") + " expected: false");
        assert isBalanced("())") == false;

        System.out.println(isBalanced("][") + " expected: false");
        assert isBalanced("][") == false;

        System.out.println("Alle Tests durch ✨");
    }
}
