package org.example.avance2_proydcc.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;

public class ui {
    private static final BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
    private static final PrintStream out = System.out;

    public static void print(String msg) {
        out.print(msg);
    }

    public static void println(String msg) {
        out.println(msg);
    }

    public static String prompt(String label) throws IOException {
        out.print(label);
        return in.readLine();
    }

    public static BufferedReader getIn() {
        return in;
    }

    public static PrintStream getOut() {
        return out;
    }
}