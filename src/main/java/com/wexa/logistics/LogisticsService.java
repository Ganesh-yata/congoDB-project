package com.wexa.logistics;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.Values;
import org.neo4j.driver.exceptions.ServiceUnavailableException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class LogisticsService {

    private final Driver driver;

    public LogisticsService(Driver driver) {
        this.driver = driver;
    }

    public List<Map<String, Object>> tracePincode(String pincode) {
        String cypher = """
            MATCH (s:Supplier)-[:SUPPLIES]->(f:Factory)-[:SHIPS_TO]->(w:Warehouse)-[:TRANSFERS_TO]->(h:Hub)-[:DELIVERS_TO]->(p:Pincode {code: $pincode})
            RETURN s.name AS supplier, f.name AS factory, w.name AS warehouse, h.name AS hub, p.code AS pincode, p.areaName AS area
            """;

        try (Session session = driver.session()) {
            Result result = session.run(cypher, Values.parameters("pincode", pincode));
            List<Map<String, Object>> list = new ArrayList<>();
            while (result.hasNext()) {
                Record record = result.next();
                list.add(record.asMap());
            }
            return list;
        } catch (ServiceUnavailableException e) {
            System.err.println("CognoDB is currently unreachable: " + e.getMessage());
            return List.of(Map.of("error", "Database connection unavailable. Please check cluster status."));
        } catch (Exception e) {
            return List.of(Map.of("error", "Query failed: " + e.getMessage()));
        }
    }

    public Map<String, Object> findFastestRoute(String factoryId, String hubId) {
        String cypher = """
            MATCH p = shortestPath((f:Factory {id: $factoryId})-[:SHIPS_TO|TRANSFERS_TO*..4]->(h:Hub {id: $hubId}))
            WHERE ALL(r IN relationships(p) WHERE r.status <> 'BLOCKED')
            RETURN [n IN nodes(p) | n.name] AS routeNodes,
                   reduce(totalHours = 0, r IN relationships(p) | totalHours + r.transitHours) AS totalTransitHours
            """;

        try (Session session = driver.session()) {
            Result result = session.run(cypher, Values.parameters("factoryId", factoryId, "hubId", hubId));
            if (result.hasNext()) {
                Record record = result.next();
                return record.asMap();
            }
            return Map.of("message", "No active route found between the selected facilities.");
        } catch (ServiceUnavailableException e) {
            return Map.of("error", "Database connection unavailable. Please check cluster status.");
        } catch (Exception e) {
            return Map.of("error", "Routing error: " + e.getMessage());
        }
    }
}