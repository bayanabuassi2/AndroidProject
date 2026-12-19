package edu.birzeit.encs5150.lostfound.api;

import edu.birzeit.encs5150.lostfound.api.models.CampusLocation;
import edu.birzeit.encs5150.lostfound.api.models.Category;
import edu.birzeit.encs5150.lostfound.api.repositories.CampusLocationRepository;
import edu.birzeit.encs5150.lostfound.api.repositories.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Runs once when the server starts. If the tables are empty it adds the
 * default categories and campus locations that the app downloads on Connect.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    CategoryRepository categoryRepository;

    @Autowired
    CampusLocationRepository locationRepository;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            String[] names = {"Electronics", "ID Cards", "Wallets", "Keys", "Bags",
                    "Books & Notes", "Clothing", "Accessories", "Bottles & Cups", "Other"};
            for (String name : names) {
                categoryRepository.save(new Category(name));
            }
        }
        if (locationRepository.count() == 0) {
            locationRepository.save(new CampusLocation("Main Library", "Reading halls, study rooms and the library entrance"));
            locationRepository.save(new CampusLocation("Engineering Building", "Labs, classrooms and the engineering corridors"));
            locationRepository.save(new CampusLocation("IT Building", "Computer labs and lecture rooms"));
            locationRepository.save(new CampusLocation("Science Building", "Science labs and lecture halls"));
            locationRepository.save(new CampusLocation("Arts Building", "Classrooms and offices of the Faculty of Arts"));
            locationRepository.save(new CampusLocation("Business & Economics Building", "Lecture halls and study areas"));
            locationRepository.save(new CampusLocation("Student Cafeteria", "Main cafeteria and the seating area around it"));
            locationRepository.save(new CampusLocation("Sports Complex", "Gym, courts and changing rooms"));
            locationRepository.save(new CampusLocation("Main Gate & Bus Stop", "Main entrance, security gate and bus stop"));
            locationRepository.save(new CampusLocation("Parking Area", "Student and staff parking"));
        }
    }
}
