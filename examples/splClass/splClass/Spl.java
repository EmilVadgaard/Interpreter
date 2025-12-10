package splClass;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import splClass.scan.Scanner;
import splClass.scan.Token;

public class Spl {

	private static boolean errorHappened = false;

	// Expects a single file that comprises a SPL program as argument
	public static void main(String[] args) throws IOException {
		runFile(args[0]);
	}

	private static void runFile(String path) throws IOException {
		byte[] bytes = Files.readAllBytes(Paths.get(path));
		run(new String(bytes));
	}

	private static void run(String source) {
		Scanner scanner = new Scanner(source);
		List<Token> tokens = scanner.scanTokens();

		// // print the tokens
		// for (Token token : tokens) {
		// System.out.println(token);
		// }

		// Parser ...
	}

	public static void error(int line, String message) {
		report(line, "", message);
	}

	private static void report(int line, String where, String message) {
		errorHappened = true;
		System.err.println("[line " + line + "] Error" + where + ": " + message);
	}

}
