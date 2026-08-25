 🚚 Supply Chain & Last-Mile Delivery Graph Engine

A real-time logistics engine built with Spring Boot 3 and CognoDB Cloud to model multi-echelon supply networks, trace product provenance, and compute dynamic shortest-path reroutes[cite: 1].

================================================================================
1. EXECUTIVE SUMMARY & "WHY A GRAPH DATABASE?"
================================================================================
This application models an end-to-end regional supply chain and parcel distribution network across Telangana (Cherlapally, Medchal, Warangal, Jangaon, Hanumakonda). It tracks dependencies from raw material suppliers to manufacturing plants, regional depots, sort centers, and final delivery PIN codes.

- Constant-Time Multi-Hop Traversal: In SQL, a 4-hop lineage trace (Supplier -> Factory -> Warehouse -> Hub -> PIN) requires 4+ table JOINs or recursive Common Table Expressions (CTEs), which degrade exponentially (O(N log N) or nested table scans)[cite: 1]. CognoDB leverages index-free adjacency to navigate relationships in constant O(k) time relative to local degree.
- Resilient Shortest-Path Routing: Dijkstra path computations and dynamic condition pruning (e.g., routing around disrupted/blocked transit legs) are native to OpenCypher via shortestPath(...) WHERE ALL(...), eliminating complex procedural SQL stored procedures[cite: 1].

================================================================================
2. GRAPH DATA MODEL
================================================================================
(:Supplier) --[:SUPPLIES {material}]--> (:Factory) --[:SHIPS_TO {transitHours, status}]--> (:Warehouse) --[:TRANSFERS_TO {transitHours, status}]--> (:Hub) --[:DELIVERS_TO {partner}]--> (:Pincode)

Entity / Node Labels & Properties:
- Supplier  : id, name, city (Raw material vendors providing parts to assembly lines)
- Factory   : id, name, city (Manufacturing and fabrication units)
- Warehouse : id, name, city (Regional storage depots holding buffered inventory)
- Hub       : id, name, state (Last-mile logistics sort and distribution centers)
- Pincode   : code, areaName (Destination postal delivery service zones)

Relationship Types:
- [:SUPPLIES]
- [:SHIPS_TO {transitHours, status}]
- [:TRANSFERS_TO {transitHours, status}]
- [:DELIVERS_TO {partner}]

================================================================================
3. CORE PARAMETERIZED CYPHER QUERIES
================================================================================
Query 1: Multi-Hop Provenance Traversal (4 Hops)
MATCH (s:Supplier)-[:SUPPLIES]->(f:Factory)-[:SHIPS_TO]->(w:Warehouse)-[:TRANSFERS_TO]->(h:Hub)-[:DELIVERS_TO]->(p:Pincode {code: $pincode})
RETURN s.name AS supplier, f.name AS factory, w.name AS warehouse, h.name AS hub, p.code AS pincode, p.areaName AS area

Query 2: Resilient Shortest Path (Dynamic Disruption Avoidance)
MATCH p = shortestPath((f:Factory {id: $factoryId})-[:SHIPS_TO|TRANSFERS_TO*..4]->(h:Hub {id: $hubId}))
WHERE ALL(r IN relationships(p) WHERE r.status <> 'BLOCKED')
RETURN [n IN nodes(p) | n.name] AS routeNodes,
       reduce(totalHours = 0, r IN relationships(p) | totalHours + r.transitHours) AS totalTransitHours

================================================================================
4. ENGINEERING & SETUP INSTRUCTIONS
================================================================================
Step 1: Database Setup
- Provision a free c0 instance at https://console.cognodb.com/signup[cite: 1].
- Save the connection URI (bolt+s://...) and generated password[cite: 1].

Step 2: Environment Configuration & Security Compliance
Credentials are decoupled from source code and read from system environment variables[cite: 1]:
export COGNODB_URI="bolt+s://<instance-id>.databases.cognodb.cloud"
export COGNODB_USER="cognodb"
export COGNODB_PASSWORD="<your-password>"

Step 3: Run Locally
mvn clean spring-boot:run
Open browser at http://localhost:8080 (or configured port). Automated seed executes on startup[cite: 1].

================================================================================
5. DELIVERABLES & SUBMISSION LINKS
================================================================================
- GitHub Repository : https://github.com/<YOUR-USERNAME>/cognodb-supply-chain-logistics[cite: 1]
- Live Hosted Demo  : https://<YOUR-APP-NAME>.onrender.com[cite: 1]
- Screen Recording  : https://www.loom.com/share/<YOUR-LOOM-ID>[cite: 1]
- Submission Email  : hr@wexa.ai | Subject: CognoDB Assignment 2- Yata Ganesh[cite: 1]