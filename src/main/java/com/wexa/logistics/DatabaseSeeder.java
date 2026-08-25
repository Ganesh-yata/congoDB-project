package com.wexa.logistics;

import jakarta.annotation.PostConstruct;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSeeder {

    private final Driver driver;

    public DatabaseSeeder(Driver driver) {
        this.driver = driver;
    }

    @PostConstruct
    public void seed() {
        String seedCypher = """
            MATCH (n) DETACH DELETE n;
            """;

        String createDataCypher = """
            CREATE (s1:Supplier {id: 'SUP-01', name: 'Telangana Raw Metals', city: 'Hyderabad'})
            CREATE (f1:Factory {id: 'FAC-01', name: 'Cherlapally Assembly Unit', city: 'Hyderabad'})
            CREATE (f2:Factory {id: 'FAC-02', name: 'Jangaon Plant', city: 'Jangaon'})
            CREATE (w1:Warehouse {id: 'WH-01', name: 'Medchal Central Warehouse', city: 'Medchal'})
            CREATE (w2:Warehouse {id: 'WH-02', name: 'Warangal Regional Depot', city: 'Warangal'})
            CREATE (h1:Hub {id: 'HUB-01', name: 'Jangaon Logistics Hub', state: 'Telangana'})
            CREATE (h2:Hub {id: 'HUB-02', name: 'Hanumakonda Sort Center', state: 'Telangana'})
            CREATE (p1:Pincode {code: '506167', areaName: 'Jangaon Town'})
            CREATE (p2:Pincode {code: '506244', areaName: 'Rayaparti'})
            CREATE (p3:Pincode {code: '506001', areaName: 'Hanumakonda City'})

            CREATE (s1)-[:SUPPLIES {material: 'Steel Frame'}]->(f1)
            CREATE (f1)-[:SHIPS_TO {transitHours: 2, status: 'ACTIVE'}]->(w1)
            CREATE (f2)-[:SHIPS_TO {transitHours: 3, status: 'ACTIVE'}]->(w2)
            CREATE (w1)-[:TRANSFERS_TO {transitHours: 4, status: 'ACTIVE'}]->(h1)
            CREATE (w1)-[:TRANSFERS_TO {transitHours: 5, status: 'BLOCKED'}]->(h2)
            CREATE (w2)-[:TRANSFERS_TO {transitHours: 2, status: 'ACTIVE'}]->(h2)
            CREATE (w2)-[:TRANSFERS_TO {transitHours: 3, status: 'ACTIVE'}]->(h1)
            CREATE (h1)-[:DELIVERS_TO {partner: 'Shadowfax'}]->(p1)
            CREATE (h1)-[:DELIVERS_TO {partner: 'Delhivery'}]->(p2)
            CREATE (h2)-[:DELIVERS_TO {partner: 'Ekart'}]->(p3)
            """;

        try (Session session = driver.session()) {
            session.executeWrite(tx -> {
                tx.run(seedCypher);
                tx.run(createDataCypher);
                return null;
            });
            System.out.println(">>> CognoDB data seeded successfully! <<<");
        } catch (Exception e) {
            System.err.println("Seeding error: " + e.getMessage());
        }
    }
}