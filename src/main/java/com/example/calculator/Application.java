package com.example.calculator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@SpringBootApplication
public class Application {
	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}
}

interface Operation {
	double getResult(double a, double b);
	String getName(); // Метод для получения имени операции
}

@Component("adder")
class Adder implements Operation {
	@Override
	public double getResult(double a, double b) {
		return a + b;
	}

	@Override
	public String getName() {
		return "adder";
	}
}

@Component("subtractor")
class Subtractor implements Operation {
	@Override
	public double getResult(double a, double b) {
		return a - b;
	}

	@Override
	public String getName() {
		return "subtractor";
	}
}

@Component("multiplier")
class Multiplier implements Operation {
	@Override
	public double getResult(double a, double b) {
		return a * b;
	}

	@Override
	public String getName() {
		return "multiplier";
	}
}

@Component("divider")
class Divider implements Operation {
	@Override
	public double getResult(double a, double b) {
		if (b == 0) {
			throw new ArithmeticException("Деление на ноль невозможно!");
		}
		return a / b;
	}

	@Override
	public String getName() {
		return "divider";
	}
}

@Component
class CalculatorService {
	private final Operation adder;
	private final Operation subtractor;
	private final Operation multiplier;
	private final Operation divider;

	@Autowired
	public CalculatorService(Adder adder, Subtractor subtractor,
							 Multiplier multiplier, Divider divider) {
		this.adder = adder;
		this.subtractor = subtractor;
		this.multiplier = multiplier;
		this.divider = divider;
	}

	public Operation getOperation(String name) {
		switch (name.toLowerCase()) {
			case "adder": return adder;
			case "subtractor": return subtractor;
			case "multiplier": return multiplier;
			case "divider": return divider;
			default: throw new IllegalArgumentException("Неизвестная операция: " + name);
		}
	}

	public String getAvailableOperations() {
		return "adder, divider, multiplier, subtractor";
	}
}

@Component
class CalculatorApp implements CommandLineRunner {

	private final CalculatorService calculatorService;

	@Autowired
	public CalculatorApp(CalculatorService calculatorService) {
		this.calculatorService = calculatorService;
	}

	@Override
	public void run(String... args) {
		Scanner scanner = new Scanner(System.in);

		try {
			// Ввод чисел
			System.out.println("Введите число a:");
			double a = scanner.nextDouble();

			System.out.println("Введите число b:");
			double b = scanner.nextDouble();

			// Выбор операции
			System.out.println("Введите тип операции: [" +
					calculatorService.getAvailableOperations() + "]");
			String operationType = scanner.next().toLowerCase();

			// Выполнение операции
			try {
				Operation operation = calculatorService.getOperation(operationType);
				double result = operation.getResult(a, b);
				System.out.println(result);
			} catch (IllegalArgumentException e) {
				System.out.println("Ошибка: " + e.getMessage());
			} catch (ArithmeticException e) {
				System.out.println("Ошибка: " + e.getMessage());
			}

		} finally {
			scanner.close();
		}
	}
}