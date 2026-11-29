PROJECT REV - INVENTORY SERVICE
================================
This is a Spring Tools Suite / Maven project matching the existing
project_rev_product and project_rev_order services.

IMPORT INTO STS
---------------
1. Extract this ZIP.
2. In STS choose File -> Import -> Maven -> Existing Maven Projects.
3. Select the extracted project_rev_inventory folder.
4. Click Finish, then Maven -> Update Project.
5. Run the project as Spring Boot App or run `mvn test`.

SERVICE DETAILS
---------------
Application name: project_rev_inventory
Port: 8086
Database: Grocery_Inventory
Eureka server: http://localhost:8083/eureka/

API EXAMPLES
------------
Create stock for a product:
POST http://localhost:8086/inventory
Content-Type: application/json
{"productId": 1, "availableStock": 25}

Check current availability:
GET http://localhost:8086/inventory/1

When an order is placed, reduce stock:
POST http://localhost:8086/inventory/1/reduce
Content-Type: application/json
{"quantity": 3}

After an order is cancelled/deleted, add stock back:
POST http://localhost:8086/inventory/1/add
Content-Type: application/json
{"quantity": 3}

The reduce operation is transactional and uses a database row lock, so two
orders cannot incorrectly consume the same available stock. It returns HTTP
409 when the requested quantity is greater than availableStock.

ORDER SERVICE INTEGRATION
-------------------------
To make the existing order flow call this service automatically, add a
RestTemplate client in project_rev_order:

@Component
public class InventoryClient {
    private final RestTemplate restTemplate;
    public InventoryClient(RestTemplate restTemplate) { this.restTemplate = restTemplate; }
    public void reduceStock(Long productId, Integer quantity) {
        restTemplate.postForEntity("http://localhost:8086/inventory/" + productId + "/reduce",
                Map.of("quantity", quantity), Void.class);
    }
    public void addStock(Long productId, Integer quantity) {
        restTemplate.postForEntity("http://localhost:8086/inventory/" + productId + "/add",
                Map.of("quantity", quantity), Void.class);
    }
}

Inject InventoryClient into OrderController and call
inventoryClient.reduceStock(request.getProductId(), request.getQuantity())
before saving the order. If it returns HTTP 409, do not save the order.
On successful order deletion, call addStock with the order's product ID and
quantity. The current Order entity stores only the product name, so add
`private Long productId`, its getter/setter, and set it when creating the
order before implementing automatic restoration on DELETE.

For API-gateway access, add this route to the gateway application.properties:
spring.cloud.gateway.server.webflux.routes[3].id=project_rev_inventory
spring.cloud.gateway.server.webflux.routes[3].uri=http://localhost:8086
spring.cloud.gateway.server.webflux.routes[3].predicates[0]=Path=/inventory/**
