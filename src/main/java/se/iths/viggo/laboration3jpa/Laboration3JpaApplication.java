package se.iths.viggo.laboration3jpa;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import se.iths.viggo.laboration3jpa.model.Person;
import se.iths.viggo.laboration3jpa.model.Task;
import se.iths.viggo.laboration3jpa.repository.PersonRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@SpringBootApplication
public class Laboration3JpaApplication implements CommandLineRunner {

    private final PersonRepository personRepository;

    public Laboration3JpaApplication(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public static void main(String[] args) {
        SpringApplication.run(Laboration3JpaApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        Boolean isActive = true;

        while (isActive) {
            String menuChoice = IO.readln("""
                    --------------------
                    1. Create a person
                    2. List all persons
                    3. Add a task
                    4. Show a person
                    5. Remove a person
                    6. Quit
                    --------------------
                    :""").trim();

            switch (menuChoice) {
                case "1" -> personRepository.save(createPerson());
                case "2" -> listAllPersons();
                case "3" -> addTask();
                case "4" -> showPerson();
                case "5" -> removePerson();
                case "6" -> isActive = false;
                default -> IO.println("Not a valid input.");
            }
        }


    }

    private Person createPerson() {
        String firstName;
        String lastName;
        LocalDate dob = null;
        Double income = null;

        do {
            firstName = IO.readln("First Name: ");
        } while (firstName.isEmpty());

        do {
            lastName = IO.readln("Last Name: ");
        } while (lastName.isEmpty());

        try {
            String dobInput = IO.readln("Date of birth (YYYY-MM-DD): ");
            dob = LocalDate.parse(dobInput);
        } catch (IllegalArgumentException e) {
            IO.println("Not a valid date.");
        }

        try {
            String incomeInput = IO.readln("Income: ");
            income = Double.parseDouble(incomeInput);
        } catch (IllegalArgumentException e) {
            IO.println("Not a valid income.");
        }

        return new Person(firstName, lastName, dob, income);
    }

    private void listAllPersons() {
        List<Person> personList = personRepository.findAll();
        for (Person person : personList) {
            IO.println(person);
        }
    }

    private void addTask() {
        String idInput = IO.readln("ID for the person you want to add a task to: ");
        Integer id;

        try {
            id = Integer.parseInt(idInput);
        } catch (NumberFormatException e) {
            IO.println("Not a valid number.");
            return;
        }

        Optional<Person> optionalPerson = personRepository.findById(id);

        if (optionalPerson.isPresent()) {
            Person person = optionalPerson.get();
            String title = IO.readln("Title for the task: ");
            Task task = new Task(title);
            person.addTask(task);
            personRepository.save(person);
        } else {
            IO.println("There's no person with id: " + id);
        }
    }

    private void showPerson() {
        String idInput = IO.readln("ID for the person you want to show: ");
        Integer id;

        try {
            id = Integer.parseInt(idInput);
        } catch (NumberFormatException e) {
            IO.println("Not a valid number.");
            return;
        }

        Optional<Person> optionalPerson = personRepository.findById(id);

        if (optionalPerson.isPresent()) {
            Person person = optionalPerson.get();
            IO.println("Information about person with id " + id);
            IO.println(person);

            List<Task> tasks = person.getTasks();

            if (!tasks.isEmpty()) {
                IO.println("Tasks:");
                for (Task task : tasks) {
                    IO.println(task);
                }
            } else {
                IO.println("The person doesn't have any tasks.");
            }

        } else {
            IO.println("There's no person with id " + id);
        }
    }

    private void removePerson() {
        String idInput = IO.readln("ID for the person you want to delete: ");
        Integer id;

        try {
            id = Integer.parseInt(idInput);
        } catch (NumberFormatException e) {
            IO.println("Not a valid number.");
            return;
        }

        Optional<Person> optionalPerson = personRepository.findById(id);

        if (optionalPerson.isPresent()) {
            Person person = optionalPerson.get();
            personRepository.delete(person);

        } else {
            IO.println("There's no person with id " + id);
        }
    }
}
