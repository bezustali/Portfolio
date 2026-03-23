package expression;

public class MyMath {
    public static int gcd(int a, int b) {
        if (a < 0) {
            a *= -1;
        }
        if (b < 0) {
            b *= -1;
        }
        if (b == 0) {
            return a;
        }
        return gcd(b, a % b);
    }

    public static int lcm(int a, int b) {
        int gcd = gcd(a, b);
        if (gcd == 0) {
            return 0;
        } else {
            return a / gcd * b;
        }
    }

    public static int abs(int a){
        if (a < 0) {
            return -a;
        } else {
            return a;
        }
    }

    public static int binPow(int a, int b) {
        if (b <= 0) {
            return 1;
        }
        int temp = binPow(a, b / 2);
        if (b % 2 == 0) {
            return temp * temp;
        } else {
            return temp * temp * a;
        }
    }

    public static int log(int a, int b) {
        if (a == 1 || a < 0 || b <= 0) {
            return 0;
        }
        if (a == 0) {
            return Integer.MIN_VALUE;
        }
        if (b == 1) {
            return Integer.MAX_VALUE;
        }
        int result = 0;
        int powOfNum2 = b;
        while (powOfNum2 <= a) {
            result++;
            if (b > Integer.MAX_VALUE / powOfNum2) {
                break;
            }
            powOfNum2 *= b;
        }
        return result;
    }
}
