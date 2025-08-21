package org.databank.config;

import org.databank.entity.*;
import org.databank.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Only initialize if database is empty
        if (userRepository.count() == 0) {
            initializeData();
        }
    }

    private void initializeData() {
        // Create admin user (password: admin123)
        User admin = User.builder()
                .firstName("Admin")
                .lastName("User")
                .email("admin@databank.com")
                .passwordHash(passwordEncoder.encode("admin123"))
                .role(User.UserRole.ADMIN)
                .exportLimit(null) // Unlimited for admin
                .enrichmentCredits(null) // Unlimited for admin
                .build();
        userRepository.save(admin);

        // Create regular user (password: user123)
        User user = User.builder()
                .firstName("John")
                .lastName("Doe")
                .email("user@databank.com")
                .passwordHash(passwordEncoder.encode("user123"))
                .role(User.UserRole.USER)
                .exportLimit(1000)
                .enrichmentCredits(100)
                .build();
        userRepository.save(user);

        // Create sample companies
        Company techCorp = Company.builder()
                .name("Tech Corp")
                .domain("techcorp.com")
                .industry("Technology")
                .employeeCount(1500)
                .employeeCountRange("1001-5000")
                .website("https://techcorp.com")
                .linkedinUrl("https://linkedin.com/company/techcorp")
                .description("Leading technology company")
                .build();
        companyRepository.save(techCorp);

        Company dataSolutions = Company.builder()
                .name("Data Solutions Inc")
                .domain("datasolutions.com")
                .industry("Data Analytics")
                .employeeCount(250)
                .employeeCountRange("201-500")
                .website("https://datasolutions.com")
                .linkedinUrl("https://linkedin.com/company/datasolutions")
                .description("Data analytics and consulting")
                .build();
        companyRepository.save(dataSolutions);

        Company marketingPro = Company.builder()
                .name("Marketing Pro")
                .domain("marketingpro.com")
                .industry("Marketing")
                .employeeCount(50)
                .employeeCountRange("11-50")
                .website("https://marketingpro.com")
                .linkedinUrl("https://linkedin.com/company/marketingpro")
                .description("Digital marketing agency")
                .build();
        companyRepository.save(marketingPro);

        Company financeGroup = Company.builder()
                .name("Finance Group")
                .domain("financegroup.com")
                .industry("Finance")
                .employeeCount(800)
                .employeeCountRange("501-1000")
                .website("https://financegroup.com")
                .linkedinUrl("https://linkedin.com/company/financegroup")
                .description("Financial services company")
                .build();
        companyRepository.save(financeGroup);

        Company healthcarePlus = Company.builder()
                .name("Healthcare Plus")
                .domain("healthcareplus.com")
                .industry("Healthcare")
                .employeeCount(1200)
                .employeeCountRange("1001-5000")
                .website("https://healthcareplus.com")
                .linkedinUrl("https://linkedin.com/company/healthcareplus")
                .description("Healthcare technology solutions")
                .build();
        companyRepository.save(healthcarePlus);

        // Create sample locations
        Location sanFrancisco = Location.builder()
                .city("San Francisco")
                .state("CA")
                .country("United States")
                .postalCode("94102")
                .build();
        locationRepository.save(sanFrancisco);

        Location newYork = Location.builder()
                .city("New York")
                .state("NY")
                .country("United States")
                .postalCode("10001")
                .build();
        locationRepository.save(newYork);

        Location london = Location.builder()
                .city("London")
                .country("United Kingdom")
                .postalCode("SW1A 1AA")
                .build();
        locationRepository.save(london);

        Location toronto = Location.builder()
                .city("Toronto")
                .state("ON")
                .country("Canada")
                .postalCode("M5H 2N2")
                .build();
        locationRepository.save(toronto);

        // Create sample people
        Person johnSmith = Person.builder()
                .firstName("John")
                .lastName("Smith")
                .title("Software Engineer")
                .functions("Engineering")
                .seniority(Person.SeniorityLevel.MID)
                .company(techCorp)
                .location(sanFrancisco)
                .primaryEmail("john.smith@techcorp.com")
                .emailConfidence(BigDecimal.valueOf(0.95))
                .primaryPhone("+1-555-0101")
                .linkedinUrl("https://linkedin.com/in/johnsmith")
                .linkedinConnections(500)
                .isEnriched(true)
                .dataQualityScore(BigDecimal.valueOf(0.92))
                .build();
        personRepository.save(johnSmith);

        Person sarahJohnson = Person.builder()
                .firstName("Sarah")
                .lastName("Johnson")
                .title("Data Analyst")
                .functions("Analytics")
                .seniority(Person.SeniorityLevel.SENIOR)
                .company(dataSolutions)
                .location(newYork)
                .primaryEmail("sarah.johnson@datasolutions.com")
                .emailConfidence(BigDecimal.valueOf(0.88))
                .primaryPhone("+1-555-0102")
                .linkedinUrl("https://linkedin.com/in/sarahjohnson")
                .linkedinConnections(320)
                .isEnriched(true)
                .dataQualityScore(BigDecimal.valueOf(0.85))
                .build();
        personRepository.save(sarahJohnson);

        Person michaelBrown = Person.builder()
                .firstName("Michael")
                .lastName("Brown")
                .title("Marketing Manager")
                .functions("Marketing")
                .seniority(Person.SeniorityLevel.SENIOR)
                .company(marketingPro)
                .location(sanFrancisco)
                .primaryEmail("michael.brown@marketingpro.com")
                .emailConfidence(BigDecimal.valueOf(0.92))
                .primaryPhone("+1-555-0103")
                .linkedinUrl("https://linkedin.com/in/michaelbrown")
                .linkedinConnections(650)
                .isEnriched(false)
                .dataQualityScore(BigDecimal.valueOf(0.78))
                .build();
        personRepository.save(michaelBrown);

        Person emilyDavis = Person.builder()
                .firstName("Emily")
                .lastName("Davis")
                .title("Financial Analyst")
                .functions("Finance")
                .seniority(Person.SeniorityLevel.MID)
                .company(financeGroup)
                .location(newYork)
                .primaryEmail("emily.davis@financegroup.com")
                .emailConfidence(BigDecimal.valueOf(0.90))
                .primaryPhone("+1-555-0104")
                .linkedinUrl("https://linkedin.com/in/emilydavis")
                .linkedinConnections(420)
                .isEnriched(true)
                .dataQualityScore(BigDecimal.valueOf(0.89))
                .build();
        personRepository.save(emilyDavis);

        Person davidWilson = Person.builder()
                .firstName("David")
                .lastName("Wilson")
                .title("Product Manager")
                .functions("Product")
                .seniority(Person.SeniorityLevel.SENIOR)
                .company(techCorp)
                .location(sanFrancisco)
                .primaryEmail("david.wilson@techcorp.com")
                .emailConfidence(BigDecimal.valueOf(0.94))
                .primaryPhone("+1-555-0105")
                .linkedinUrl("https://linkedin.com/in/davidwilson")
                .linkedinConnections(780)
                .isEnriched(true)
                .dataQualityScore(BigDecimal.valueOf(0.91))
                .build();
        personRepository.save(davidWilson);

        Person lisaAnderson = Person.builder()
                .firstName("Lisa")
                .lastName("Anderson")
                .title("Healthcare Consultant")
                .functions("Consulting")
                .seniority(Person.SeniorityLevel.EXECUTIVE)
                .company(healthcarePlus)
                .location(london)
                .primaryEmail("lisa.anderson@healthcareplus.com")
                .emailConfidence(BigDecimal.valueOf(0.96))
                .primaryPhone("+44-20-7946-0958")
                .linkedinUrl("https://linkedin.com/in/lisaanderson")
                .linkedinConnections(1200)
                .isEnriched(true)
                .dataQualityScore(BigDecimal.valueOf(0.95))
                .build();
        personRepository.save(lisaAnderson);

        System.out.println("Sample data initialized successfully!");
        System.out.println("Admin user: admin@databank.com / admin123");
        System.out.println("Regular user: user@databank.com / user123");
    }
}